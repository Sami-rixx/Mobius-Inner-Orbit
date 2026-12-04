package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.ContentSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Exactly one application-owned instance per content file. Disk success precedes publication. */
internal class JsonAffirmationRepository(
    private val storage: ContentStorage,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val reportRecovery: (String) -> Unit = {},
    private val seed: (() -> ContentSeed)? = null,
    private val clock: () -> Long = System::currentTimeMillis,
) : AffirmationRepository {
    private val mutex = Mutex()
    private var initialized = false
    private val mutable = MutableStateFlow(ContentSnapshot())
    override val snapshot = mutable.asStateFlow()

    override suspend fun initialize() { transaction { it } }

    override suspend fun createCollection(name: String): Collection {
        val clean = ContentEditing.name(name)
        val id = "user.collection.${java.util.UUID.randomUUID()}"
        var created: Collection? = null
        transaction { document ->
            val now = clock().coerceAtLeast(0)
            created = Collection(id, clean, "user-$id", "", Origin.USER,
                (document.collections.maxOfOrNull { it.sortOrder } ?: -1) + 1, now, now)
            document.copy(collections = document.collections + checkNotNull(created))
        }
        return checkNotNull(created)
    }

    override suspend fun renameCollection(id: String, name: String) {
        val clean = ContentEditing.name(name)
        transaction { document ->
            val previous = document.collections.find { it.id == id } ?: throw NoSuchElementException("Collection no longer exists.")
            require(previous.origin == Origin.USER) { "Built-in collections cannot be renamed." }
            document.copy(collections = document.collections.map {
                if (it.id == id) it.copy(name = clean, updatedAt = maxOf(clock(), it.updatedAt)) else it
            })
        }
    }

    override suspend fun deleteCollection(id: String) {
        transaction { document ->
            val previous = document.collections.find { it.id == id } ?: throw NoSuchElementException("Collection no longer exists.")
            require(previous.origin == Origin.USER) { "Built-in collections cannot be deleted." }
            val ids = document.affirmations.filter { it.collectionId == id }.map { it.id }.toSet()
            ContentEditing.removeRows(document, ids).copy(collections = document.collections.filterNot { it.id == id })
        }
    }

    override suspend fun saveAffirmation(id: String?, input: AffirmationInput): Affirmation {
        ContentEditing.validate(input)
        var result: Affirmation? = null
        transaction { document ->
            require(document.collections.any { it.id == input.collectionId }) { "Choose an existing collection." }
            val previous = id?.let { requested -> document.affirmations.find { it.id == requested }
                ?: throw NoSuchElementException("Thought no longer exists; your draft was not saved.") }
            val now = maxOf(clock(), previous?.updatedAt ?: 0)
            result = Affirmation(previous?.id ?: "user.affirmation.${java.util.UUID.randomUUID()}", input.collectionId,
                input.text.trim(), input.shortText.trim(), input.attribution.trim().ifEmpty { null },
                input.personalNote.trim().ifEmpty { null }, previous?.isFavourite ?: false,
                if (previous?.collectionId == input.collectionId) previous.sortOrder else
                    (document.affirmations.filter { it.collectionId == input.collectionId }.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                previous?.createdAt ?: now, now)
            val row = checkNotNull(result)
            document.copy(affirmations = if (previous == null) document.affirmations + row else
                document.affirmations.map { if (it.id == row.id) row else it },
                seedOverrides = if (ContentEditing.isSeedId(row.id)) (document.seedOverrides + row.id).distinct() else document.seedOverrides)
        }
        return checkNotNull(result)
    }

    override suspend fun deleteAffirmation(id: String) {
        transaction { document ->
            require(document.affirmations.any { it.id == id }) { "Thought no longer exists." }
            ContentEditing.removeRows(document, setOf(id))
        }
    }

    override suspend fun selectAffirmation(id: String) {
        transaction { document ->
            require(document.affirmations.any { it.id == id }) { "Thought no longer exists." }
            document.copy(currentAffirmationId = id)
        }
    }

    override suspend fun rotate(settings: ContentSettings, mode: com.mobiusmuse.innerorbit.rotation.RotationMode): ContentSelection {
        var selected = ContentSelection(null, null)
        transaction { document ->
            selected = com.mobiusmuse.innerorbit.rotation.RotationSelector.select(document, settings, mode)
            document.copy(currentAffirmationId = selected.affirmation?.id ?: document.currentAffirmationId)
        }
        return selected
    }
    override suspend fun current(settings: ContentSettings) = navigate(settings, 0)
    override suspend fun next(settings: ContentSettings) = navigate(settings, 1)
    override suspend fun previous(settings: ContentSettings) = navigate(settings, -1)

    private suspend fun navigate(settings: ContentSettings, direction: Int): ContentSelection {
        var selected = ContentSelection(null, null)
        transaction { document ->
            selected = ContentNavigation.select(document, settings, direction)
            document.copy(currentAffirmationId = selected.affirmation?.id ?: document.currentAffirmationId)
        }
        return selected
    }

    override suspend fun toggleFavourite(id: String): Affirmation {
        var updated: Affirmation? = null
        transaction { document ->
            val previous = document.affirmations.find { it.id == id } ?: throw NoSuchElementException("Unknown affirmation ID")
            updated = previous.copy(isFavourite = !previous.isFavourite, updatedAt = maxOf(clock(), previous.updatedAt))
            document.copy(affirmations = document.affirmations.map { if (it.id == id) checkNotNull(updated) else it })
        }
        return checkNotNull(updated)
    }

    internal suspend fun transaction(change: (ContentSnapshot) -> ContentSnapshot): ContentSnapshot = withContext(io) {
        mutex.withLock {
            if (!initialized) {
                val loaded = load()
                val seeded = seed?.let { SeedMerger.merge(loaded, it()) } ?: loaded
                if (seeded != loaded) storage.commit(ContentJson.encode(seeded))
                mutable.value = seeded
                initialized = true
            }
            val previous = mutable.value
            val next = change(previous)
            ContentIntegrity.validate(next)
            if (next != previous) {
                storage.commit(ContentJson.encode(next))
                mutable.value = next
            }
            next
        }
    }

    private fun load(): ContentSnapshot {
        var damaged = false
        try {
            storage.primary()?.let { return ContentJson.decode(it) }
        } catch (_: InvalidContent) {
            damaged = true; reportRecovery("Invalid primary content; checking backup")
        }
        try {
            storage.backup()?.let { backup ->
                val recovered = ContentJson.decode(backup)
                storage.restore(backup) // A real I/O failure must propagate, not trigger empty reseeding.
                reportRecovery("Content recovered from last valid backup")
                return recovered
            }
        } catch (_: InvalidContent) {
            damaged = true; reportRecovery("Invalid backup content")
        }
        if (damaged) {
            storage.quarantine() // Preserve raw data; never silently overwrite corrupt files.
            reportRecovery("Invalid content quarantined; safe empty document recovered")
        }
        return ContentSnapshot()
    }
}
