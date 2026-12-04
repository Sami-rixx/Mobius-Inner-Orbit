package com.mobiusmuse.innerorbit

import android.app.Activity
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.net.Uri
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import com.mobiusmuse.innerorbit.workshop.WorkshopStore
import com.mobiusmuse.innerorbit.workshop.WorkshopScreen
import com.mobiusmuse.innerorbit.workshop.WorkshopPage
import com.mobiusmuse.innerorbit.workshop.WorkshopRouting
import com.mobiusmuse.innerorbit.workshop.EditorDraft
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.mobiusmuse.innerorbit.overlay.OverlayRuntime
import com.mobiusmuse.innerorbit.overlay.OverlayService
import com.mobiusmuse.innerorbit.permission.PermissionCoordinator

/** Native Workshop host; accepted permission/service coordination remains here. */
class MainActivity : Activity() {
    private lateinit var screen: WorkshopScreen
    private lateinit var store: WorkshopStore
    private lateinit var permissions: PermissionCoordinator
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var renderJob: Job? = null
    private val runtimeObserver: () -> Unit = { refreshStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val graph = (application as OrbitApplication).content
        @Suppress("DEPRECATION")
        val retained = lastNonConfigurationInstance as? WorkshopStore
        store = retained ?: WorkshopStore(graph.affirmations, graph.settings,
            initialRoute = WorkshopRouting.restore(savedInstanceState?.getString("workshop.page"), savedInstanceState?.getString("workshop.collection"),
                savedInstanceState?.getString("workshop.affirmation"), savedInstanceState?.getBoolean("workshop.favourites") ?: false),
            initialDraft = savedInstanceState?.takeIf { it.getBoolean("workshop.hasDraft") }?.let {
                EditorDraft(it.getString("draft.text") ?: "", it.getString("draft.preview") ?: "", it.getString("draft.note") ?: "",
                    it.getString("draft.attribution") ?: "", it.getString("draft.collection") ?: "")
            }, initialCollectionName = savedInstanceState?.getString("workshop.collectionName"))
        screen = WorkshopScreen(this, store, onEnable = { permissions.requestEnable() }, onDisable = {
            stopService(Intent(this, OverlayService::class.java))
            screen.message(getString(R.string.disabled_feedback))
            refreshStatus()
        }, onFixOverlay = {
            openPermissionSettings(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }, onFixNotifications = {
            openPermissionSettings(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        })
        permissions = PermissionCoordinator(this, ::enableIsland) { screen.message(it) }
        permissions.restore(savedInstanceState)
    }

    @Deprecated("Framework Activity retention avoids an unnecessary UI framework dependency")
    override fun onRetainNonConfigurationInstance(): Any = store

    @Deprecated("Framework Activity back handling")
    override fun onBackPressed() {
        if (store.state.value.busy) return
        if (store.state.value.route.page != WorkshopPage.HOME) screen.requestBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        uiScope.cancel()
        if (!isChangingConfigurations) store.close()
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        OverlayRuntime.observe(runtimeObserver)
        renderJob = uiScope.launch { store.state.collect { screen.render(it) } }
    }

    override fun onResume() {
        super.onResume()
        OverlayRuntime.collapseForNavigation?.invoke()
        if (!Settings.canDrawOverlays(this) && OverlayRuntime.phase != OverlayRuntime.Phase.OFF) {
            stopService(Intent(this, OverlayService::class.java))
        }
        refreshStatus()
    }

    override fun onStop() {
        renderJob?.cancel()
        renderJob = null
        OverlayRuntime.removeObserver(runtimeObserver)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        permissions.save(outState)
        outState.putString("workshop.page", store.state.value.route.page.name)
        outState.putString("workshop.collection", store.state.value.route.collectionId)
        val state = store.state.value
        outState.putString("workshop.affirmation", state.route.affirmationId)
        outState.putBoolean("workshop.favourites", state.route.returnToFavourites)
        outState.putString("workshop.collectionName", state.collectionName)
        state.draft?.let {
            outState.putBoolean("workshop.hasDraft", true)
            outState.putString("draft.text", it.text); outState.putString("draft.preview", it.shortText)
            outState.putString("draft.note", it.personalNote); outState.putString("draft.attribution", it.attribution)
            outState.putString("draft.collection", it.collectionId)
        }
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Framework callback required for API 26+ without an Activity dependency")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        permissions.onActivityResult(requestCode)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        this.permissions.onRequestPermissionsResult(requestCode, grantResults)
        refreshStatus()
    }

    private fun enableIsland() {
        if (!Settings.canDrawOverlays(this)) {
            screen.message(getString(R.string.overlay_permission_missing))
            return
        }
        if (OverlayRuntime.phase != OverlayRuntime.Phase.OFF) return
        OverlayRuntime.publish(OverlayRuntime.Phase.STARTING)
        try {
            startForegroundService(Intent(this, OverlayService::class.java))
        } catch (_: SecurityException) {
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF, getString(R.string.start_failed))
        } catch (_: IllegalStateException) {
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF, getString(R.string.start_failed))
        }
    }

    private fun openPermissionSettings(intent: Intent) {
        try { startActivity(intent)
        } catch (_: ActivityNotFoundException) { openAppDetails()
        } catch (_: SecurityException) { openAppDetails() }
    }
    private fun openAppDetails() {
        try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } catch (_: RuntimeException) { screen.message("System settings unavailable. Open Android Settings → Apps → Inner Orbit.") }
    }

    private fun refreshStatus() {
        val overlayAllowed = Settings.canDrawOverlays(this)
        val notificationsVisible = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        screen.permissions(overlayAllowed, notificationsVisible)
        val summary = getString(
            R.string.permission_status,
            getString(when (OverlayRuntime.phase) {
                OverlayRuntime.Phase.OFF -> R.string.island_off
                OverlayRuntime.Phase.STARTING -> R.string.island_starting
                OverlayRuntime.Phase.ON -> R.string.island_on
            }),
            getString(if (overlayAllowed) R.string.allowed else R.string.not_allowed),
            getString(if (notificationsVisible) R.string.allowed else R.string.not_allowed),
        )
        OverlayRuntime.error?.let { screen.message(it) }
        screen.runtimeStatus(summary, OverlayRuntime.phase == OverlayRuntime.Phase.ON,
            OverlayRuntime.phase == OverlayRuntime.Phase.STARTING)
    }
}
