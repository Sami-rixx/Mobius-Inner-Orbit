package com.mobiusmuse.innerorbit.rotation

import com.mobiusmuse.innerorbit.content.*
import com.mobiusmuse.innerorbit.settings.ContentSettings
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RotationRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()
    private val file get() = File(temporary.root, "content.json")
    private fun repo() = JsonAffirmationRepository(AtomicContentFile(file), seed = { SevenChakras.seed(100) })
    @Test fun automaticSequentialCursorPersistsAcrossRestart() = runBlocking {
        val repo = repo(); val first = repo.current(ContentSettings()).affirmation!!.id
        val next = repo.rotate(ContentSettings(), RotationMode.SEQUENTIAL).affirmation!!.id
        assertNotEquals(first, next)
        val reopened = repo(); assertEquals(next, reopened.current(ContentSettings()).affirmation!!.id)
    }
    @Test fun shuffleUsesOnlyFavouritesInActiveCollection() = runBlocking {
        val repo = repo(); repo.initialize(); val rows = repo.snapshot.value.affirmations.take(2)
        rows.forEach { repo.toggleFavourite(it.id) }; repo.selectAffirmation(rows[0].id)
        assertEquals(rows[1].id, repo.rotate(ContentSettings(favouritesOnly = true), RotationMode.SHUFFLE).affirmation!!.id)
    }
    @Test fun filteredEmptyRotationDoesNotEraseCursorOrLeakUnfilteredRow() = runBlocking {
        val repo = repo(); val current = repo.current(ContentSettings()).affirmation!!.id
        assertNull(repo.rotate(ContentSettings(favouritesOnly = true), RotationMode.SEQUENTIAL).affirmation)
        assertEquals(current, repo.snapshot.value.currentAffirmationId)
    }
    @Test fun failedAutomaticWriteDoesNotPublishOrPersistAdvance() = runBlocking {
        val good = repo(); good.current(ContentSettings()); val bytes = file.readBytes()
        val repo = JsonAffirmationRepository(AtomicContentFile(file) { if (it == file) throw IOException("Injected") })
        repo.initialize(); val before = repo.snapshot.value
        try { repo.rotate(ContentSettings(), RotationMode.SEQUENTIAL); fail("Expected save failure") } catch (_: IOException) { }
        assertEquals(before, repo.snapshot.value); assertArrayEquals(bytes, file.readBytes())
    }
    @Test fun manualPreviousNextWrapAndPersist() = runBlocking {
        val repo = repo(); val first = repo.current(ContentSettings()).affirmation!!.id
        val previous = repo.previous(ContentSettings()).affirmation!!.id
        assertNotEquals(first, previous); assertEquals(first, repo.next(ContentSettings()).affirmation!!.id)
        assertEquals(first, repo().current(ContentSettings()).affirmation!!.id)
    }
}
