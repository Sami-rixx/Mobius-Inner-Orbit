package com.mobiusmuse.innerorbit.overlay

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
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
import com.mobiusmuse.innerorbit.settings.IslandAppearance
import com.mobiusmuse.innerorbit.settings.IslandBehaviour
import android.content.res.Configuration
import com.mobiusmuse.innerorbit.position.DisplayConfiguration
import com.mobiusmuse.innerorbit.position.IslandPosition
import com.mobiusmuse.innerorbit.position.PositionRestoration
import kotlin.math.roundToInt

/** Owns exactly one pill-sized window, never a screen-sized touch interceptor. */
internal class IslandWindowController(
    serviceContext: Context,
    initialPosition: IslandPosition?,
    initialContent: IslandContent,
    private val onSettled: (IslandPosition) -> Unit,
    private val onFailure: (RuntimeException) -> Unit,
    private val onPresentation: (IslandPresentation.State) -> Unit = {},
    private val onInteractionChanged: (Boolean) -> Unit = {},
    private val onHiddenChanged: (Boolean) -> Unit = {},
    private val onNavigate: (Int) -> Unit = {},
    private val onOpenWorkshop: () -> Unit = {},
    initialAppearance: IslandAppearance = IslandAppearance(),
) : IslandView.DragListener {
    private val context = if (Build.VERSION.SDK_INT >= 30) {
        val display = serviceContext.getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY)
        serviceContext.createDisplayContext(display)
            .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    } else serviceContext
    private val manager = context.getSystemService(WindowManager::class.java)
    private var view: IslandView? = null
    private var behaviour = IslandBehaviour()
    private var hidden = false
    private var appearance = initialAppearance.safe()
    private var pendingAppearance: IslandAppearance? = null
    private var content = initialContent
    private var pendingContent: IslandContent? = null
    private val presentation = IslandPresentation()
    private var transition: ValueAnimator? = null
    private var reveal = 0f
    private var collapsedHome: IslandGeometry.Placement? = null
    private var params: WindowManager.LayoutParams? = null
    private var safe = IslandGeometry.SafeArea(0, 0, 1, 1)
    private val margin get() = (8 * context.resources.displayMetrics.density).toInt()
    private var dragOrigin: IslandGeometry.Placement? = null
    private var pendingDrag: IslandGeometry.Placement? = null
    private var frameScheduled = false
    private var preferredEdge = initialPosition?.preferredEdge ?: IslandGeometry.Edge.RIGHT
    private var anchor = initialPosition
    private lateinit var displayConfiguration: DisplayConfiguration
    private val dragFrame = Runnable {
        frameScheduled = false
        val pending = pendingDrag
        pendingDrag = null
        if (pending != null) applyPosition(pending)
    }

    fun show() {
        if (view != null) return
        val island = IslandView(context, content).apply {
            setAppearance(appearance)
            dragListener = this@IslandWindowController
            onCollapse = { setExpanded(false) }
            onExpand = { setExpanded(true) }
            onNavigate = this@IslandWindowController.onNavigate
            onWorkshop = { collapseImmediately(); onOpenWorkshop() }
        }
        val layout = createLayout(island)
        manager.addView(island, layout)
        view = island
        params = layout
        collapsedHome = currentPosition()
        currentPosition()?.let { preferredEdge = IslandGeometry.nearestEdge(safe, it) }
    }

    fun updateContent(next: IslandContent) {
        pendingContent = next
        applyPendingContent()
    }

    fun updateBehaviour(next: IslandBehaviour) {
        behaviour = next
        view?.setHaptics(next.hapticsEnabled)
        applyVisibility()
    }
    private fun applyVisibility() {
        val island = view ?: return
        val shouldHide = behaviour.hidden(context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
        if (hidden == shouldHide) return
        if (shouldHide) collapseImmediately()
        val layout = params ?: return
        hidden = shouldHide
        onHiddenChanged(hidden)
        island.visibility = if (hidden) View.INVISIBLE else View.VISIBLE
        layout.flags = if (hidden) layout.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            else layout.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        try { manager.updateViewLayout(island, layout) } catch (error: RuntimeException) { onFailure(error) }
    }
    fun resetPosition() {
        anchor = null
        preferredEdge = IslandGeometry.Edge.RIGHT
        updateConfiguration()
        val settled = collapsedHome ?: return
        anchor = IslandPosition(settled.x, settled.y, preferredEdge, displayConfiguration, settled.width, settled.height)
        onSettled(checkNotNull(anchor))
    }

    fun updateAppearance(next: IslandAppearance) {
        if (next.safe() == (pendingAppearance ?: appearance)) return
        pendingAppearance = next.safe()
        applyPendingContent()
    }
    private fun collapsedSize(island: IslandView) = island.collapsedSize(
        (safe.right - safe.left - 2 * margin).coerceAtLeast(1),
        (safe.bottom - safe.top - 2 * margin).coerceAtLeast(1))

    private fun applyPendingContent() {
        val island = view ?: return
        if (island.isGestureActive || presentation.isTransitioning) return
        val next = pendingContent
        val style = pendingAppearance
        if ((next == null || next == content) && style == null) { pendingContent = null; return }
        pendingContent = null; pendingAppearance = null
        if (next != null) { content = next; island.setContent(next) }
        if (style != null) { appearance = style; island.setAppearance(style) }
        val home = collapsedHome ?: currentPosition() ?: return
        val size = collapsedSize(island)
        collapsedHome = IslandGeometry.snap(safe, home.copy(width = size.first, height = size.second), preferredEdge, margin)
        if (!presentation.isExpanded) applyBounds(checkNotNull(collapsedHome))
        else if (style != null) {
            val expanded = island.expandedSize((safe.right - safe.left - 2 * margin).coerceAtLeast(1),
                (safe.bottom - safe.top - 2 * margin).coerceAtLeast(1))
            applyBounds(IslandGeometry.snap(safe, home.copy(width = expanded.first, height = expanded.second), preferredEdge, margin))
        }
        // Native expanded text relayouts in the existing bounded card; no automatic expansion/collapse.
    }

    /** Safe interruption also used by lifecycle events; only explicit gestures may expand. */
    fun collapseImmediately() {
        val island = view ?: return
        island.cancelGesture()
        cancelFrame()
        cancelTransition()
        presentation.reset()
        reveal = 0f
        collapsedHome?.let { applyBounds(IslandGeometry.clamp(safe, it, margin)) }
        if (view !== island) return
        dragOrigin = null
        island.inputBlocked = false
        island.renderReveal(0f, false)
        onPresentation(presentation.state)
        applyPendingContent()
    }

    fun setExpanded(expand: Boolean) {
        val island = view ?: return
        if (!presentation.begin(expand)) return
        island.cancelGesture()
        cancelFrame()
        cancelTransition()
        val from = currentPosition() ?: return
        if (expand && reveal == 0f) collapsedHome = from
        val home = collapsedHome ?: from
        val to = if (expand) {
            val size = island.expandedSize((safe.right - safe.left - 2 * margin).coerceAtLeast(1),
                (safe.bottom - safe.top - 2 * margin).coerceAtLeast(1))
            IslandGeometry.snap(safe, home.copy(width = size.first, height = size.second), preferredEdge, margin)
        } else IslandGeometry.clamp(safe, home, margin)
        val initialReveal = reveal
        val targetReveal = if (expand) 1f else 0f
        island.inputBlocked = true
        onPresentation(presentation.state)
        val animation = ValueAnimator.ofFloat(0f, 1f)
        transition = animation
        animation.duration = IslandTransitionGeometry.DURATION_MILLIS
        animation.interpolator = LinearInterpolator() // One tested monotonic curve governs bounds and material reveal.
        animation.addUpdateListener {
            if (transition !== animation || view !== island) return@addUpdateListener
            val progress = IslandMotion.ease(it.animatedValue as Float)
            reveal = initialReveal + (targetReveal - initialReveal) * progress
            applyBounds(IslandTransitionGeometry.frame(from, to, progress, safe, margin))
            if (view === island) island.renderReveal(reveal, false)
        }
        animation.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animationEnded: Animator) {
                if (transition !== animation || view !== island) return
                transition = null
                presentation.finish(expand)
                reveal = targetReveal
                applyBounds(to)
                if (view !== island) return
                island.inputBlocked = false
                island.renderReveal(reveal, expand)
                onPresentation(presentation.state)
                applyPendingContent()
            }
        })
        animation.start()
    }

    private fun cancelTransition() {
        val old = transition
        transition = null // Cancellation must never run a stale completion callback.
        old?.removeAllUpdateListeners()
        old?.removeAllListeners()
        old?.cancel()
    }

    fun updateConfiguration() {
        val island = view ?: return
        collapseImmediately() // Reset visual state in the old coordinate frame first.
        if (view !== island) return
        island.refreshTypography()
        val layout = createLayout(island)
        // Preserve hidden non-touchability when rebuilding layout for a new orientation.
        if (hidden) layout.flags = layout.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        manager.updateViewLayout(island, layout)
        params = layout
        collapsedHome = currentPosition()
        applyVisibility()
    }

    override fun onPress() { onInteractionChanged(true); dragOrigin = currentPosition() }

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
        onInteractionChanged(false)
        val latest = pendingDrag ?: currentPosition() ?: return
        cancelFrame()
        preferredEdge = IslandGeometry.nearestEdge(safe, latest)
        applyPosition(IslandGeometry.snap(safe, latest, preferredEdge, margin))
        dragOrigin = null
        val position = currentPosition() ?: return // Failure may have stopped/detached the window.
        // Persist only collapsed-size geometry, never an expanded-card size/temporary clamp.
        val home = collapsedHome ?: position
        collapsedHome = IslandSurfaceGeometry.collapsedAfterDrag(safe, position, home, preferredEdge, margin)
        val settled = checkNotNull(collapsedHome)
        anchor = IslandPosition(settled.x, settled.y, preferredEdge,
            displayConfiguration, settled.width, settled.height)
        onSettled(checkNotNull(anchor))
        applyPendingContent()
    }

    override fun onCancel() {
        onInteractionChanged(false)
        cancelFrame()
        val origin = dragOrigin
        dragOrigin = null
        if (origin != null) applyPosition(IslandGeometry.clamp(safe, origin, margin))
        applyPendingContent()
    }

    private fun currentPosition(): IslandGeometry.Placement? = params?.let {
        IslandGeometry.Placement(it.x, it.y, it.width, it.height)
    }

    private fun cancelFrame() {
        view?.removeCallbacks(dragFrame)
        frameScheduled = false
        pendingDrag = null
    }

    private fun applyPosition(position: IslandGeometry.Placement) = applyBounds(position)

    private fun applyBounds(position: IslandGeometry.Placement) {
        val island = view ?: return
        val layout = params ?: return
        if (layout.x == position.x && layout.y == position.y &&
            layout.width == position.width && layout.height == position.height) return
        layout.width = position.width
        layout.height = position.height
        layout.x = position.x
        layout.y = position.y
        try {
            manager.updateViewLayout(island, layout)
        } catch (error: RuntimeException) {
            // Frame callbacks execute outside onStartCommand: route failures back to safe service stop.
            onFailure(error)
        }
    }

    private fun createLayout(island: IslandView): WindowManager.LayoutParams {
        val bounds = safeBounds()
        safe = IslandGeometry.SafeArea(bounds.left, bounds.top, bounds.right, bounds.bottom)
        island.measure(
            View.MeasureSpec.makeMeasureSpec((bounds.width() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec((bounds.height() - 2 * margin).coerceAtLeast(1), View.MeasureSpec.AT_MOST),
        )
        displayConfiguration = currentDisplayConfiguration()
        val placement = PositionRestoration.restore(
            anchor, displayConfiguration, island.measuredWidth, island.measuredHeight, margin,
        )
        return WindowManager.LayoutParams(
            placement.width, placement.height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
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

    private fun currentDisplayConfiguration(): DisplayConfiguration {
        @Suppress("DEPRECATION")
        val rotation = manager.defaultDisplay.rotation
        if (Build.VERSION.SDK_INT >= 30) {
            val bounds = manager.currentWindowMetrics.bounds
            return DisplayConfiguration(bounds.width(), bounds.height(), rotation,
                context.resources.displayMetrics.densityDpi, safe)
        }
        @Suppress("DEPRECATION")
        val metrics = android.util.DisplayMetrics().also { manager.defaultDisplay.getRealMetrics(it) }
        return DisplayConfiguration(metrics.widthPixels, metrics.heightPixels, rotation, metrics.densityDpi, safe)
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
        cancelTransition()
        presentation.reset()
        onPresentation(presentation.state)
        view = null
        params = null
        dragOrigin = null
        collapsedHome = null
        pendingContent = null
        reveal = 0f
        island.onCollapse = null
        island.onExpand = null
        island.onWorkshop = null
        island.onNavigate = null
        island.dragListener = null
        island.cancelGesture()
        try {
            manager.removeViewImmediate(island)
        } catch (_: IllegalArgumentException) {
            // The system may already have detached the window after permission revocation.
        }
    }
}
