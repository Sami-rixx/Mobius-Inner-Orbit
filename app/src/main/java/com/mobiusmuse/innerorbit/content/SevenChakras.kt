package com.mobiusmuse.innerorbit.content

internal data class ContentSeed(val version: Int, val collection: Collection, val affirmations: List<Affirmation>)

/** Bundled offline reflections, not seven application modes or therapeutic promises. */
internal object SevenChakras {
    const val COLLECTION_ID = "builtin.collection.seven-chakras"
    fun seed(now: Long): ContentSeed {
        val rows = listOf(
            Triple("root", "I am grounded.", "I am grounded, and I meet this moment with steadiness."),
            Triple("sacral", "I welcome creativity.", "I welcome creativity and make room for new possibilities."),
            Triple("solar-plexus", "I act with courage.", "I act with courage and take one purposeful step at a time."),
            Triple("heart", "I choose kindness.", "I choose kindness toward myself and the people around me."),
            Triple("throat", "I speak with clarity.", "I speak with clarity and listen with care."),
            Triple("third-eye", "I reflect with care.", "I reflect with care and make space for understanding."),
            Triple("crown", "I live with purpose.", "I live with purpose and remain open to meaning beyond myself."),
        )
        return ContentSeed(1, Collection(COLLECTION_ID, "The Seven Chakras", "seven-chakras",
            "Seven reflective starting thoughts inspired by the chakra framework. Not medical guidance.",
            Origin.BUILT_IN, 0, now, now), rows.mapIndexed { index, row ->
            Affirmation("builtin.affirmation.chakra.${row.first}", COLLECTION_ID, row.third, row.second,
                null, null, false, index, now, now)
        })
    }
}

internal object SeedMerger {
    fun merge(document: ContentSnapshot, seed: ContentSeed): ContentSnapshot {
        require(seed.version > 0 && seed.collection.origin == Origin.BUILT_IN)
        ContentIntegrity.validate(ContentSnapshot(collections = listOf(seed.collection), affirmations = seed.affirmations))
        if (document.seedVersion > seed.version) return document // Older app must not downgrade a newer pack.
        val existingCollection = document.collections.find { it.id == seed.collection.id }
        if (existingCollection != null && existingCollection.origin != Origin.BUILT_IN) {
            throw InvalidContent("Built-in seed ID collides with user collection")
        }
        val upgrade = document.seedVersion < seed.version
        val collection = when {
            existingCollection == null -> seed.collection
            upgrade -> seed.collection.copy(createdAt = existingCollection.createdAt,
                updatedAt = maxOf(existingCollection.updatedAt, seed.collection.updatedAt))
            else -> existingCollection
        }
        val byId = document.affirmations.associateBy { it.id }.toMutableMap()
        seed.affirmations.filterNot { it.id in document.seedDeletions }.forEach { row ->
            val existing = byId[row.id]
            if (existing != null && existing.collectionId != seed.collection.id && existing.id !in document.seedOverrides) {
                throw InvalidContent("Built-in affirmation ID collision")
            }
            byId[row.id] = when {
                existing == null -> row
                existing.id in document.seedOverrides -> existing
                upgrade -> row.copy(createdAt = existing.createdAt, updatedAt = maxOf(existing.updatedAt, row.updatedAt),
                    isFavourite = existing.isFavourite, personalNote = existing.personalNote, attribution = existing.attribution)
                else -> existing
            }
        }
        return document.copy(seedVersion = seed.version,
            collections = document.collections.filterNot { it.id == collection.id } + collection,
            affirmations = byId.values.toList()).also(ContentIntegrity::validate)
    }
}
