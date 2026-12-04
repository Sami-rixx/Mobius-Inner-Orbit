package com.mobiusmuse.innerorbit

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import com.mobiusmuse.innerorbit.workshop.WorkshopStore
import com.mobiusmuse.innerorbit.workshop.WorkshopScreen
import com.mobiusmuse.innerorbit.workshop.WorkshopPage
import com.mobiusmuse.innerorbit.workshop.WorkshopRouting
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
            initialRoute = WorkshopRouting.restore(savedInstanceState?.getString("workshop.page"), savedInstanceState?.getString("workshop.collection")))
        screen = WorkshopScreen(this, store, onEnable = { permissions.requestEnable() }, onDisable = {
            stopService(Intent(this, OverlayService::class.java))
            screen.message(getString(R.string.disabled_feedback))
            refreshStatus()
        })
        permissions = PermissionCoordinator(this, ::enableIsland) { screen.message(it) }
        permissions.restore(savedInstanceState)
    }

    @Deprecated("Framework Activity retention avoids an unnecessary UI framework dependency")
    override fun onRetainNonConfigurationInstance(): Any = store

    @Deprecated("Framework Activity back handling")
    override fun onBackPressed() {
        if (store.state.value.route.page != WorkshopPage.HOME) store.back() else super.onBackPressed()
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

    private fun refreshStatus() {
        val overlayAllowed = Settings.canDrawOverlays(this)
        val notificationsVisible = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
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
