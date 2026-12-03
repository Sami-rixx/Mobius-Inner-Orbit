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
internal class IslandView(context: Context) : FrameLayout(context) {
    interface DragListener {
        fun onPress()
        fun onDrag(delta: IslandGesture.Delta)
        fun onRelease()
        fun onCancel()
    }

    var dragListener: DragListener? = null
    var onCollapse: (() -> Unit)? = null
    var inputBlocked = false
    private var reveal = 0f
    private var targetCardWidth = 0
    private var targetCardHeight = 0
    private val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(10), dp(14), dp(8))
        visibility = GONE
        addView(TextView(context).apply {
            setText(R.string.island_collection)
            setTextColor(Color.WHITE)
            textSize = 12f
        }, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(TextView(context).apply {
            setText(R.string.island_thought)
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(typeface, Typeface.NORMAL)
            setPadding(0, dp(6), 0, dp(6))
        }, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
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
        targetCardWidth = min(dp(280), maxWidth).coerceAtLeast(1)
        targetCardHeight = min(dp(156), min(dp(180), maxHeight)).coerceAtLeast(1)
        return targetCardWidth to targetCardHeight
    }

    fun renderReveal(fraction: Float, stableExpanded: Boolean) {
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
    )
    private val armLongPress = Runnable { gesture.awaitLongPress() }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (inputBlocked || reveal > 0f) return true // Expanded gestures are connected in commit (b).
        if (event.pointerCount > 1 || !event.rawX.isFinite() || !event.rawY.isFinite()) {
            cancelGesture()
            return true
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                cancelGesture()
                gesture.down(event.rawX, event.rawY, event.eventTime)
                dragListener?.onPress()
                postDelayed(armLongPress, ViewConfiguration.getTapTimeout().toLong())
            }
            MotionEvent.ACTION_MOVE -> {
                gesture.move(event.rawX, event.rawY)?.let {
                    removeCallbacks(armLongPress)
                    dragListener?.onDrag(it)
                }
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(armLongPress)
                gesture.move(event.rawX, event.rawY)?.let { dragListener?.onDrag(it) }
                when (gesture.up(event.rawX, event.rawY, event.eventTime)) {
                    IslandGesture.Release.DRAG -> dragListener?.onRelease()
                    IslandGesture.Release.TAP -> {
                        dragListener?.onCancel() // Release press bookkeeping without moving/saving.
                        performClick()
                    }
                    IslandGesture.Release.LONG_PRESS -> dragListener?.onCancel()
                    else -> Unit
                }
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> cancelGesture()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick() // Standard accessibility event, no expansion or click action.
        return true
    }

    fun cancelGesture() {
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
    private val thought = context.getString(R.string.island_thought)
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
