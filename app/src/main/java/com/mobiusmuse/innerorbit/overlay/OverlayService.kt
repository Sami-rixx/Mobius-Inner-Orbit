package com.mobiusmuse.innerorbit.overlay

import android.app.Service
import android.content.Intent
import android.content.res.Configuration
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.notification.OrbitNotification

class OverlayService : Service() {
    private var controller: IslandWindowController? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISABLE) {
            disable()
            return START_NOT_STICKY
        }
        try {
            // Notification denial on Android 13 does NOT prevent this foreground service.
            startForeground(OrbitNotification.ID, OrbitNotification.create(this))
            if (!Settings.canDrawOverlays(this)) {
                fail(getString(R.string.overlay_permission_missing))
                return START_NOT_STICKY
            }
            if (controller == null) controller = IslandWindowController(this)
            controller?.show()
            OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        } catch (error: SecurityException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: WindowManager.BadTokenException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: WindowManager.InvalidDisplayException) {
            fail(getString(R.string.overlay_failed), error)
        } catch (error: IllegalStateException) {
            fail(getString(R.string.overlay_failed), error)
        }
        return START_NOT_STICKY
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
        disable(message)
    }

    private fun disable(error: String? = null) {
        controller?.remove()
        controller = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF, error)
        stopSelf()
    }

    override fun onDestroy() {
        controller?.remove()
        controller = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF, OverlayRuntime.error)
        Log.i(TAG, "Service destroyed; island removed")
        super.onDestroy()
    }

    companion object {
        const val ACTION_DISABLE = "com.mobiusmuse.innerorbit.DISABLE"
        const val TAG = "InnerOrbit"
    }
}
