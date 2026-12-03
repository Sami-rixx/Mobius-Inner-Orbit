package com.mobiusmuse.innerorbit

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.mobiusmuse.innerorbit.overlay.OverlayRuntime
import com.mobiusmuse.innerorbit.overlay.OverlayService
import com.mobiusmuse.innerorbit.permission.PermissionCoordinator

/** Minimal M1 control surface, deliberately not the future Workshop. */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var feedback: TextView
    private lateinit var enableButton: Button
    private lateinit var disableButton: Button
    private lateinit var permissions: PermissionCoordinator
    private val runtimeObserver: () -> Unit = { refreshStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissions = PermissionCoordinator(this, ::enableIsland) { feedback.text = it }
        permissions.restore(savedInstanceState)
        val density = resources.displayMetrics.density
        val padding = (20 * density).toInt()
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        fun label(value: Int, size: Float): TextView = TextView(this).apply {
            setText(value)
            textSize = size
            setPadding(0, 0, 0, (12 * density).toInt())
            column.addView(this)
        }
        label(R.string.app_heading, 24f)
        label(R.string.shell_explanation, 16f)
        status = label(R.string.island_off, 16f)
        feedback = label(R.string.empty, 14f)
        enableButton = Button(this).apply {
            setText(R.string.enable_island)
            setOnClickListener { feedback.text = ""; permissions.requestEnable() }
            column.addView(this)
        }
        disableButton = Button(this).apply {
            setText(R.string.disable_island)
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                feedback.setText(R.string.disabled_feedback)
                refreshStatus()
            }
            column.addView(this)
        }
        setContentView(ScrollView(this).apply { addView(column) })
    }

    override fun onStart() {
        super.onStart()
        OverlayRuntime.observe(runtimeObserver)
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
        OverlayRuntime.removeObserver(runtimeObserver)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        permissions.save(outState)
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
            feedback.setText(R.string.overlay_permission_missing)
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
        status.text = getString(
            R.string.permission_status,
            getString(when (OverlayRuntime.phase) {
                OverlayRuntime.Phase.OFF -> R.string.island_off
                OverlayRuntime.Phase.STARTING -> R.string.island_starting
                OverlayRuntime.Phase.ON -> R.string.island_on
            }),
            getString(if (overlayAllowed) R.string.allowed else R.string.not_allowed),
            getString(if (notificationsVisible) R.string.allowed else R.string.not_allowed),
        )
        OverlayRuntime.error?.let { feedback.text = it }
        enableButton.isEnabled = OverlayRuntime.phase == OverlayRuntime.Phase.OFF
        disableButton.isEnabled = OverlayRuntime.phase != OverlayRuntime.Phase.OFF
    }
}
