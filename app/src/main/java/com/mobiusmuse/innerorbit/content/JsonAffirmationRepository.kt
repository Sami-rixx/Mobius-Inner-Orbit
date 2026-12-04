package com.mobiusmuse.innerorbit.content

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
) : AffirmationRepository {
    private val mutex = Mutex()
    private var initialized = false
    private val mutable = MutableStateFlow(ContentSnapshot())
    override val snapshot = mutable.asStateFlow()

    override suspend fun initialize() { transaction { it } }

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
