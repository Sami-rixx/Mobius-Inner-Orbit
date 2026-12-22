package com.mobiusmuse.innerorbit.content

/** Architecture v1 fields. Timestamps are UTC epoch milliseconds; identifiers are stable strings. */
internal data class Collection(
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val origin: Origin,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

internal enum class Origin { BUILT_IN, USER }

internal data class Affirmation(
    val id: String,
    val collectionId: String,
    val text: String,
    val shortText: String,
    val attribution: String?,
    val personalNote: String?,
    val isFavourite: Boolean,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

/** Storage envelope, separate from domain model fields. Schema 2 migrates schema 1 and records intentional seed edits/deletions. */
internal data class ContentSnapshot(
    val schemaVersion: Int = 2,
    val seedVersion: Int = 0,
    val collections: List<Collection> = emptyList(),
    val affirmations: List<Affirmation> = emptyList(),
    val currentAffirmationId: String? = null,
    val seedOverrides: List<String> = emptyList(),
    val seedDeletions: List<String> = emptyList(),
)

internal class InvalidContent(message: String, cause: Throwable? = null) : Exception(message, cause)
internal class UnsupportedContentVersion(val version: Int) : Exception("Unsupported content schema: $version")

internal object ContentIntegrity {
    fun validate(snapshot: ContentSnapshot) {
        if (snapshot.schemaVersion != 2) throw UnsupportedContentVersion(snapshot.schemaVersion)
        fun ensure(condition: Boolean, message: String) { if (!condition) throw InvalidContent(message) }
        ensure(snapshot.seedOverrides.distinct().size == snapshot.seedOverrides.size &&
            snapshot.seedDeletions.distinct().size == snapshot.seedDeletions.size, "Duplicate seed markers")
        ensure(snapshot.seedOverrides.none { it in snapshot.seedDeletions }, "Conflicting seed markers")
        ensure((snapshot.seedOverrides + snapshot.seedDeletions).all(ContentEditing::isSeedId), "Invalid seed marker ID")
        ensure(snapshot.seedOverrides.all { id -> snapshot.affirmations.any { it.id == id } }, "Orphan seed override")
        ensure(snapshot.seedDeletions.none { id -> snapshot.affirmations.any { it.id == id } }, "Deleted seed still present")
        ensure(snapshot.seedVersion >= 0, "Negative seed version")
        ensure(snapshot.collections.map { it.id }.distinct().size == snapshot.collections.size, "Duplicate collection ID")
        ensure(snapshot.collections.map { it.slug }.distinct().size == snapshot.collections.size, "Duplicate collection slug")
        ensure(snapshot.affirmations.map { it.id }.distinct().size == snapshot.affirmations.size, "Duplicate affirmation ID")
        snapshot.collections.forEach {
            ensure(it.id.isNotBlank() && it.name.isNotBlank() && it.slug.isNotBlank(), "Empty collection identity/name")
            ensure(it.sortOrder >= 0 && it.createdAt >= 0 && it.updatedAt >= it.createdAt, "Invalid collection metadata")
        }
        val ids = snapshot.collections.map { it.id }.toSet()
        snapshot.affirmations.forEach {
            ensure(it.id.isNotBlank() && it.collectionId in ids, "Orphan/empty affirmation identity")
            ensure(it.text.isNotBlank() && it.shortText.isNotBlank() && '\n' !in it.shortText && '\r' !in it.shortText,
                "Invalid affirmation text/preview")
            ensure(it.sortOrder >= 0 && it.createdAt >= 0 && it.updatedAt >= it.createdAt, "Invalid affirmation metadata")
        }
        ensure(snapshot.currentAffirmationId == null || snapshot.affirmations.any { it.id == snapshot.currentAffirmationId },
            "Unknown current affirmation")
    }
}
