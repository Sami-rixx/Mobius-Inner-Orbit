package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager

/** Owns exactly one pill-sized window, never a screen-sized touch interceptor. */
class IslandWindowController(serviceContext: Context) {
    private val context = if (Build.VERSION.SDK_INT >= 30) {
        val display = serviceContext.getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY)
        serviceContext.createDisplayContext(display)
            .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    } else serviceContext
    private val manager = context.getSystemService(WindowManager::class.java)
    private var view: IslandView? = null
    private var params: WindowManager.LayoutParams? = null

    fun show() {
        if (view != null) return
        val island = IslandView(context)
        val layout = createLayout(island)
        manager.addView(island, layout)
        view = island
        params = layout
    }

    fun updateConfiguration() {
        val island = view ?: return
        island.refreshTypography()
        val layout = createLayout(island)
        val previous = params
        if (previous == null || layout.width != previous.width || layout.height != previous.height ||
            layout.x != previous.x || layout.y != previous.y
        ) {
            manager.updateViewLayout(island, layout)
            params = layout
        }
    }

    private fun createLayout(island: IslandView): WindowManager.LayoutParams {
        val safe = safeBounds()
        val margin = (8 * context.resources.displayMetrics.density).toInt()
        island.measure(
            View.MeasureSpec.makeMeasureSpec((safe.width() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec((safe.height() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
        )
        val placement = IslandGeometry.topRight(
            IslandGeometry.SafeArea(safe.left, safe.top, safe.right, safe.bottom),
            island.measuredWidth, island.measuredHeight, margin,
        )
        return WindowManager.LayoutParams(
            placement.width, placement.height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = placement.x
            y = placement.y
            // Coordinates use full display bounds; we apply safe insets ourselves.
            if (Build.VERSION.SDK_INT >= 30) setFitInsetsTypes(0)
            if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            setTitle("Inner Orbit island")
        }
    }

    private fun safeBounds(): Rect {
        if (Build.VERSION.SDK_INT >= 30) {
            val metrics = manager.currentWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            return Rect(insets.left, insets.top,
                metrics.bounds.width() - insets.right, metrics.bounds.height() - insets.bottom)
        }
        @Suppress("DEPRECATION")
        val metrics = android.util.DisplayMetrics().also { manager.defaultDisplay.getRealMetrics(it) }
        fun systemDimension(name: String): Int {
            val id = context.resources.getIdentifier(name, "dimen", "android")
            return if (id != 0) context.resources.getDimensionPixelSize(id) else 0
        }
        // Conservative API 26–29 fallback, not a claim of testing those devices.
        val status = systemDimension("status_bar_height")
        val navigation = systemDimension("navigation_bar_height")
        val side = if (metrics.widthPixels > metrics.heightPixels) systemDimension("navigation_bar_width") else 0
        return Rect(side, status, metrics.widthPixels - side, metrics.heightPixels - navigation)
    }

    fun remove() {
        val island = view ?: return
        view = null
        params = null
        try {
            manager.removeViewImmediate(island)
        } catch (_: IllegalArgumentException) {
            // The system may already have detached the window after permission revocation.
        }
    }
}
