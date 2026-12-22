package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.ContentSettings

internal data class ContentSelection(val collection: Collection?, val affirmation: Affirmation?)

/** Deterministic, collection-scoped manual navigation. No rotation, UI, storage or random ordering. */
internal object ContentNavigation {
    fun select(document: ContentSnapshot, settings: ContentSettings, direction: Int = 0): ContentSelection {
        require(direction in -1..1)
        val collections = document.collections.sortedWith(compareBy<Collection> { it.sortOrder }.thenBy { it.id })
        val collection = collections.find { it.id == settings.activeCollectionId } ?: collections.firstOrNull()
            ?: return ContentSelection(null, null)
        val rows = document.affirmations.filter {
            it.collectionId == collection.id && (!settings.favouritesOnly || it.isFavourite)
        }.sortedWith(compareBy<Affirmation> { it.sortOrder }.thenBy { it.id })
        if (rows.isEmpty()) return ContentSelection(collection, null)
        val index = rows.indexOfFirst { it.id == document.currentAffirmationId }
        val next = if (index < 0) {
            if (direction < 0) rows.lastIndex else 0
        } else (index + direction + rows.size) % rows.size
        return ContentSelection(collection, rows[next])
    }
}
