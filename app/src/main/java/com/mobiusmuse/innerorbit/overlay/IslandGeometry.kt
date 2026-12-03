package com.mobiusmuse.innerorbit.overlay

/** Pixel-space safe placement, independent of Android so boundary cases are unit-testable. */
internal object IslandGeometry {
    data class SafeArea(val left: Int, val top: Int, val right: Int, val bottom: Int)
    enum class Edge { LEFT, RIGHT }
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

    fun clamp(safe: SafeArea, position: Placement, margin: Int): Placement {
        check(safe.right > safe.left && safe.bottom > safe.top) { "No safe display area" }
        val width = position.width.coerceIn(1, safe.right - safe.left)
        val height = position.height.coerceIn(1, safe.bottom - safe.top)
        val horizontalGap = margin.coerceIn(0, (safe.right - safe.left - width) / 2)
        val verticalGap = margin.coerceIn(0, (safe.bottom - safe.top - height) / 2)
        return Placement(
            position.x.coerceIn(safe.left + horizontalGap, safe.right - width - horizontalGap),
            position.y.coerceIn(safe.top + verticalGap, safe.bottom - height - verticalGap),
            width, height,
        )
    }

    fun nearestEdge(safe: SafeArea, position: Placement): Edge {
        val leftDistance = position.x.toLong() - safe.left
        val rightDistance = safe.right.toLong() - position.x - position.width
        return if (leftDistance < rightDistance) Edge.LEFT else Edge.RIGHT
    }

    fun snap(safe: SafeArea, position: Placement, edge: Edge, margin: Int): Placement =
        clamp(safe, position.copy(x = if (edge == Edge.LEFT) Int.MIN_VALUE else Int.MAX_VALUE), margin)

}
