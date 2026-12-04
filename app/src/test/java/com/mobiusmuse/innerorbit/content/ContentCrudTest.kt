package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.ContentSettings
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ContentCrudTest {
    @get:Rule val temporary = TemporaryFolder()
    private val file get() = File(temporary.root, "content.json")
    private fun repo() = JsonAffirmationRepository(AtomicContentFile(file), seed = { SevenChakras.seed(100) }, clock = { 200 })
    private fun input(collectionId: String) = AffirmationInput("My complete thought.", "My thought.", "Note", "Author", collectionId)

    @Test fun createRenameDeleteUserCollectionPersists() = runBlocking {
        val repo = repo(); val collection = repo.createCollection("  Intentions  ")
        assertEquals(Origin.USER, collection.origin); assertEquals("Intentions", collection.name)
        repo.renameCollection(collection.id, "Daily intentions")
        val reopened = repo(); reopened.initialize()
        assertEquals("Daily intentions", reopened.snapshot.value.collections.first { it.id == collection.id }.name)
        assertEquals(collection.slug, reopened.snapshot.value.collections.first { it.id == collection.id }.slug)
        repo.deleteCollection(collection.id)
        assertTrue(repo.snapshot.value.collections.none { it.id == collection.id })
    }
    @Test fun builtInCollectionCannotBeDeletedOrRenamed() = runBlocking {
        val repo = repo(); repo.initialize(); val before = file.readBytes()
        try { repo.deleteCollection(SevenChakras.COLLECTION_ID); fail("Protected") } catch (_: IllegalArgumentException) { }
        try { repo.renameCollection(SevenChakras.COLLECTION_ID, "New"); fail("Protected") } catch (_: IllegalArgumentException) { }
        assertArrayEquals(before, file.readBytes())
    }
    @Test fun sameCollectionNamesStillHaveStableUniqueSlugsAndIds() = runBlocking {
        val repo = repo(); val a = repo.createCollection("Focus"); val b = repo.createCollection("Focus")
        assertNotEquals(a.id, b.id); assertNotEquals(a.slug, b.slug)
    }
    @Test fun createAndEditEveryAffirmationFieldPreservesIdentity() = runBlocking {
        val repo = repo(); val collection = repo.createCollection("Mine")
        val created = repo.saveAffirmation(null, input(collection.id)); repo.toggleFavourite(created.id)
        val edited = repo.saveAffirmation(created.id, input(SevenChakras.COLLECTION_ID).copy(text = "Changed", shortText = "New.", personalNote = "Changed note", attribution = "Changed author"))
        assertEquals(created.id, edited.id); assertEquals(created.createdAt, edited.createdAt); assertTrue(edited.isFavourite)
        assertEquals("Changed note", edited.personalNote); assertEquals("Changed author", edited.attribution)
        assertEquals(SevenChakras.COLLECTION_ID, edited.collectionId)
    }
    @Test fun blankOptionalFieldsPersistAsNull() = runBlocking {
        val repo = repo(); val row = repo.saveAffirmation(null, input(SevenChakras.COLLECTION_ID).copy(personalNote = " ", attribution = ""))
        assertNull(row.personalNote); assertNull(row.attribution)
    }
    @Test fun invalidDraftNeverWritesOrChangesState() = runBlocking {
        val repo = repo(); repo.initialize(); val bytes = file.readBytes(); val state = repo.snapshot.value
        try { repo.saveAffirmation(null, input(SevenChakras.COLLECTION_ID).copy(shortText = "\n")); fail("Invalid") } catch (_: IllegalArgumentException) { }
        assertArrayEquals(bytes, file.readBytes()); assertEquals(state, repo.snapshot.value)
    }
    @Test fun staleEditDoesNotSilentlyCreateNewThought() = runBlocking {
        val repo = repo(); repo.initialize()
        try { repo.saveAffirmation("missing", input(SevenChakras.COLLECTION_ID)); fail("Stale edit") } catch (_: NoSuchElementException) { }
        assertEquals(7, repo.snapshot.value.affirmations.size)
    }
    @Test fun unknownAssignedCollectionIsRejected() = runBlocking {
        try { repo().saveAffirmation(null, input("missing")); fail("Orphan") } catch (_: IllegalArgumentException) { }
    }
    @Test fun deletingCurrentThoughtClearsReferenceAndSelectsSafeFallback() = runBlocking {
        val repo = repo(); val row = repo.current(ContentSettings()).affirmation!!
        repo.deleteAffirmation(row.id)
        assertNull(repo.snapshot.value.currentAffirmationId)
        assertNotEquals(row.id, repo.current(ContentSettings()).affirmation!!.id)
    }
    @Test fun deletingCollectionCascadesRowsAndFavouritesWithoutOrphans() = runBlocking {
        val repo = repo(); val collection = repo.createCollection("Mine")
        val row = repo.saveAffirmation(null, input(collection.id)); repo.toggleFavourite(row.id); repo.selectAffirmation(row.id)
        repo.deleteCollection(collection.id)
        ContentIntegrity.validate(repo.snapshot.value)
        assertTrue(repo.snapshot.value.affirmations.none { it.id == row.id }); assertNull(repo.snapshot.value.currentAffirmationId)
    }
    @Test fun deletedSeedDoesNotReturnOnRestartOrUpgrade() = runBlocking {
        val repo = repo(); val id = repo.current(ContentSettings()).affirmation!!.id; repo.deleteAffirmation(id)
        val reopened = repo(); reopened.initialize(); assertEquals(6, reopened.snapshot.value.affirmations.size)
        val upgraded = SeedMerger.merge(reopened.snapshot.value, SevenChakras.seed(300).copy(version = 2))
        assertEquals(6, upgraded.affirmations.size); assertTrue(id in upgraded.seedDeletions)
    }
    @Test fun editedSeedSurvivesRestartUpgradeAndCollectionMove() = runBlocking {
        val repo = repo(); val id = repo.current(ContentSettings()).affirmation!!.id
        val collection = repo.createCollection("Personal")
        val row = repo.saveAffirmation(id, input(collection.id))
        val reopened = repo(); reopened.initialize()
        val upgraded = SeedMerger.merge(reopened.snapshot.value, SevenChakras.seed(300).copy(version = 2))
        assertEquals(row, upgraded.affirmations.find { it.id == id }); assertTrue(id in upgraded.seedOverrides)
    }
    @Test fun cascadingMovedSeedDeletionIsAlsoRemembered() = runBlocking {
        val repo = repo(); val id = repo.current(ContentSettings()).affirmation!!.id
        val collection = repo.createCollection("Personal"); repo.saveAffirmation(id, input(collection.id)); repo.deleteCollection(collection.id)
        val reopened = repo(); reopened.initialize()
        assertTrue(reopened.snapshot.value.affirmations.none { it.id == id })
        assertFalse(id in reopened.snapshot.value.seedOverrides); assertTrue(id in reopened.snapshot.value.seedDeletions)
    }
    @Test fun schemaOneMigratesWithoutLosingContentAndNextWriteUsesSchemaTwo() = runBlocking {
        val legacy = JSONObject(String(ContentJson.encode(fixture()))).put("schemaVersion", 1)
        legacy.remove("seedOverrides"); legacy.remove("seedDeletions"); file.writeText(legacy.toString())
        val repo = JsonAffirmationRepository(AtomicContentFile(file)); repo.initialize()
        assertEquals(fixture(), repo.snapshot.value)
        repo.renameCollection("c", "Migrated")
        assertEquals(2, JSONObject(file.readText()).getInt("schemaVersion")); assertEquals("Personal note", repo.snapshot.value.affirmations.single().personalNote)
    }
    @Test fun failedCrudWriteNeverReportsOrPublishesSuccess() = runBlocking {
        val repo = repo(); repo.initialize(); val original = file.readBytes()
        val failing = JsonAffirmationRepository(AtomicContentFile(file) { if (it == file) throw IOException("Injected") })
        failing.initialize()
        try { failing.createCollection("Never committed"); fail("Should fail") } catch (_: IOException) { }
        assertArrayEquals(original, file.readBytes()); assertEquals(1, failing.snapshot.value.collections.size)
    }
    @Test fun selectingMissingThoughtIsRejectedWithoutWriting() = runBlocking {
        val repo = repo(); repo.initialize(); val before = file.readBytes()
        try { repo.selectAffirmation("missing"); fail("Missing") } catch (_: IllegalArgumentException) { }
        assertArrayEquals(before, file.readBytes())
    }
}
