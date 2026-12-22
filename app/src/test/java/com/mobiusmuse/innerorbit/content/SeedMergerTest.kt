package com.mobiusmuse.innerorbit.content

import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SeedMergerTest {
    @get:Rule val temporary = TemporaryFolder()
    @Test fun firstSeedContainsOneCollectionAndSevenStableRows() {
        val seeded = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100))
        assertEquals(1, seeded.collections.size)
        assertEquals(7, seeded.affirmations.size)
        assertEquals("The Seven Chakras", seeded.collections.single().name)
        assertEquals("I am grounded.", seeded.affirmations.first().shortText)
        assertEquals(Origin.BUILT_IN, seeded.collections.single().origin)
        ContentIntegrity.validate(seeded)
    }
    @Test fun subsequentLaunchDoesNotChangeContentOrTimestamps() {
        val seeded = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100))
        assertEquals(seeded, SeedMerger.merge(seeded, SevenChakras.seed(200)))
    }
    @Test fun repeatedSeedDoesNotDuplicateAnyIds() {
        var seeded = ContentSnapshot()
        repeat(50) { seeded = SeedMerger.merge(seeded, SevenChakras.seed(100 + it.toLong())) }
        assertEquals(1, seeded.collections.size)
        assertEquals(7, seeded.affirmations.map { it.id }.distinct().size)
    }
    @Test fun upgradePreservesFavouriteNotesAndOriginalCreationTime() {
        val seeded = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100))
        val updated = seeded.copy(affirmations = seeded.affirmations.map { it.copy(isFavourite = true, personalNote = "Mine") })
        val upgrade = SevenChakras.seed(200).copy(version = 2)
        val merged = SeedMerger.merge(updated, upgrade)
        assertEquals(2, merged.seedVersion)
        assertEquals(7, merged.affirmations.size)
        assertTrue(merged.affirmations.all { it.isFavourite && it.personalNote == "Mine" && it.createdAt == 100L })
    }
    @Test fun missingSeedRowsAreRepairedWithoutDuplicatingExistingRows() {
        val seeded = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100)).copy(currentAffirmationId = null)
        val partial = seeded.copy(affirmations = seeded.affirmations.dropLast(1))
        assertEquals(7, SeedMerger.merge(partial, SevenChakras.seed(200)).affirmations.size)
    }
    @Test fun userCollectionsAndContentSurviveSeeding() {
        val merged = SeedMerger.merge(fixture(), SevenChakras.seed(100))
        assertTrue(merged.collections.contains(fixture().collections.single()))
        assertTrue(merged.affirmations.contains(fixture().affirmations.single()))
        assertEquals("a", merged.currentAffirmationId)
    }
    @Test fun newerSeedVersionIsNotDowngraded() {
        val newer = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100)).copy(seedVersion = 99)
        assertEquals(newer, SeedMerger.merge(newer, SevenChakras.seed(200)))
    }
    @Test(expected = InvalidContent::class) fun collidingUserCollectionIsNotOverwritten() {
        val collision = ContentSnapshot(collections = listOf(SevenChakras.seed(100).collection.copy(origin = Origin.USER)))
        SeedMerger.merge(collision, SevenChakras.seed(100))
    }
    @Test fun repositoryReopenSeedsOnceAndDoesNotRewriteExistingFile() = runBlocking {
        val file = File(temporary.root, "content.json")
        JsonAffirmationRepository(AtomicContentFile(file), seed = { SevenChakras.seed(100) }).initialize()
        val initial = file.readBytes()
        JsonAffirmationRepository(AtomicContentFile(file), seed = { SevenChakras.seed(200) }).initialize()
        assertArrayEquals(initial, file.readBytes())
        assertFalse(File(temporary.root, "content.json.bak").exists())
    }
}
