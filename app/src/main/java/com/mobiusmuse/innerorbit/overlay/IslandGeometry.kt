package com.mobiusmuse.innerorbit.overlay

/** Pixel-space safe placement, independent of Android so boundary cases are unit-testable. */
internal object IslandGeometry {
    data class SafeArea(val left: Int, val top: Int, val right: Int, val bottom: Int)
    data class Placement(val x: Int, val y: Int, val width: Int, val height: Int)

    fun topRight(safe: SafeArea, width: Int, height: Int, margin: Int): Placement {
        check(safe.right > safe.left && safe.bottom > safe.top) { "No safe display area" }
        val actualWidth = width.coerceIn(1, safe.right - safe.left)
        val actualHeight = height.coerceIn(1, safe.bottom - safe.top)
        val gap = margin.coerceAtLeast(0)
        return Placement(
            (safe.right - actualWidth - gap).coerceIn(safe.left, safe.right - actualWidth),
            (safe.top + gap).coerceIn(safe.top, safe.bottom - actualHeight),
            actualWidth, actualHeight,
        )
    }
}
