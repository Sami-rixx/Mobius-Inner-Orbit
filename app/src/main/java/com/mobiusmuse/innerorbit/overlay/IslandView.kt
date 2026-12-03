package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.mobiusmuse.innerorbit.R
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Static rendering with M2 drag input; taps/long presses intentionally have no product action. */
internal class IslandView(context: Context) : View(context) {
    interface DragListener {
        fun onPress()
        fun onDrag(delta: IslandGesture.Delta)
        fun onRelease()
        fun onCancel()
    }

    var dragListener: DragListener? = null
    private val gesture = IslandGesture(
        ViewConfiguration.get(context).scaledTouchSlop.toFloat(),
        ViewConfiguration.getLongPressTimeout().toLong(),
    )
    private val armLongPress = Runnable { gesture.awaitLongPress() }

    override fun onTouchEvent(event: MotionEvent): Boolean {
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
        val naturalWidth = ceil(textPaint.measureText(thought) + 24 * density).toInt()
        val desiredWidth = max((88 * density).toInt(), min((240 * density).toInt(), naturalWidth))
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize((36 * density).toInt(), heightMeasureSpec),
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = height / 2f
        canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, backgroundPaint)
        val metrics = textPaint.fontMetrics
        canvas.drawText(thought, width / 2f, height / 2f - (metrics.ascent + metrics.descent) / 2, textPaint)
    }
}
