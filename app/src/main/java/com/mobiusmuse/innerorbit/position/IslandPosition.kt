package com.mobiusmuse.innerorbit.position

import com.mobiusmuse.innerorbit.overlay.IslandGeometry
import kotlin.math.roundToInt

/** A settled user position, not an enabled flag or automatic service-start request. */
internal data class IslandPosition(
    val x: Int,
    val y: Int,
    val preferredEdge: IslandGeometry.Edge,
    val display: DisplayConfiguration,
    val pillWidth: Int,
    val pillHeight: Int,
)

internal data class DisplayConfiguration(
    val width: Int,
    val height: Int,
    val rotation: Int,
    val densityDpi: Int,
    val safe: IslandGeometry.SafeArea,
) {
    fun isValid(): Boolean = width in 1..100_000 && height in 1..100_000 &&
        densityDpi in 1..10_000 && rotation in 0..3 &&
        safe.left >= 0 && safe.top >= 0 && safe.right <= width && safe.bottom <= height &&
        safe.right > safe.left && safe.bottom > safe.top
}

internal object PositionRestoration {
    fun restore(
        saved: IslandPosition?, current: DisplayConfiguration,
        width: Int, height: Int, margin: Int,
    ): IslandGeometry.Placement {
        check(current.isValid()) { "Invalid current display configuration" }
        if (saved == null || !saved.display.isValid() ||
            saved.pillWidth !in 1..saved.display.width || saved.pillHeight !in 1..saved.display.height
        ) return IslandGeometry.topRight(current.safe, width, height, margin)

        // Clamp corrupted/extreme coordinates before using them in proportional calculations.
        val old = IslandGeometry.clamp(saved.display.safe,
            IslandGeometry.Placement(saved.x, saved.y, saved.pillWidth, saved.pillHeight), 0)
        val sameFrame = saved.display == current && old.width == width && old.height == height
        val y = if (sameFrame) old.y else {
            val oldTravel = (saved.display.safe.bottom - saved.display.safe.top - old.height).coerceAtLeast(0)
            val fraction = if (oldTravel == 0) 0.0 else
                (old.y.toDouble() - saved.display.safe.top) / oldTravel
            val newTravel = (current.safe.bottom - current.safe.top - height).coerceAtLeast(0)
            (current.safe.top + fraction.coerceIn(0.0, 1.0) * newTravel).roundToInt()
        }
        return IslandGeometry.snap(current.safe,
            IslandGeometry.Placement(old.x, y, width, height), saved.preferredEdge, margin)
    }
}
