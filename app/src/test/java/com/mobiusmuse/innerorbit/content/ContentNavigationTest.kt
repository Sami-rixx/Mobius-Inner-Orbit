package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.ContentSettings
import org.junit.Assert.*
import org.junit.Test

class ContentNavigationTest {
    private val settings = ContentSettings()
    private val document = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100))
    private val first get() = document.affirmations.first()
    private val last get() = document.affirmations.last()

    @Test fun currentWithoutCursorSelectsFirstSeed() {
        assertEquals(first, ContentNavigation.select(document, settings).affirmation)
    }
    @Test fun nextWithoutCursorSelectsFirstAndPreviousSelectsLast() {
        assertEquals(first, ContentNavigation.select(document, settings, 1).affirmation)
        assertEquals(last, ContentNavigation.select(document, settings, -1).affirmation)
    }
    @Test fun nextWrapsFromLastToFirst() {
        assertEquals(first, ContentNavigation.select(document.copy(currentAffirmationId = last.id), settings, 1).affirmation)
    }
    @Test fun previousWrapsFromFirstToLast() {
        assertEquals(last, ContentNavigation.select(document.copy(currentAffirmationId = first.id), settings, -1).affirmation)
    }
    @Test fun currentKeepsExistingEligibleCursor() {
        val middle = document.affirmations[3]
        assertEquals(middle, ContentNavigation.select(document.copy(currentAffirmationId = middle.id), settings).affirmation)
    }
    @Test fun nextAndPreviousAreInverseForEverySeedRow() {
        for (row in document.affirmations) {
            val next = ContentNavigation.select(document.copy(currentAffirmationId = row.id), settings, 1).affirmation!!
            assertEquals(row, ContentNavigation.select(document.copy(currentAffirmationId = next.id), settings, -1).affirmation)
        }
    }
    @Test fun favouriteFilterNeverLeaksNonFavouriteContent() {
        val favourite = document.affirmations[2].copy(isFavourite = true)
        val filtered = document.copy(affirmations = document.affirmations.map { if (it.id == favourite.id) favourite else it })
        for (direction in -1..1) {
            assertEquals(favourite, ContentNavigation.select(filtered, settings.copy(favouritesOnly = true), direction).affirmation)
        }
    }
    @Test fun emptyFavouritesReturnExplicitEmptySelectionNotUnfilteredFallback() {
        val result = ContentNavigation.select(document, settings.copy(favouritesOnly = true))
        assertEquals(SevenChakras.COLLECTION_ID, result.collection!!.id)
        assertNull(result.affirmation)
    }
    @Test fun navigationIsCollectionScoped() {
        val mixed = document.copy(collections = document.collections + fixture().collections,
            affirmations = document.affirmations + fixture().affirmations)
        for (direction in -1..1) {
            assertEquals("a", ContentNavigation.select(mixed, settings.copy(activeCollectionId = "c"), direction).affirmation!!.id)
        }
    }
    @Test fun missingCollectionFallsBackDeterministicallyWithoutChangingFilter() {
        assertEquals(first, ContentNavigation.select(document, settings.copy(activeCollectionId = "missing")).affirmation)
        assertNull(ContentNavigation.select(document, ContentSettings("missing", true)).affirmation)
    }
    @Test fun emptyRepositoryReturnsEmptyWithoutCrash() {
        assertEquals(ContentSelection(null, null), ContentNavigation.select(ContentSnapshot(), settings))
    }
    @Test fun tiedSortOrderUsesStableIdNotFileOrder() {
        val tied = document.copy(affirmations = document.affirmations.reversed().map { it.copy(sortOrder = 0) })
        assertEquals(tied.affirmations.minBy { it.id }, ContentNavigation.select(tied, settings).affirmation)
    }
    @Test fun singletonNextAndPreviousRemainOnSameRow() {
        val one = document.copy(affirmations = listOf(first), currentAffirmationId = first.id)
        assertEquals(first, ContentNavigation.select(one, settings, 1).affirmation)
        assertEquals(first, ContentNavigation.select(one, settings, -1).affirmation)
    }
    @Test fun currentOutsideSelectedCollectionResetsToEligibleFirst() {
        val mixed = document.copy(collections = document.collections + fixture().collections,
            affirmations = document.affirmations + fixture().affirmations, currentAffirmationId = first.id)
        assertEquals("a", ContentNavigation.select(mixed, ContentSettings("c")).affirmation!!.id)
    }
}
