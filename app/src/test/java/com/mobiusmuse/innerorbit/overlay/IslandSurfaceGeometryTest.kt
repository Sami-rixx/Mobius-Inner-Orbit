package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class IslandSurfaceGeometryTest {
    private val safe = IslandGeometry.SafeArea(0, 24, 400, 800)
    private val home = IslandGeometry.Placement(292, 600, 100, 36)

    @Test fun defaultCardIs280By156DpAndBelow180DpCap() {
        for (density in listOf(1f, 1.5f, 2f, 3f, 4f)) {
            val size = IslandSurfaceGeometry.expandedSize(density, 4000, 4000)
            assertEquals((280 * density).toInt(), size.width)
            assertEquals((156 * density).toInt(), size.height)
            assertTrue(size.height <= 180 * density)
        }
    }

    @Test fun cardConstrainedByAvailableDisplaySpace() {
        assertEquals(IslandSurfaceGeometry.Size(200, 90), IslandSurfaceGeometry.expandedSize(3f, 200, 90))
    }

    @Test fun tinyCardRemainsPositiveInsteadOfIllegalWindowDimensions() {
        assertEquals(IslandSurfaceGeometry.Size(1, 1), IslandSurfaceGeometry.expandedSize(1f, 0, -10))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidDensityIsRejected() { IslandSurfaceGeometry.expandedSize(Float.NaN, 400, 800) }

    @Test fun expandedDragStoresCollapsedSizeNotCardSize() {
        val actualCard = IslandGeometry.Placement(8, 400, 280, 156)
        val result = IslandSurfaceGeometry.collapsedAfterDrag(safe, actualCard, home, IslandGeometry.Edge.LEFT, 8)
        assertEquals(IslandGeometry.Placement(8, 400, 100, 36), result)
    }

    @Test fun expandedDragPreservesChosenRightEdgeWhenCollapsing() {
        val actualCard = IslandGeometry.Placement(112, 500, 280, 156)
        val result = IslandSurfaceGeometry.collapsedAfterDrag(safe, actualCard, home, IslandGeometry.Edge.RIGHT, 8)
        assertEquals(IslandGeometry.Placement(292, 500, 100, 36), result)
    }

    @Test fun collapsedDragStillPersistsExactM2Coordinates() {
        val actualPill = home.copy(x = 8, y = 400)
        assertEquals(actualPill, IslandSurfaceGeometry.collapsedAfterDrag(safe, actualPill, home, IslandGeometry.Edge.LEFT, 8))
    }

    @Test fun cardDragCannotPersistOutOfSafeAreaHome() {
        val invalid = IslandGeometry.Placement(Int.MIN_VALUE, Int.MAX_VALUE, 280, 156)
        val result = IslandSurfaceGeometry.collapsedAfterDrag(safe, invalid, home, IslandGeometry.Edge.RIGHT, 8)
        assertEquals(IslandGeometry.Placement(292, 756, 100, 36), result)
    }
}
