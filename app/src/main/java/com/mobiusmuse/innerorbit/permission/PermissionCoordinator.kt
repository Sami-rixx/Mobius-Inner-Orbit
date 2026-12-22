package com.mobiusmuse.innerorbit.permission

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import com.mobiusmuse.innerorbit.R

/** User-driven special-access and runtime permission flow; never starts from the background. */
class PermissionCoordinator(
    private val activity: Activity,
    private val enable: () -> Unit,
    private val report: (String) -> Unit,
) {
    private var awaitingOverlay = false

    fun restore(state: Bundle?) {
        awaitingOverlay = state?.getBoolean(KEY_OVERLAY_PENDING) ?: false
    }

    fun save(state: Bundle) { state.putBoolean(KEY_OVERLAY_PENDING, awaitingOverlay) }

    fun requestEnable() {
        if (Settings.canDrawOverlays(activity)) {
            requestNotification()
        } else {
            AlertDialog.Builder(activity)
                .setTitle(R.string.overlay_permission_title)
                .setMessage(R.string.overlay_permission_explanation)
                .setPositiveButton(R.string.open_settings) { _, _ -> openOverlaySettings() }
                .setNegativeButton(android.R.string.cancel, null)
                .show().also(com.mobiusmuse.innerorbit.workshop.WorkshopBrand::dialog)
        }
    }

    private fun openOverlaySettings() {
        awaitingOverlay = true
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${activity.packageName}"))
        if (!launchSettings(intent) && !launchSettings(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))) {
            awaitingOverlay = false
            report(activity.getString(R.string.overlay_settings_unavailable))
        }
    }

    private fun launchSettings(intent: Intent): Boolean = try {
        @Suppress("DEPRECATION")
        activity.startActivityForResult(intent, OVERLAY_REQUEST)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    fun onActivityResult(requestCode: Int): Boolean {
        if (requestCode != OVERLAY_REQUEST) return false
        if (awaitingOverlay) {
            awaitingOverlay = false
            if (Settings.canDrawOverlays(activity)) requestNotification()
            else report(activity.getString(R.string.overlay_permission_missing))
        }
        return true
    }

    private fun requestNotification() {
        if (Build.VERSION.SDK_INT < 33 || activity.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            enable()
            return
        }
        AlertDialog.Builder(activity)
            .setTitle(R.string.notification_permission_title)
            .setMessage(R.string.notification_permission_explanation)
            .setPositiveButton(R.string.request_notification_permission) { _, _ ->
                activity.requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_REQUEST,
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show().also(com.mobiusmuse.innerorbit.workshop.WorkshopBrand::dialog)
    }

    fun onRequestPermissionsResult(requestCode: Int, results: IntArray): Boolean {
        if (requestCode != NOTIFICATION_REQUEST) return false
        if (results.firstOrNull() == PackageManager.PERMISSION_GRANTED) enable()
        else {
            AlertDialog.Builder(activity)
                .setTitle(R.string.notifications_not_allowed)
                .setMessage(R.string.notification_denied_explanation)
                .setPositiveButton(R.string.continue_without_notifications) { _, _ -> enable() }
                .setNegativeButton(android.R.string.cancel, null)
                .show().also(com.mobiusmuse.innerorbit.workshop.WorkshopBrand::dialog)
        }
        return true
    }

    companion object {
        private const val OVERLAY_REQUEST = 100
        private const val NOTIFICATION_REQUEST = 101
        private const val KEY_OVERLAY_PENDING = "overlay_enable_pending"
    }
}
