package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.AffirmationRepository
import com.mobiusmuse.innerorbit.content.Origin
import com.mobiusmuse.innerorbit.settings.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Context-free retained presentation store; durable writes, never widgets, determine success. */
internal class WorkshopStore(
    val repository: AffirmationRepository, val settingsRepository: SettingsRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    initialRoute: WorkshopRoute = WorkshopRoute(), initialDraft: EditorDraft? = null,
    initialCollectionName: String? = null,
) {
    private val mutable = MutableStateFlow(WorkshopState(route = initialRoute, draft = initialDraft,
        collectionName = initialCollectionName ?: ""))
    val state = mutable.asStateFlow()
    init {
        scope.launch {
            try {
                settingsRepository.initialize()
                repository.initialize()
                combine(repository.snapshot, settingsRepository.settings) { document, settings -> document to settings }
                    .collect { (document, settings) ->
                        val old = mutable.value
                        val route = WorkshopRouting.normalize(old.route, document)
                        var next = old.copy(document = document, settings = settings, loaded = true, route = route)
                        if (!old.loaded && route.page == WorkshopPage.EDITOR) {
                            val original = document.affirmations.find { it.id == route.affirmationId }?.let(EditorDraft::from)
                                ?: EditorDraft(collectionId = route.collectionId ?: document.collections.firstOrNull()?.id ?: "")
                            next = next.copy(draft = old.draft ?: original, originalDraft = original)
                        }
                        if (!old.loaded && route.page == WorkshopPage.COLLECTION_FORM) {
                            val name = document.collections.find { it.id == route.collectionId }?.name ?: ""
                            next = next.copy(collectionName = initialCollectionName ?: name, originalCollectionName = name)
                        }
                        mutable.value = next
                    }
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: Exception) { mutable.value = mutable.value.copy(error = "Local content could not be loaded. Reopen Workshop to retry; do not clear app data.") }
        }
    }
    fun navigate(route: WorkshopRoute) {
        if (mutable.value.busy) return
        mutable.value = mutable.value.copy(route = if (mutable.value.loaded) WorkshopRouting.normalize(route, mutable.value.document) else route,
            error = null, draft = null, originalDraft = null)
    }
    fun back() { navigate(WorkshopRouting.back(mutable.value.route)) }
    fun error(message: String) { mutable.value = mutable.value.copy(error = message) }
    fun edit(id: String? = null, collectionId: String? = null) {
        if (!mutable.value.loaded || mutable.value.busy) return
        val old = mutable.value
        val existing = id?.let { requested -> old.document.affirmations.find { it.id == requested } }
        if (id != null && existing == null) { error("Thought no longer exists."); return }
        val draft = existing?.let(EditorDraft::from) ?: EditorDraft(collectionId = collectionId ?: old.selection.collection?.id ?: old.collections.firstOrNull()?.id ?: "")
        mutable.value = old.copy(route = WorkshopRoute(WorkshopPage.EDITOR, draft.collectionId, id, old.route.page == WorkshopPage.FAVOURITES),
            draft = draft, originalDraft = draft, error = null)
    }
    fun editCollection(id: String? = null) {
        if (!mutable.value.loaded || mutable.value.busy) return
        val collection = mutable.value.document.collections.find { it.id == id }
        if (id != null && (collection == null || collection.origin != Origin.USER)) { error("Built-in collections cannot be renamed."); return }
        val name = collection?.name ?: ""
        mutable.value = mutable.value.copy(route = WorkshopRoute(WorkshopPage.COLLECTION_FORM, id), collectionName = name,
            originalCollectionName = name, error = null)
    }
    fun updateDraft(draft: EditorDraft) { if (!mutable.value.busy) mutable.value = mutable.value.copy(draft = draft) }
    fun updateCollectionName(name: String) { if (!mutable.value.busy) mutable.value = mutable.value.copy(collectionName = name) }

    fun saveDraft() = action {
        val old = mutable.value
        val draft = old.draft ?: throw IllegalArgumentException("No editor draft.")
        val saved = repository.saveAffirmation(old.route.affirmationId, draft.input())
        // If a later settings write fails, retry edits this durable row, never duplicates it.
        mutable.value = mutable.value.copy(document = repository.snapshot.value,
            route = old.route.copy(affirmationId = saved.id))
        selectForIsland(saved.id)
        mutable.value = mutable.value.copy(document = repository.snapshot.value,
            route = WorkshopRoute(WorkshopPage.COLLECTION, saved.collectionId), draft = null, originalDraft = null)
    }
    fun saveCollection() = action {
        val old = mutable.value
        val id = old.route.collectionId
        val created = if (id == null) repository.createCollection(old.collectionName).id else {
            repository.renameCollection(id, old.collectionName); id
        }
        mutable.value = mutable.value.copy(document = repository.snapshot.value, route = WorkshopRoute(WorkshopPage.COLLECTION, created))
    }
    fun deleteThought(id: String) = action { repository.deleteAffirmation(id) }
    fun deleteCollection(id: String) = action {
        repository.deleteCollection(id)
        mutable.value = mutable.value.copy(document = repository.snapshot.value, route = WorkshopRoute())
    }
    fun toggleFavourite(id: String) = action { repository.toggleFavourite(id) }
    fun showOnIsland(id: String) = action { selectForIsland(id) }
    fun activateCollection(id: String) = action {
        require(repository.snapshot.value.collections.any { it.id == id }) { "Collection no longer exists." }
        settingsRepository.setActiveCollection(id)
    }
    fun filterFavourites(enabled: Boolean) = action { settingsRepository.setFavouritesOnly(enabled) }
    private suspend fun selectForIsland(id: String) {
        val row = repository.snapshot.value.affirmations.find { it.id == id }
            ?: throw NoSuchElementException("Thought no longer exists.")
        repository.selectAffirmation(id)
        settingsRepository.setActiveCollection(row.collectionId)
        // Explicit selection is visible even when the selected thought isn't a favourite.
        settingsRepository.setFavouritesOnly(false)
    }

    private fun action(block: suspend () -> Unit): kotlinx.coroutines.Job? {
        if (!mutable.value.loaded || mutable.value.busy) return null
        mutable.value = mutable.value.copy(busy = true, error = null)
        return scope.launch {
            try { block()
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: IOException) { error("Operation did not complete. Check free storage and retry; any editor draft is retained.")
            } catch (invalid: IllegalArgumentException) { error(invalid.message ?: "Check the form and try again.")
            } catch (missing: NoSuchElementException) { error(missing.message ?: "This item no longer exists.")
            } catch (_: Exception) { error("Operation failed; no success was reported. Keep your draft and retry.")
            } finally { mutable.value = mutable.value.copy(busy = false) }
        }
    }
    fun setRotationMode(mode: com.mobiusmuse.innerorbit.rotation.RotationMode) = action { settingsRepository.setRotationMode(mode) }
    fun setRotationInterval(minutes: Int) = action { settingsRepository.setRotationInterval(minutes) }
    fun setBehaviour(setting: com.mobiusmuse.innerorbit.settings.BehaviourSetting, enabled: Boolean) =
        action { settingsRepository.setBehaviour(setting, enabled) }
    fun resetPosition() = action { settingsRepository.requestPositionReset() }

    private val appearanceWrites = mutableMapOf<com.mobiusmuse.innerorbit.settings.AppearanceSetting, kotlinx.coroutines.Job>()
    fun setAppearance(setting: com.mobiusmuse.innerorbit.settings.AppearanceSetting, value: Float) {
        appearanceWrites.remove(setting)?.cancel()
        appearanceWrites[setting] = scope.launch {
            try { settingsRepository.setAppearance(setting, value)
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: Exception) { error("Setting could not be saved. Retry; the last durable value remains active.") }
        }
    }
    fun close() { scope.cancel() }
}
