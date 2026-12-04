package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Outline
import android.graphics.Typeface
import android.view.ViewOutlineProvider
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.mobiusmuse.innerorbit.R
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** One custom-drawn surface; native expanded text/button children stay inside its actual window. */
internal class IslandView(context: Context, initialContent: IslandContent) : FrameLayout(context) {
    private var thought = initialContent.shortText
    private val collectionText = TextView(context).apply {
        text = initialContent.collectionName
        setTextColor(Color.WHITE)
        textSize = 12f
    }
    private val affirmationText = TextView(context).apply {
        text = initialContent.text
        setTextColor(Color.WHITE)
        textSize = 16f
        setTypeface(typeface, Typeface.NORMAL)
        setPadding(0, dp(6), 0, dp(6))
    }

    val isGestureActive get() = gesture.state != IslandGesture.State.IDLE

    fun setContent(content: IslandContent) {
        thought = content.shortText
        collectionText.text = content.collectionName
        affirmationText.text = content.text
        contentDescription = if (stableExpanded) null else thought
        refreshTypography()
    }

    interface DragListener {
        fun onPress()
        fun onDrag(delta: IslandGesture.Delta)
        fun onRelease()
        fun onCancel()
    }

    var dragListener: DragListener? = null
    var onCollapse: (() -> Unit)? = null
    var onExpand: (() -> Unit)? = null
    private var stableExpanded = false
    var inputBlocked = false
    private var reveal = 0f
    private var targetCardWidth = 0
    private var targetCardHeight = 0
    private val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(10), dp(14), dp(8))
        visibility = GONE
        addView(collectionText, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(affirmationText, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
    }
    private val collapseButton = Button(context).apply {
        setText(R.string.collapse_island)
        setTextColor(Color.WHITE)
        textSize = 14f
        gravity = Gravity.CENTER
        minHeight = 0
        minimumHeight = 0
        setPadding(dp(8), 0, dp(8), 0)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(7, 26, 77))
        setOnClickListener { if (!inputBlocked) onCollapse?.invoke() }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    fun collapsedSize(): Pair<Int, Int> {
        val naturalWidth = ceil(textPaint.measureText(thought) + 24 * density).toInt()
        return max(dp(88), min(dp(240), naturalWidth)) to dp(36)
    }

    fun expandedSize(maxWidth: Int, maxHeight: Int): Pair<Int, Int> {
        val size = IslandSurfaceGeometry.expandedSize(density, maxWidth, maxHeight)
        targetCardWidth = size.width
        targetCardHeight = size.height
        return targetCardWidth to targetCardHeight
    }

    fun renderReveal(fraction: Float, stableExpanded: Boolean) {
        this.stableExpanded = stableExpanded
        reveal = fraction.coerceIn(0f, 1f)
        card.visibility = if (reveal > 0f) VISIBLE else GONE
        card.alpha = reveal
        card.importantForAccessibility = if (stableExpanded) IMPORTANT_FOR_ACCESSIBILITY_AUTO
            else IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        collapseButton.isEnabled = stableExpanded
        contentDescription = if (stableExpanded) null else thought
        importantForAccessibility = if (stableExpanded) IMPORTANT_FOR_ACCESSIBILITY_NO
            else IMPORTANT_FOR_ACCESSIBILITY_YES
        invalidateOutline()
        invalidate()
    }
    private val gesture = IslandGesture(
        ViewConfiguration.get(context).scaledTouchSlop.toFloat(),
        ViewConfiguration.getLongPressTimeout().toLong(),
        max(dp(32).toFloat(), ViewConfiguration.get(context).scaledTouchSlop * 3f),
    )
    private val armLongPress = Runnable { gesture.awaitLongPress() }

    // One classifier arbitrates the whole small surface, including the native button.
    // The button remains a native accessible click target; pointer taps call performClick.
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
            cancelGesture()
            if (reveal > 0f || inputBlocked) onCollapse?.invoke()
            return true // WATCH_OUTSIDE_TOUCH observes one DOWN, not the underlying gesture.
        }
        if (inputBlocked) return true
        if (event.pointerCount > 1 || !event.rawX.isFinite() || !event.rawY.isFinite()) {
            cancelGesture()
            return true
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelGesture()
                val onControl = hitsCollapse(event.rawX, event.rawY)
                gesture.down(event.rawX, event.rawY, event.eventTime, stableExpanded, onControl)
                collapseButton.isPressed = onControl
                dragListener?.onPress()
                postDelayed(armLongPress, ViewConfiguration.getTapTimeout().toLong())
            }
            MotionEvent.ACTION_MOVE -> {
                gesture.move(event.rawX, event.rawY)?.let {
                    removeCallbacks(armLongPress)
                    dragListener?.onDrag(it)
                }
                if (gesture.state == IslandGesture.State.DRAGGING || gesture.state == IslandGesture.State.SWIPING_DOWN) {
                    removeCallbacks(armLongPress)
                    collapseButton.isPressed = false
                }
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(armLongPress)
                gesture.move(event.rawX, event.rawY)?.let { dragListener?.onDrag(it) }
                collapseButton.isPressed = false
                when (gesture.up(event.rawX, event.rawY, event.eventTime, hitsCollapse(event.rawX, event.rawY))) {
                    IslandGesture.Release.DRAG -> dragListener?.onRelease()
                    IslandGesture.Release.TAP -> {
                        dragListener?.onCancel() // Release press bookkeeping without moving/saving.
                        if (!stableExpanded) performClick()
                    }
                    IslandGesture.Release.COLLAPSE_CONTROL -> {
                        dragListener?.onCancel()
                        collapseButton.performClick()
                    }
                    IslandGesture.Release.SWIPE_DOWN -> {
                        dragListener?.onCancel()
                        onCollapse?.invoke()
                    }
                    else -> dragListener?.onCancel()
                }
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> cancelGesture()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (!inputBlocked && !stableExpanded) onExpand?.invoke()
        return true
    }

    private val controlLocation = IntArray(2)

    private fun hitsCollapse(rawX: Float, rawY: Float): Boolean {
        if (!stableExpanded || !collapseButton.isEnabled) return false
        collapseButton.getLocationOnScreen(controlLocation)
        return rawX >= controlLocation[0] && rawX < controlLocation[0] + collapseButton.width &&
            rawY >= controlLocation[1] && rawY < controlLocation[1] + collapseButton.height
    }

    fun cancelGesture() {
        collapseButton.isPressed = false
        removeCallbacks(armLongPress)
        val active = gesture.state != IslandGesture.State.IDLE
        gesture.cancel()
        if (active) dragListener?.onCancel()
    }

    override fun onDetachedFromWindow() {
        cancelGesture()
        super.onDetachedFromWindow()
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.deep_muse_blue)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    private val density get() = resources.displayMetrics.density

    init {
        setWillNotDraw(false)
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, cornerRadius())
            }
        }
        card.addView(collapseButton, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(48)))
        addView(card)
        renderReveal(0f, false)
        contentDescription = thought
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        // Input is confined to our tiny rectangular window; no keyboard focus.
        isClickable = true
        isFocusable = false
        refreshTypography()
    }

    fun refreshTypography() {
        textPaint.textSize = 13 * resources.displayMetrics.scaledDensity
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val (desiredWidth, desiredHeight) = collapsedSize()
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec))
        card.measure(MeasureSpec.makeMeasureSpec(targetCardWidth.coerceAtLeast(1), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(targetCardHeight.coerceAtLeast(1), MeasureSpec.EXACTLY))
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        card.layout(0, 0, targetCardWidth, targetCardHeight)
        if (changed) invalidateOutline()
    }

    private fun cornerRadius() = height / 2f * (1 - reveal) + dp(16) * reveal

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = cornerRadius()
        canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, backgroundPaint)
        textPaint.alpha = ((1 - reveal) * 255).toInt()
        val metrics = textPaint.fontMetrics
        canvas.drawText(thought, width / 2f, height / 2f - (metrics.ascent + metrics.descent) / 2, textPaint)
    }
}
