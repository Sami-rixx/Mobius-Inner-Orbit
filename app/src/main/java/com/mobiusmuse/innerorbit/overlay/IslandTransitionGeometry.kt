package com.mobiusmuse.innerorbit.overlay

import kotlin.math.roundToInt

/** The surface is resized, not scaled inside a preallocated expanded touch window. */
internal object IslandTransitionGeometry {
    const val DURATION_MILLIS = 270L

    fun frame(
        from: IslandGeometry.Placement, to: IslandGeometry.Placement, fraction: Float,
        safe: IslandGeometry.SafeArea, margin: Int,
    ): IslandGeometry.Placement {
        val progress = if (fraction.isFinite()) fraction.coerceIn(0f, 1f).toDouble() else 0.0
        fun lerp(start: Int, end: Int) = (start.toDouble() + (end.toDouble() - start) * progress).roundToInt()
        return IslandGeometry.clamp(safe, IslandGeometry.Placement(
            lerp(from.x, to.x), lerp(from.y, to.y),
            lerp(from.width, to.width), lerp(from.height, to.height),
        ), margin)
    }
}
