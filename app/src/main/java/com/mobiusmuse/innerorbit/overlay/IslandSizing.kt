package com.mobiusmuse.innerorbit.overlay

import com.mobiusmuse.innerorbit.settings.AppearanceSetting
import kotlin.math.ceil
import kotlin.math.min

/** Finite, positive, safe-area-bounded actual window dimensions at every scale. */
internal object IslandSizing {
    fun collapsed(density: Float, scale: Float, textWidth: Float, availableWidth: Int, availableHeight: Int): IslandSurfaceGeometry.Size {
        require(density.isFinite() && density > 0)
        val size = AppearanceSetting.SIZE.bounded(scale)
        val width = ceil((if (textWidth.isFinite()) textWidth.coerceAtLeast(0f) else 0f) * size + 24 * density * size)
            .coerceIn(88 * density * size, 240 * density * size).toInt()
        return IslandSurfaceGeometry.Size(min(width, availableWidth).coerceAtLeast(1),
            min((36 * density * size).toInt(), availableHeight).coerceAtLeast(1))
    }
    fun fontPixels(density: Float, scaledDensity: Float, fontScale: Float, baseSp: Float): Float =
        (baseSp * scaledDensity * AppearanceSetting.FONT.bounded(fontScale)).coerceIn(10 * density, 20 * density)
    fun fittedFont(requested: Float, textWidth: Float, availableWidth: Float, availableHeight: Float, density: Float): Float {
        val factor = if (textWidth > 0 && textWidth.isFinite()) (availableWidth / textWidth).coerceIn(0f, 1f) else 1f
        return min(requested * factor, availableHeight.coerceAtLeast(1f) / 1.3f).coerceIn(8 * density, 20 * density)
    }
}
