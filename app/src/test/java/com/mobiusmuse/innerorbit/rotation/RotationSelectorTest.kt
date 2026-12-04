package com.mobiusmuse.innerorbit.rotation

import com.mobiusmuse.innerorbit.content.*
import com.mobiusmuse.innerorbit.settings.ContentSettings
import org.junit.Assert.*
import org.junit.Test

class RotationSelectorTest {
    private val document = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100)).let { it.copy(currentAffirmationId = it.affirmations.first().id) }
    private val settings = ContentSettings()
    @Test fun manualNeverAdvances() { assertEquals(document.currentAffirmationId, RotationSelector.select(document, settings, RotationMode.MANUAL).affirmation!!.id) }
    @Test fun sequentialAdvancesAndWraps() {
        assertEquals(document.affirmations[1].id, RotationSelector.select(document, settings, RotationMode.SEQUENTIAL).affirmation!!.id)
        assertEquals(document.affirmations[0].id, RotationSelector.select(document.copy(currentAffirmationId = document.affirmations.last().id), settings, RotationMode.SEQUENTIAL).affirmation!!.id)
    }
    @Test fun shuffleExcludesCurrentAcrossAllRandomChoices() {
        (0..5).forEach { index ->
            assertNotEquals(document.currentAffirmationId, RotationSelector.select(document, settings, RotationMode.SHUFFLE) { index }.affirmation!!.id)
        }
    }
    @Test fun emptyFilterHasNoCandidateOrFallbackLeak() {
        val filtered = settings.copy(favouritesOnly = true)
        assertTrue(RotationSelector.candidates(document, filtered).isEmpty())
        assertNull(RotationSelector.select(document, filtered, RotationMode.SHUFFLE).affirmation)
    }
    @Test fun singleCandidateDoesNotInvokeRandomOrCrash() {
        val single = document.copy(affirmations = listOf(document.affirmations.first()))
        assertEquals(single.currentAffirmationId, RotationSelector.select(single, settings, RotationMode.SHUFFLE) { error("No random choice needed") }.affirmation!!.id)
    }
    @Test fun shuffleRespectsCollectionAndFavourites() {
        val extra = document.collections.first().copy(id = "other", slug = "other")
        val rows = document.affirmations.mapIndexed { i, row -> row.copy(isFavourite = i < 2) }
        val source = document.copy(collections = document.collections + extra, affirmations = rows + rows.first().copy(id = "other-row", collectionId = "other"))
        assertEquals(rows[1].id, RotationSelector.select(source, settings.copy(favouritesOnly = true), RotationMode.SHUFFLE) { 0 }.affirmation!!.id)
    }
    @Test fun settingsDefaultManualAndTwentyFiveMinutes() { assertEquals(RotationMode.MANUAL, RotationSettings().mode); assertEquals(1_500_000L, RotationSettings().intervalMillis) }
    @Test fun intervalAndMalformedModeAreBounded() {
        assertEquals(60_000L, RotationSettings(intervalMinutes = Int.MIN_VALUE).intervalMillis)
        assertEquals(86_400_000L, RotationSettings(intervalMinutes = Int.MAX_VALUE).intervalMillis)
        assertEquals(RotationMode.SEQUENTIAL, RotationSettings.decodeMode("bad", true))
        assertEquals(RotationMode.MANUAL, RotationSettings.decodeMode("SHUFFLE", false))
    }
}
