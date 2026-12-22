package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandGeometryTest {
    private val portrait = IslandGeometry.SafeArea(0, 72, 1080, 2250)

    @Test fun placesTinyPillAtTopRightBelowStatusBar() {
        assertEquals(IslandGeometry.Placement(724, 96, 332, 108),
            IslandGeometry.topRight(portrait, 332, 108, 24))
    }

    @Test fun landscapeRespectsSideCutoutAndNavigationInsets() {
        val safe = IslandGeometry.SafeArea(100, 24, 2200, 980)
        val actual = IslandGeometry.topRight(safe, 332, 108, 24)
        assertEquals(1844, actual.x)
        assertEquals(48, actual.y)
        assertInside(safe, actual)
    }

    @Test fun oversizedPillIsClampedToSafeArea() {
        val safe = IslandGeometry.SafeArea(10, 20, 30, 40)
        assertEquals(IslandGeometry.Placement(10, 20, 20, 20),
            IslandGeometry.topRight(safe, 332, 108, 24))
    }

    @Test fun largeMarginsNeverPushPillOutsideSafeArea() {
        assertInside(portrait, IslandGeometry.topRight(portrait, 332, 108, 10_000))
    }

    @Test fun negativeMarginBecomesZero() {
        assertEquals(IslandGeometry.Placement(748, 72, 332, 108),
            IslandGeometry.topRight(portrait, 332, 108, -24))
    }

    @Test fun degenerateRequestedSizeStaysPositive() {
        val actual = IslandGeometry.topRight(portrait, 0, -10, 24)
        assertEquals(1, actual.width)
        assertEquals(1, actual.height)
        assertInside(portrait, actual)
    }

    @Test fun onePixelAvailableAreaRemainsBounded() {
        val safe = IslandGeometry.SafeArea(10, 20, 11, 21)
        assertEquals(IslandGeometry.Placement(10, 20, 1, 1),
            IslandGeometry.topRight(safe, 332, 108, 24))
    }

    @Test(expected = IllegalStateException::class)
    fun rejectsEmptySafeAreaInsteadOfCreatingOffscreenWindow() {
        IslandGeometry.topRight(IslandGeometry.SafeArea(0, 0, 0, 0), 332, 108, 24)
    }

    @Test fun repeatPlacementDoesNotAccumulateOffsets() {
        val first = IslandGeometry.topRight(portrait, 332, 108, 24)
        repeat(20) { assertEquals(first, IslandGeometry.topRight(portrait, 332, 108, 24)) }
    }

    @Test fun variedSizesAndInsetsRemainInsideTheirSafeArea() {
        for (width in listOf(1, 80, 1080, 2400)) {
            for (height in listOf(1, 60, 1080, 2400)) {
                val safe = IslandGeometry.SafeArea(11, 25, 11 + width, 25 + height)
                for (pillWidth in listOf(1, 88, 240, 720)) {
                    for (pillHeight in listOf(1, 36, 108)) {
                        assertInside(safe, IslandGeometry.topRight(safe, pillWidth, pillHeight, 24))
                    }
                }
            }
        }
    }

    @Test fun dragClampKeepsSafeMarginsAtEveryCorner() {
        for (x in listOf(-1000, 0, 500, 5000)) for (y in listOf(-1000, 0, 500, 5000)) {
            val actual = IslandGeometry.clamp(portrait, IslandGeometry.Placement(x, y, 332, 108), 24)
            assertTrue(actual.x >= portrait.left + 24)
            assertTrue(actual.x + actual.width <= portrait.right - 24)
            assertTrue(actual.y >= portrait.top + 24)
            assertTrue(actual.y + actual.height <= portrait.bottom - 24)
        }
    }

    @Test fun extremeCoordinatesClampWithoutOverflow() {
        assertEquals(IslandGeometry.Placement(24, 2118, 332, 108),
            IslandGeometry.clamp(portrait, IslandGeometry.Placement(Int.MIN_VALUE, Int.MAX_VALUE, 332, 108), 24))
    }

    @Test fun dragWithNegativeMarginStillStaysInSafeArea() {
        val actual = IslandGeometry.clamp(portrait, IslandGeometry.Placement(-50, -50, 332, 108), -20)
        assertEquals(0, actual.x)
        assertEquals(72, actual.y)
    }

    @Test fun edgeSnapChangesOnlyHorizontalPositionAtOrdinarySizes() {
        val input = IslandGeometry.Placement(400, 800, 332, 108)
        assertEquals(input.copy(x = 24), IslandGeometry.snap(portrait, input, IslandGeometry.Edge.LEFT, 24))
        assertEquals(input.copy(x = 724), IslandGeometry.snap(portrait, input, IslandGeometry.Edge.RIGHT, 24))
    }

    @Test fun selectsLeftWhenCenterIsLeftOfSafeMidpoint() {
        assertEquals(IslandGeometry.Edge.LEFT,
            IslandGeometry.nearestEdge(portrait, IslandGeometry.Placement(300, 800, 332, 108)))
    }

    @Test fun selectsRightWhenCenterIsRightOfSafeMidpoint() {
        assertEquals(IslandGeometry.Edge.RIGHT,
            IslandGeometry.nearestEdge(portrait, IslandGeometry.Placement(400, 800, 332, 108)))
    }

    @Test fun exactEdgeTieSelectsRightDeterministically() {
        assertEquals(IslandGeometry.Edge.RIGHT,
            IslandGeometry.nearestEdge(portrait, IslandGeometry.Placement(374, 800, 332, 108)))
    }

    @Test fun tinyAreaReducesMarginRatherThanGoingOffscreen() {
        val safe = IslandGeometry.SafeArea(10, 20, 30, 40)
        assertEquals(IslandGeometry.Placement(10, 20, 20, 20),
            IslandGeometry.snap(safe, IslandGeometry.Placement(1000, 1000, 332, 108), IslandGeometry.Edge.RIGHT, 24))
    }

    private fun assertInside(safe: IslandGeometry.SafeArea, placement: IslandGeometry.Placement) {
        assertTrue(placement.x >= safe.left)
        assertTrue(placement.y >= safe.top)
        assertTrue(placement.x + placement.width <= safe.right)
        assertTrue(placement.y + placement.height <= safe.bottom)
        assertTrue(placement.width > 0 && placement.height > 0)
    }
}
