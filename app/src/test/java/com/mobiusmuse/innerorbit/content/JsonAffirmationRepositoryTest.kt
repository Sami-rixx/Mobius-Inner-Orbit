package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.ContentSettings
import java.io.File
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class JsonAffirmationRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()
    private val file get() = File(temporary.root, "content.json")
    private val settings = ContentSettings()
    private fun repository() = JsonAffirmationRepository(AtomicContentFile(file),
        seed = { SevenChakras.seed(100) }, clock = { 200 })

    @Test fun currentCommitsCursorAndReopenRestoresSameAffirmation() = runBlocking {
        val first = repository()
        val selected = first.current(settings)
        assertNotNull(selected.affirmation)
        assertEquals(selected, repository().current(settings))
        assertEquals(selected.affirmation!!.id, ContentJson.decode(file.readBytes()).currentAffirmationId)
    }
    @Test fun nextCursorSurvivesRepositoryRecreation() = runBlocking {
        val repo = repository()
        repo.current(settings)
        val next = repo.next(settings)
        assertEquals("I welcome creativity.", next.affirmation!!.shortText)
        assertEquals(next, repository().current(settings))
    }
    @Test fun previousRestoresEarlierRowAndWraps() = runBlocking {
        val repo = repository()
        val first = repo.current(settings)
        repo.next(settings)
        assertEquals(first, repo.previous(settings))
        assertEquals("I live with purpose.", repo.previous(settings).affirmation!!.shortText)
    }
    @Test fun favouriteTogglePersistsAndDoesNotChangeOtherFields() = runBlocking {
        val repo = repository()
        val original = repo.current(settings).affirmation!!
        val fav = repo.toggleFavourite(original.id)
        assertTrue(fav.isFavourite)
        assertEquals(original.copy(isFavourite = true, updatedAt = 200), fav)
        assertEquals(fav, repository().current(settings.copy(favouritesOnly = true)).affirmation)
    }
    @Test fun doubleToggleRestoresFlag() = runBlocking {
        val repo = repository()
        val row = repo.current(settings).affirmation!!
        repo.toggleFavourite(row.id)
        assertFalse(repo.toggleFavourite(row.id).isFavourite)
    }
    @Test fun unfavouritingLastFavouriteProducesEmptyFilteredSelection() = runBlocking {
        val repo = repository()
        val row = repo.current(settings).affirmation!!
        repo.toggleFavourite(row.id)
        assertNotNull(repo.current(settings.copy(favouritesOnly = true)).affirmation)
        repo.toggleFavourite(row.id)
        assertNull(repo.current(settings.copy(favouritesOnly = true)).affirmation)
    }
    @Test fun unknownFavouriteIdDoesNotWriteOrPublish() = runBlocking {
        val repo = repository()
        repo.initialize()
        val before = file.readBytes()
        val snapshot = repo.snapshot.value
        try { repo.toggleFavourite("missing"); fail("Unknown ID should fail") } catch (_: NoSuchElementException) { }
        assertArrayEquals(before, file.readBytes())
        assertEquals(snapshot, repo.snapshot.value)
    }
    @Test fun failedFavouriteWriteNeverPublishesFalseSuccess() = runBlocking {
        val original = repository().current(settings).affirmation!!
        val failing = JsonAffirmationRepository(AtomicContentFile(file) { if (it == file) throw IOException("Injected") })
        failing.initialize()
        try { failing.toggleFavourite(original.id); fail("Expected failure") } catch (_: IOException) { }
        assertFalse(failing.snapshot.value.affirmations.first { it.id == original.id }.isFavourite)
        assertFalse(repository().current(settings).affirmation!!.isFavourite)
    }
    @Test fun concurrentTogglesAreSerializedWithoutLostUpdates() = runBlocking {
        val repo = repository()
        val row = repo.current(settings).affirmation!!
        coroutineScope { (1..20).map { async { repo.toggleFavourite(row.id) } }.awaitAll() }
        assertFalse(repo.current(settings).affirmation!!.isFavourite)
        assertFalse(repository().current(settings).affirmation!!.isFavourite)
    }
    @Test fun seedUpgradeDoesNotOverwriteExistingFavouriteOrCursor() = runBlocking {
        val repo = repository()
        repo.current(settings)
        val next = repo.next(settings).affirmation!!
        repo.toggleFavourite(next.id)
        val upgrade = JsonAffirmationRepository(AtomicContentFile(file), seed = { SevenChakras.seed(300).copy(version = 2) })
        assertEquals(next.id, upgrade.current(settings).affirmation!!.id)
        assertTrue(upgrade.current(settings).affirmation!!.isFavourite)
        assertEquals(7, upgrade.snapshot.value.affirmations.size)
    }
    @Test fun noChangeCurrentDoesNotRewriteDocument() = runBlocking {
        val repo = repository()
        repo.current(settings)
        val primary = file.readBytes()
        val backup = File(temporary.root, "content.json.bak").readBytes()
        repeat(5) { repo.current(settings) }
        assertArrayEquals(primary, file.readBytes())
        assertArrayEquals(backup, File(temporary.root, "content.json.bak").readBytes())
    }
    @Test fun backwardClockDoesNotCreateInvalidUpdatedTimestamp() = runBlocking {
        val original = repository().current(settings).affirmation!!
        val backwards = JsonAffirmationRepository(AtomicContentFile(file), clock = { 1 })
        assertTrue(backwards.toggleFavourite(original.id).updatedAt >= original.updatedAt)
    }
}
