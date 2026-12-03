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
import kotlin.math.roundToInt

/** Owns exactly one pill-sized window, never a screen-sized touch interceptor. */
internal class IslandWindowController(
    serviceContext: Context,
    private val onFailure: (RuntimeException) -> Unit,
) : IslandView.DragListener {
    private val context = if (Build.VERSION.SDK_INT >= 30) {
        val display = serviceContext.getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY)
        serviceContext.createDisplayContext(display)
            .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    } else serviceContext
    private val manager = context.getSystemService(WindowManager::class.java)
    private var view: IslandView? = null
    private var params: WindowManager.LayoutParams? = null
    private var safe = IslandGeometry.SafeArea(0, 0, 1, 1)
    private val margin get() = (8 * context.resources.displayMetrics.density).toInt()
    private var dragOrigin: IslandGeometry.Placement? = null
    private var pendingDrag: IslandGeometry.Placement? = null
    private var frameScheduled = false
    private var preferredEdge = IslandGeometry.Edge.RIGHT
    private val dragFrame = Runnable {
        frameScheduled = false
        val pending = pendingDrag
        pendingDrag = null
        if (pending != null) applyPosition(pending)
    }

    fun show() {
        if (view != null) return
        val island = IslandView(context).apply { dragListener = this@IslandWindowController }
        val layout = createLayout(island, null)
        manager.addView(island, layout)
        view = island
        params = layout
    }

    fun updateConfiguration() {
        val island = view ?: return
        island.cancelGesture() // Cancel in the old coordinate frame before remeasuring.
        cancelFrame()
        val old = currentPosition()
        island.refreshTypography()
        val layout = createLayout(island, old)
        manager.updateViewLayout(island, layout)
        params = layout
    }

    override fun onPress() { dragOrigin = currentPosition() }

    override fun onDrag(delta: IslandGesture.Delta) {
        val origin = dragOrigin ?: return
        val island = view ?: return
        pendingDrag = IslandGeometry.clamp(safe, origin.copy(
            x = (origin.x.toDouble() + delta.x).coerceIn(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble()).roundToInt(),
            y = (origin.y.toDouble() + delta.y).coerceIn(Int.MIN_VALUE.toDouble(), Int.MAX_VALUE.toDouble()).roundToInt(),
        ), margin)
        if (!frameScheduled) {
            frameScheduled = true
            island.postOnAnimation(dragFrame) // One window update per frame, only while input changes.
        }
    }

    override fun onRelease() {
        val latest = pendingDrag ?: currentPosition() ?: return
        cancelFrame()
        preferredEdge = IslandGeometry.nearestEdge(safe, latest)
        applyPosition(IslandGeometry.snap(safe, latest, preferredEdge, margin))
        dragOrigin = null
    }

    override fun onCancel() {
        cancelFrame()
        val origin = dragOrigin
        dragOrigin = null
        if (origin != null) applyPosition(IslandGeometry.clamp(safe, origin, margin))
    }

    private fun currentPosition(): IslandGeometry.Placement? = params?.let {
        IslandGeometry.Placement(it.x, it.y, it.width, it.height)
    }

    private fun cancelFrame() {
        view?.removeCallbacks(dragFrame)
        frameScheduled = false
        pendingDrag = null
    }

    private fun applyPosition(position: IslandGeometry.Placement) {
        val island = view ?: return
        val layout = params ?: return
        if (layout.x == position.x && layout.y == position.y) return
        layout.x = position.x
        layout.y = position.y
        try {
            manager.updateViewLayout(island, layout)
        } catch (error: RuntimeException) {
            // Frame callbacks execute outside onStartCommand: route failures back to safe service stop.
            onFailure(error)
        }
    }

    private fun createLayout(island: IslandView, previous: IslandGeometry.Placement?): WindowManager.LayoutParams {
        val bounds = safeBounds()
        safe = IslandGeometry.SafeArea(bounds.left, bounds.top, bounds.right, bounds.bottom)
        island.measure(
            View.MeasureSpec.makeMeasureSpec((bounds.width() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec((bounds.height() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
        )
        val placement = if (previous == null) {
            IslandGeometry.topRight(safe, island.measuredWidth, island.measuredHeight, margin)
        } else {
            IslandGeometry.snap(safe,
                previous.copy(width = island.measuredWidth, height = island.measuredHeight), preferredEdge, margin)
        }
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
        val status = systemDimension("status_bar_height")
        val navigation = systemDimension("navigation_bar_height")
        val side = if (metrics.widthPixels > metrics.heightPixels) systemDimension("navigation_bar_width") else 0
        return Rect(side, status, metrics.widthPixels - side, metrics.heightPixels - navigation)
    }

    fun remove() {
        val island = view ?: return
        cancelFrame()
        view = null
        params = null
        dragOrigin = null
        island.dragListener = null
        island.cancelGesture()
        try {
            manager.removeViewImmediate(island)
        } catch (_: IllegalArgumentException) {
            // The system may already have detached the window after permission revocation.
        }
    }
}
