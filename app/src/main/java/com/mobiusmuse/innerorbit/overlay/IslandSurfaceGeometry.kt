package com.mobiusmuse.innerorbit.overlay

import kotlin.math.min

/** Sizing and saved-home policy are independent of Android layout/animation callbacks. */
internal object IslandSurfaceGeometry {
    data class Size(val width: Int, val height: Int)

    fun expandedSize(density: Float, availableWidth: Int, availableHeight: Int): Size {
        require(density.isFinite() && density > 0f)
        return Size(min((280 * density).toInt(), availableWidth).coerceAtLeast(1),
            min((156 * density).toInt(), availableHeight).coerceAtLeast(1))
    }

    fun collapsedAfterDrag(
        safe: IslandGeometry.SafeArea, actual: IslandGeometry.Placement,
        previousHome: IslandGeometry.Placement, edge: IslandGeometry.Edge, margin: Int,
    ): IslandGeometry.Placement = IslandGeometry.snap(safe,
        actual.copy(width = previousHome.width, height = previousHome.height), edge, margin)
}
