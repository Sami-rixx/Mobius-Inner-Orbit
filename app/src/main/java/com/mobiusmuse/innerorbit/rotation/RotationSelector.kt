package com.mobiusmuse.innerorbit.rotation

import com.mobiusmuse.innerorbit.content.*
import com.mobiusmuse.innerorbit.settings.ContentSettings
import kotlin.random.Random

internal object RotationSelector {
    fun candidates(document: ContentSnapshot, settings: ContentSettings): List<Affirmation> {
        val collection = ContentNavigation.select(document, settings).collection ?: return emptyList()
        return document.affirmations.filter { it.collectionId == collection.id && (!settings.favouritesOnly || it.isFavourite) }
            .sortedWith(compareBy<Affirmation> { it.sortOrder }.thenBy { it.id })
    }
    fun select(document: ContentSnapshot, settings: ContentSettings, mode: RotationMode,
        randomIndex: (Int) -> Int = { Random.nextInt(it) }): ContentSelection {
        val current = ContentNavigation.select(document, settings)
        return when (mode) {
            RotationMode.MANUAL -> current
            RotationMode.SEQUENTIAL -> ContentNavigation.select(document, settings, 1)
            RotationMode.SHUFFLE -> {
                val others = candidates(document, settings).filterNot { it.id == current.affirmation?.id }
                if (others.isEmpty()) current else current.copy(affirmation = others[randomIndex(others.size).also { require(it in others.indices) }])
            }
        }
    }
}
