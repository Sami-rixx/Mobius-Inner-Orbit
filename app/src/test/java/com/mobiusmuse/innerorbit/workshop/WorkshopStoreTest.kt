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

internal open class MemorySettings : SettingsRepository {
    override val settings = MutableStateFlow(ContentSettings())
    override suspend fun initialize() = Unit
    override suspend fun setIslandEnabled(enabled: Boolean) { settings.value = settings.value.copy(islandEnabled = enabled) }
    override suspend fun setRecoveryReason(reason: com.mobiusmuse.innerorbit.lifecycle.RecoveryReason?) { settings.value = settings.value.copy(recoveryReason = reason) }
    override suspend fun setRotationMode(mode: com.mobiusmuse.innerorbit.rotation.RotationMode) {
        settings.value = settings.value.copy(rotation = settings.value.rotation.copy(mode = mode))
    }
    override suspend fun setRotationInterval(minutes: Int) {
        settings.value = settings.value.copy(rotation = settings.value.rotation.copy(intervalMinutes = com.mobiusmuse.innerorbit.rotation.RotationSettings.interval(minutes)))
    }
    override suspend fun setBehaviour(setting: BehaviourSetting, enabled: Boolean) {
        settings.value = settings.value.copy(behaviour = settings.value.behaviour.changed(setting, enabled))
    }
    override suspend fun requestPositionReset() {
        settings.value = settings.value.copy(positionResetRevision = PositionResetRevision.next(settings.value.positionResetRevision))
    }
    override suspend fun setAppearance(setting: AppearanceSetting, value: Float) {
        settings.value = settings.value.copy(appearance = settings.value.appearance.changed(setting, value))
    }
    override suspend fun setActiveCollection(id: String) { settings.value = settings.value.copy(activeCollectionId = id) }
    override suspend fun setFavouritesOnly(enabled: Boolean) { settings.value = settings.value.copy(favouritesOnly = enabled) }
}
class WorkshopStoreTest {
    @get:Rule val temporary = TemporaryFolder()
    private val stores = mutableListOf<WorkshopStore>()
    private fun repository() = JsonAffirmationRepository(AtomicContentFile(File(temporary.root, "content.json")), seed = { SevenChakras.seed(100) })
    private suspend fun store(route: WorkshopRoute = WorkshopRoute(), draft: EditorDraft? = null, settings: SettingsRepository = MemorySettings()): WorkshopStore {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val store = WorkshopStore(repository(), settings, scope, route, draft)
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
    private suspend fun awaitSelection(store: WorkshopStore, predicate: (ContentSelection) -> Boolean): ContentSelection =
        withTimeout(5000) { observeContent(store.repository, store.settingsRepository).first(predicate) }

    @Test fun createImmediatelyUpdatesServiceObservationWithoutRestart() = runBlocking {
        val store = store(); val collection = store.repository.createCollection("Custom")
        withTimeout(5000) { store.state.first { it.document.collections.any { c -> c.id == collection.id } } }
        store.edit(collectionId = collection.id)
        store.updateDraft(store.state.value.draft!!.copy(text = "Complete new thought", shortText = "New."))
        store.saveDraft()!!.join()
        val selection = awaitSelection(store) { it.affirmation?.shortText == "New." }
        assertEquals(collection.id, selection.collection!!.id); assertEquals("Complete new thought", selection.affirmation!!.text)
    }
    @Test fun editThenDeleteImmediatelyUpdatesObservedSelection() = runBlocking {
        val store = store(); val id = store.state.value.selection.affirmation!!.id
        store.edit(id); store.updateDraft(store.state.value.draft!!.copy(text = "Changed full text", shortText = "Changed."))
        store.saveDraft()!!.join()
        assertEquals("Changed full text", awaitSelection(store) { it.affirmation?.shortText == "Changed." }.affirmation!!.text)
        store.deleteThought(id)!!.join()
        assertNotEquals(id, awaitSelection(store) { it.affirmation?.id != id }.affirmation!!.id)
    }
    @Test fun explicitNonFavouriteSelectionClearsFilterAndChangesCollection() = runBlocking {
        val store = store(); val collection = store.repository.createCollection("Other")
        val row = store.repository.saveAffirmation(null, AffirmationInput("Full", "Short.", collectionId = collection.id))
        store.filterFavourites(true)!!.join(); store.showOnIsland(row.id)!!.join()
        assertEquals(row.id, awaitSelection(store) { it.affirmation?.id == row.id }.affirmation!!.id)
        assertFalse((store.settingsRepository as MemorySettings).settings.value.favouritesOnly)
    }
    @Test fun emptyFavouritesNeverLeaksUnfilteredContent() = runBlocking {
        val store = store(); store.filterFavourites(true)!!.join()
        assertNull(awaitSelection(store) { it.affirmation == null }.affirmation)
        store.filterFavourites(false)!!.join()
        assertNotNull(awaitSelection(store) { it.affirmation != null }.affirmation)
    }
    @Test fun deletingActiveCollectionObservesSafeFallback() = runBlocking {
        val store = store(); val collection = store.repository.createCollection("Temporary")
        val row = store.repository.saveAffirmation(null, AffirmationInput("Full", "Short.", collectionId = collection.id))
        store.showOnIsland(row.id)!!.join(); store.deleteCollection(collection.id)!!.join()
        assertEquals(SevenChakras.COLLECTION_ID, awaitSelection(store) { it.collection?.id != collection.id }.collection!!.id)
    }
    @Test fun browsingListsNeverChangesLiveSelection() = runBlocking {
        val store = store(); val before = awaitSelection(store) { it.affirmation != null }
        store.navigate(WorkshopRoute(WorkshopPage.FAVOURITES))
        assertEquals(before, awaitSelection(store) { true })
    }
    @Test fun selectingDeletedRowFailsWithoutChangingSelection() = runBlocking {
        val store = store(); val before = awaitSelection(store) { it.affirmation != null }
        store.showOnIsland("missing")!!.join()
        assertNotNull(store.state.value.error); assertEquals(before, awaitSelection(store) { true })
    }
    @Test fun collectionActivationRetainsFavouritesFilter() = runBlocking {
        val store = store(); val collection = store.repository.createCollection("Empty")
        store.filterFavourites(true)!!.join(); store.activateCollection(collection.id)!!.join()
        val selection = awaitSelection(store) { it.collection?.id == collection.id }
        assertNull(selection.affirmation)
        assertTrue((store.settingsRepository as MemorySettings).settings.value.favouritesOnly)
    }

    @Test fun settingsFailureAfterContentSaveRetainsDraftAndRetryDoesNotDuplicate() = runBlocking {
        val settings = object : MemorySettings() {
            var fail = true
            override suspend fun setActiveCollection(id: String) {
                if (fail) { fail = false; throw java.io.IOException("Injected settings failure") }
                super.setActiveCollection(id)
            }
        }
        val store = store(settings = settings); store.edit()
        val draft = store.state.value.draft!!.copy(text = "Durable once", shortText = "Once.")
        store.updateDraft(draft); store.saveDraft()!!.join()
        assertEquals(draft, store.state.value.draft); assertNotNull(store.state.value.error)
        assertNotNull(store.state.value.route.affirmationId)
        store.saveDraft()!!.join()
        assertEquals(8, store.repository.snapshot.value.affirmations.size)
        assertNull(store.state.value.draft); assertEquals("Once.", awaitSelection(store) { it.affirmation?.shortText == "Once." }.affirmation!!.shortText)
    }

    @Test fun behaviourAndResetActionsUpdateObservedStoreWithoutRestart() = runBlocking {
        val store = store(); store.navigate(WorkshopRoute(WorkshopPage.SETTINGS))
        store.setBehaviour(BehaviourSetting.HIDE_IN_LANDSCAPE, true)!!.join()
        store.resetPosition()!!.join()
        val observed = withTimeout(5000) { store.state.first { it.settings.positionResetRevision == 1L } }
        assertTrue(observed.settings.behaviour.hideInLandscape); assertEquals(WorkshopPage.SETTINGS, observed.route.page)
    }
    @Test fun appearanceChangeDoesNotDiscardEditorDraft() = runBlocking {
        val store = store(); store.edit(); val draft = store.state.value.draft!!.copy(text = "Unsaved")
        store.updateDraft(draft); store.setAppearance(AppearanceSetting.OPACITY, .5f)
        withTimeout(5000) { store.state.first { it.settings.appearance.opacity == .5f } }
        assertEquals(draft, store.state.value.draft)
    }
    @Test fun failedBehaviourWriteReportsErrorAndKeepsDurableState() = runBlocking {
        val settings = object : MemorySettings() {
            override suspend fun setBehaviour(setting: BehaviourSetting, enabled: Boolean) { throw java.io.IOException("Injected") }
        }
        val store = store(settings = settings)
        store.setBehaviour(BehaviourSetting.HAPTICS, true)!!.join()
        assertNotNull(store.state.value.error); assertFalse(store.state.value.settings.behaviour.hapticsEnabled)
    }

}
