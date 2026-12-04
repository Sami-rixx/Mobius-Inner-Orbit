package com.mobiusmuse.innerorbit.lifecycle

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.mobiusmuse.innerorbit.overlay.OverlayRuntime
import com.mobiusmuse.innerorbit.overlay.OverlayService
import com.mobiusmuse.innerorbit.settings.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Application-owned serialized explicit commands outlive Activity/Service teardown. No restart loop. */
internal class OverlayCommands(private val context: Context, private val settings: SettingsRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)) {
    private val commands = Mutex()
    fun enable() { scope.launch { commands.withLock {
        try {
            settings.setIslandEnabled(true) // Durable user intent precedes start.
            if (!Settings.canDrawOverlays(context)) {
                notice(RecoveryReason.PERMISSION_REQUIRED)
                OverlayRuntime.publish(OverlayRuntime.Phase.OFF, RecoveryReason.PERMISSION_REQUIRED.guidance)
            } else start()
        } catch (cancelled: CancellationException) { throw cancelled
        } catch (error: Exception) {
            Log.w(OverlayService.TAG, "Enable intent could not be saved", error)
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF, "Enable preference could not be saved. Check storage and retry.")
        }
    } } }
    fun disable() { scope.launch { commands.withLock {
        var failure: String? = null
        try { settings.setIslandEnabled(false); settings.setRecoveryReason(null)
        } catch (cancelled: CancellationException) { throw cancelled
        } catch (error: Exception) {
            failure = "Disable preference could not be saved. Island stopped; retry Disable before reboot."
            Log.w(OverlayService.TAG, failure, error)
        } finally {
            try { context.stopService(Intent(context, OverlayService::class.java))
            } catch (error: RuntimeException) { Log.w(OverlayService.TAG, "Service stop request failed", error); failure = "Stop request failed. Retry Disable in Workshop." }
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF, failure)
        }
    } } }
    fun reportFailure(reason: RecoveryReason) { scope.launch { commands.withLock { notice(reason) } } }
    fun boot(finished: () -> Unit) { scope.launch {
        try {
            withTimeout(8_000) { commands.withLock {
                val saved = settings.settings.first()
                val restricted = Build.VERSION.SDK_INT >= 28 && context.getSystemService(ActivityManager::class.java).isBackgroundRestricted
                when (RecoveryPolicy.boot(saved.islandEnabled, Settings.canDrawOverlays(context), Build.VERSION.SDK_INT, restricted)) {
                    RecoveryPolicy.BootAction.SKIP_DISABLED -> Unit
                    RecoveryPolicy.BootAction.PERMISSION_REQUIRED -> notice(RecoveryReason.PERMISSION_REQUIRED)
                    RecoveryPolicy.BootAction.DEFER_RESTRICTED -> notice(RecoveryReason.BACKGROUND_START_BLOCKED)
                    RecoveryPolicy.BootAction.DEFER_PLATFORM -> notice(RecoveryReason.MANUAL_ENABLE_REQUIRED)
                    RecoveryPolicy.BootAction.START -> start()
                }
            } }
        } catch (cancelled: CancellationException) {
            Log.w(OverlayService.TAG, "Boot recovery timed out/cancelled; enable manually")
            // Do not extend goAsync with retries or background work after its deadline.
        } catch (error: Exception) { Log.w(OverlayService.TAG, "Boot recovery unavailable; open Workshop and Enable", error)
        } finally { finished() }
    } }
    private suspend fun start() {
        try {
            context.startForegroundService(Intent(context, OverlayService::class.java).setAction(OverlayService.ACTION_ENABLE))
            OverlayRuntime.publish(OverlayRuntime.Phase.STARTING)
        } catch (error: RuntimeException) {
            Log.w(OverlayService.TAG, "Foreground start blocked; no automatic retry", error)
            notice(RecoveryReason.BACKGROUND_START_BLOCKED)
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF, RecoveryReason.BACKGROUND_START_BLOCKED.guidance)
        }
    }
    private suspend fun notice(reason: RecoveryReason) {
        try { settings.setRecoveryReason(reason)
        } catch (cancelled: CancellationException) { throw cancelled
        } catch (error: Exception) { Log.w(OverlayService.TAG, "Recovery guidance could not be persisted", error) }
    }
}
