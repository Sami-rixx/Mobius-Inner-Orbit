package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.*
import com.mobiusmuse.innerorbit.settings.*
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

internal class MemorySettings : SettingsRepository {
    override val settings = MutableStateFlow(ContentSettings())
    override suspend fun initialize() = Unit
    override suspend fun setActiveCollection(id: String) { settings.value = settings.value.copy(activeCollectionId = id) }
    override suspend fun setFavouritesOnly(enabled: Boolean) { settings.value = settings.value.copy(favouritesOnly = enabled) }
}
class WorkshopStoreTest {
    @get:Rule val temporary = TemporaryFolder()
    private val stores = mutableListOf<WorkshopStore>()
    private fun repository() = JsonAffirmationRepository(AtomicContentFile(File(temporary.root, "content.json")), seed = { SevenChakras.seed(100) })
    private suspend fun store(route: WorkshopRoute = WorkshopRoute(), draft: EditorDraft? = null): WorkshopStore {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val store = WorkshopStore(repository(), MemorySettings(), scope, route, draft)
        stores.add(store)
        withTimeout(5000) { store.state.first { it.loaded } }
        return store
    }
    @After fun cleanup() { stores.forEach { it.close() } }
    @Test fun loadedHomeUsesRepositorySelection() = runBlocking {
        val store = store(); assertEquals("I am grounded.", store.state.value.selection.affirmation!!.shortText)
    }
    @Test fun editorDraftTracksEveryFieldAndDirtyState() = runBlocking {
        val store = store(); store.edit()
        assertFalse(store.state.value.dirty)
        val draft = store.state.value.draft!!.copy(text = "Full", shortText = "Short", personalNote = "Note", attribution = "Author")
        store.updateDraft(draft); assertTrue(store.state.value.dirty); assertEquals(draft, store.state.value.draft)
    }
    @Test fun validationFailureKeepsDraftAndEditor() = runBlocking {
        val store = store(); store.edit(); val draft = store.state.value.draft!!
        store.saveDraft()!!.join()
        assertEquals(WorkshopPage.EDITOR, store.state.value.route.page); assertEquals(draft, store.state.value.draft)
        assertNotNull(store.state.value.error); assertFalse(store.state.value.busy)
    }
    @Test fun successfulSaveRoutesBackToAssignedCollection() = runBlocking {
        val store = store(); store.edit()
        store.updateDraft(store.state.value.draft!!.copy(text = "Full custom", shortText = "Custom."))
        store.saveDraft()!!.join()
        assertEquals(WorkshopPage.COLLECTION, store.state.value.route.page); assertNull(store.state.value.draft)
        assertEquals(8, store.state.value.document.affirmations.size)
    }
    @Test fun favouritesEditorBackRouteIsPreserved() = runBlocking {
        val store = store(); store.navigate(WorkshopRoute(WorkshopPage.FAVOURITES))
        store.edit(store.state.value.document.affirmations.first().id); store.back()
        assertEquals(WorkshopPage.FAVOURITES, store.state.value.route.page)
    }
    @Test fun restoredDraftDoesNotGetOverwrittenByInitialRepositoryEmission() = runBlocking {
        val draft = EditorDraft("Unsaved full", "Unsaved.", "Private", "Attribution", SevenChakras.COLLECTION_ID)
        val store = store(WorkshopRoute(WorkshopPage.EDITOR, SevenChakras.COLLECTION_ID), draft)
        assertEquals(draft, store.state.value.draft); assertTrue(store.state.value.dirty)
    }
    @Test fun collectionRenameProtectsBuiltInInPresentationToo() = runBlocking {
        val store = store(); store.editCollection(SevenChakras.COLLECTION_ID)
        assertEquals(WorkshopPage.HOME, store.state.value.route.page); assertNotNull(store.state.value.error)
    }
    @Test fun editingExistingRowRetainsOptionalMetadata() = runBlocking {
        val store = store(); val row = store.repository.saveAffirmation(null, AffirmationInput("Full", "Short.", "Note", "Author", SevenChakras.COLLECTION_ID))
        withTimeout(5000) { store.state.first { it.document.affirmations.any { a -> a.id == row.id } } }
        store.edit(row.id); assertEquals(EditorDraft.from(row), store.state.value.draft)
    }
}
