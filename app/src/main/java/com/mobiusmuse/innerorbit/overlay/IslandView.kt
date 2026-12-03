package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.mobiusmuse.innerorbit.R
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Static M1 rendering only: no gestures, effects, bitmap assets, or redraw loop. */
class IslandView(context: Context) : View(context) {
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
        // Consume only inside our tiny rectangular window; no action or focus.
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
