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
        val primary = storage.primary()
        if (primary != null) {
            try { return ContentJson.decode(primary) }
            catch (_: InvalidContent) { reportRecovery("Invalid primary content; checking backup") }
        }
        val backup = storage.backup()
        if (backup != null) {
            try {
                val recovered = ContentJson.decode(backup)
                storage.restore(backup)
                reportRecovery("Content recovered from last valid backup")
                return recovered
            } catch (_: InvalidContent) { reportRecovery("Invalid backup content") }
        }
        if (primary != null || backup != null) {
            storage.quarantine() // Preserve raw data; never silently overwrite corrupt files.
            reportRecovery("Invalid content quarantined; safe empty document recovered")
        }
        return ContentSnapshot()
    }
}
