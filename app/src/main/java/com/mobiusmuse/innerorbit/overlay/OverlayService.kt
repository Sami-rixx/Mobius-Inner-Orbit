package com.mobiusmuse.innerorbit.overlay

import android.app.AppOpsManager
import android.app.Service
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import android.os.SystemClock
import android.os.PowerManager
import com.mobiusmuse.innerorbit.rotation.RotationEnvironment
import com.mobiusmuse.innerorbit.lifecycle.RecoveryReason
import com.mobiusmuse.innerorbit.lifecycle.RecoveryPolicy
import com.mobiusmuse.innerorbit.rotation.RotationTimer
import com.mobiusmuse.innerorbit.rotation.RotationSelector
import android.content.res.Configuration
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.MainActivity
import com.mobiusmuse.innerorbit.OrbitApplication
import com.mobiusmuse.innerorbit.content.observeContent
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import com.mobiusmuse.innerorbit.notification.OrbitNotification
import com.mobiusmuse.innerorbit.position.PositionPersistence
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private var environment = RotationEnvironment()
    private var rotationPlan: RotationTimer.Plan? = null
    private fun refreshRotation() {
        rotationPlan?.let { rotation?.update(it, environment.allows(latestSettings.behaviour.batteryConsciousMode)) }
    }
    private var latestSettings = com.mobiusmuse.innerorbit.settings.ContentSettings()
    private var rotation: RotationTimer? = null
    private var manualNavigation: Job? = null
    private var positionRevision = 0L
    private var controller: IslandWindowController? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var attachment: Job? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var watchingPermission = false
    private var navigationReceiverRegistered = false
    private val navigationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    environment = environment.copy(screenOn = false); refreshRotation()
                    controller?.collapseImmediately()
                }
                Intent.ACTION_SCREEN_ON -> { environment = environment.copy(screenOn = true); refreshRotation() }
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    environment = environment.copy(powerSave = getSystemService(PowerManager::class.java).isPowerSaveMode)
                    refreshRotation()
                }
                Intent.ACTION_CLOSE_SYSTEM_DIALOGS -> controller?.collapseImmediately()
            }
        }
    }
    private val permissionWatcher = AppOpsManager.OnOpChangedListener { operation, changedPackage ->
        if (operation == AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW && changedPackage == packageName) {
            mainHandler.post {
                if (controller != null && !Settings.canDrawOverlays(this)) {
                    fail(getString(R.string.overlay_permission_missing))
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        OverlayRuntime.collapseForNavigation = { controller?.collapseImmediately() }
        val power = getSystemService(PowerManager::class.java)
        environment = environment.copy(screenOn = power.isInteractive, powerSave = power.isPowerSaveMode)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(navigationReceiver, filter, RECEIVER_NOT_EXPORTED)
        else registerReceiver(navigationReceiver, filter)
        navigationReceiverRegistered = true
        try {
            getSystemService(AppOpsManager::class.java).startWatchingMode(
                AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, packageName, permissionWatcher,
            )
            watchingPermission = true
        } catch (error: SecurityException) {
            // Firmware may restrict observation. Start/resume/configuration still recheck.
            Log.w(TAG, "Overlay permission observation unavailable", error)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISABLE) {
            // Persist Disable before teardown so sticky/boot cannot intentionally resurrect it.
            environment = environment.copy(serviceReady = false); refreshRotation()
            (application as OrbitApplication).overlays.disable()
            return START_NOT_STICKY
        }
        try {
            // Notification denial on Android 13 does NOT prevent this foreground service.
            startForeground(OrbitNotification.ID, OrbitNotification.create(this))
            if (!Settings.canDrawOverlays(this)) {
                fail(getString(R.string.overlay_permission_missing))
                return START_NOT_STICKY
            }
            if (controller == null && attachment?.isActive != true) {
                attachment = serviceScope.launch { attachIsland() }
            }
        } catch (error: SecurityException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: WindowManager.BadTokenException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: WindowManager.InvalidDisplayException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: IllegalStateException) {
            fail(getString(R.string.overlay_failed), error)
        }
        return START_STICKY // A null restart intent is gated by durable intent inside attachIsland.
    }

    private suspend fun attachIsland() {
        try {
            val graph = (application as OrbitApplication).content
            graph.settings.initialize()
            val settings = graph.settings.settings.first()
            if (!RecoveryPolicy.shouldRestore(settings.islandEnabled, Settings.canDrawOverlays(this))) {
                if (settings.islandEnabled) (application as OrbitApplication).overlays.reportFailure(RecoveryReason.PERMISSION_REQUIRED)
                disable(if (settings.islandEnabled) getString(R.string.overlay_permission_missing) else null)
                return
            }
            graph.affirmations.initialize()
            latestSettings = settings
            rotation = RotationTimer(serviceScope, SystemClock::elapsedRealtime, rotate = {
                val power = getSystemService(PowerManager::class.java)
                if (environment.allows(latestSettings.behaviour.batteryConsciousMode) && power.isInteractive &&
                    !(latestSettings.behaviour.batteryConsciousMode && power.isPowerSaveMode) && Settings.canDrawOverlays(this)) {
                    graph.affirmations.rotate(latestSettings, latestSettings.rotation.mode)
                }
            }, onError = { Log.w(TAG, "Automatic rotation could not be saved; retrying at next interval", it) })
            val selected = graph.affirmations.current(settings)
            positionRevision = settings.positionResetRevision
            val saved = PositionPersistence.load(applicationContext, positionRevision)
            currentCoroutineContext().ensureActive()
            if (!Settings.canDrawOverlays(this)) {
                fail(getString(R.string.overlay_permission_missing))
                return
            }
            // Re-read after suspending disk/position work: Disable may have committed meanwhile.
            if (!graph.settings.settings.first().islandEnabled) { disable(); return }
            currentCoroutineContext().ensureActive()
            controller = IslandWindowController(this, saved, IslandContent.from(this, selected),
                initialAppearance = settings.appearance,
                onSettled = { PositionPersistence.save(applicationContext, it, positionRevision) },
                onFailure = { fail(getString(R.string.overlay_failed), it) },
                onNavigate = { direction ->
                    rotation?.reset()
                    if (manualNavigation?.isActive != true) manualNavigation = serviceScope.launch {
                        try {
                            if (direction < 0) graph.affirmations.previous(latestSettings) else graph.affirmations.next(latestSettings)
                        } catch (cancelled: CancellationException) { throw cancelled
                        } catch (error: Exception) { Log.w(TAG, "Manual navigation save failed", error) }
                    }
                },
                onInteractionChanged = { environment = environment.copy(interacting = it); refreshRotation() },
                onHiddenChanged = { environment = environment.copy(hidden = it); refreshRotation() },
                onPresentation = {
                    OverlayRuntime.publishPresentation(it)
                    environment = environment.copy(presentationBlocked = it != IslandPresentation.State.COLLAPSED)
                    refreshRotation()
                },
                onOpenWorkshop = {
                    try {
                        startActivity(Intent(this, MainActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    } catch (error: RuntimeException) {
                        // Launch restrictions must not tear down a working island or lose content.
                        Log.w(TAG, "Workshop launch unavailable; use the app launcher", error)
                    }
                },
            )
            controller?.show()
            controller?.updateBehaviour(settings.behaviour)
            currentCoroutineContext().ensureActive()
            if (controller == null) return
            graph.settings.setRecoveryReason(null)
            environment = environment.copy(serviceReady = true)
            OverlayRuntime.publish(OverlayRuntime.Phase.ON)
            Log.i(TAG, "Repository content attached; foreground service active")
            combine(observeContent(graph.affirmations, graph.settings), graph.settings.settings) { selectedContent, preferences ->
                IslandContent.from(this, selectedContent) to preferences
            }.collect { (content, preferences) ->
                if (!preferences.islandEnabled) { disable(); return@collect }
                latestSettings = preferences
                val document = graph.affirmations.snapshot.value
                rotationPlan = RotationTimer.Plan(preferences.rotation,
                    RotationSelector.candidates(document, preferences).map { it.id },
                    com.mobiusmuse.innerorbit.content.ContentNavigation.select(document, preferences).collection?.id, preferences.favouritesOnly)
                refreshRotation()
                controller?.updateAppearance(preferences.appearance)
                controller?.updateBehaviour(preferences.behaviour)
                controller?.updateContent(content)
                if (preferences.positionResetRevision != positionRevision) {
                    positionRevision = preferences.positionResetRevision
                    controller?.resetPosition()
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            fail(getString(R.string.content_failed), error)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!Settings.canDrawOverlays(this)) {
            fail(getString(R.string.overlay_permission_missing))
            return
        }
        try {
            controller?.updateConfiguration()
        } catch (error: RuntimeException) {
            fail(getString(R.string.overlay_failed), error)
        }
    }

    private fun fail(message: String, error: Exception? = null) {
        Log.w(TAG, message, error)
        (application as OrbitApplication).overlays.reportFailure(
            if (!Settings.canDrawOverlays(this)) RecoveryReason.PERMISSION_REQUIRED else RecoveryReason.SERVICE_ERROR)
        disable(message)
    }

    private fun disable(error: String? = null) {
        OverlayRuntime.collapseForNavigation = null
        environment = environment.copy(serviceReady = false)
        rotationPlan = null
        rotation?.close(); rotation = null
        manualNavigation?.cancel(); manualNavigation = null
        attachment?.cancel()
        attachment = null
        controller?.remove()
        controller = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF, error)
        stopSelf()
    }

    override fun onDestroy() {
        OverlayRuntime.collapseForNavigation = null
        if (navigationReceiverRegistered) {
            unregisterReceiver(navigationReceiver)
            navigationReceiverRegistered = false
        }
        environment = environment.copy(serviceReady = false)
        rotationPlan = null
        rotation?.close(); rotation = null
        serviceScope.cancel() // Does not cancel application-scoped position writes.
        attachment = null
        if (watchingPermission) {
            try {
                getSystemService(AppOpsManager::class.java).stopWatchingMode(permissionWatcher)
            } catch (error: SecurityException) {
                Log.w(TAG, "Overlay permission observation cleanup restricted", error)
            }
            watchingPermission = false
        }
        mainHandler.removeCallbacksAndMessages(null)
        controller?.remove()
        controller = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF, OverlayRuntime.error)
        Log.i(TAG, "Service destroyed; island removed")
        super.onDestroy()
    }

    companion object {
        const val ACTION_ENABLE = "com.mobiusmuse.innerorbit.ENABLE"
        const val ACTION_DISABLE = "com.mobiusmuse.innerorbit.DISABLE"
        const val TAG = "InnerOrbit"
    }
}
