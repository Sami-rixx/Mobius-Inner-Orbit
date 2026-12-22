package com.mobiusmuse.innerorbit.overlay

import kotlin.math.min

/** Finite monotonic easing, zero endpoint velocity, no overshoot/spring or independent running animation. */
internal object IslandMotion {
    private fun unit(value: Float) = if (value.isFinite()) value.coerceIn(0f, 1f).toDouble() else 0.0
    fun ease(value: Float): Float {
        val t = unit(value)
        return (t * t * t * (t * (t * 6 - 15) + 10)).coerceIn(0.0, 1.0).toFloat()
    }
    private fun fade(value: Float, start: Double, end: Double): Float {
        val t = ((unit(value) - start) / (end - start)).coerceIn(0.0, 1.0)
        return (t * t * (3 - 2 * t)).toFloat()
    }
    fun previewAlpha(reveal: Float) = 1f - fade(reveal, 0.0, .28)
    fun cardAlpha(reveal: Float) = fade(reveal, .32, .90)
    fun radius(width: Int, height: Int, density: Float, reveal: Float): Float {
        val r = height / 2.0 * (1 - unit(reveal)) + 16 * density * unit(reveal)
        return r.toFloat().coerceIn(0f, min(width, height).coerceAtLeast(0) / 2f)
    }
}
