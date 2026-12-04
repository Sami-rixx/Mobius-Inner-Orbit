package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.AffirmationRepository
import com.mobiusmuse.innerorbit.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Plain Kotlin presentation store; holds no Activity, View or Android Context. Retained on rotation. */
internal class WorkshopStore(
    val repository: AffirmationRepository,
    val settingsRepository: SettingsRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    initialRoute: WorkshopRoute = WorkshopRoute(),
) {
    private val mutable = MutableStateFlow(WorkshopState(route = initialRoute))
    val state = mutable.asStateFlow()

    init {
        scope.launch {
            try {
                settingsRepository.initialize()
                repository.initialize()
                combine(repository.snapshot, settingsRepository.settings) { document, settings -> document to settings }
                    .collect { (document, settings) ->
                        mutable.value = mutable.value.copy(document = document, settings = settings, loaded = true,
                            route = WorkshopRouting.normalize(mutable.value.route, document))
                    }
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (_: Exception) { mutable.value = mutable.value.copy(error = "Local content could not be loaded. Reopen Workshop to retry; do not clear app data.") }
        }
    }

    fun navigate(route: WorkshopRoute) {
        mutable.value = mutable.value.copy(route = if (mutable.value.loaded) WorkshopRouting.normalize(route, mutable.value.document) else route,
            error = null)
    }
    fun back() { navigate(WorkshopRoute()) }
    fun close() { scope.cancel() }
}
