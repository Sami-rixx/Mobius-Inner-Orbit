package com.mobiusmuse.innerorbit.overlay

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Log
import com.mobiusmuse.innerorbit.R
import kotlin.math.min

/** Bundled static small-text optical cut. No provider, network, font variation work or per-frame loading. */
internal object IslandTypography {
    @Volatile private var cached: Typeface? = null
    fun typeface(context: Context): Typeface = cached ?: synchronized(this) {
        cached ?: try { context.resources.getFont(R.font.source_serif_4_smtext)
        } catch (error: android.content.res.Resources.NotFoundException) {
            Log.w("InnerOrbit", "Bundled serif unavailable; using system serif", error)
            Typeface.SERIF
        }.also { cached = it }
    }
    /** Uses this actual font's ascent/descent rather than an assumed line-height ratio. */
    fun fit(paint: Paint, requested: Float, availableWidth: Float, availableHeight: Float, density: Float): Float {
        val previous = paint.textSize
        paint.textSize = requested
        val metrics = paint.fontMetrics
        val heightFactor = (availableHeight.coerceAtLeast(1f) / (metrics.descent - metrics.ascent).coerceAtLeast(1f)).coerceIn(0f, 1f)
        paint.textSize = previous
        return min(requested * heightFactor, 20 * density).coerceAtLeast(8 * density)
    }
}
