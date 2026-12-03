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

    private fun assertInside(safe: IslandGeometry.SafeArea, placement: IslandGeometry.Placement) {
        assertTrue(placement.x >= safe.left)
        assertTrue(placement.y >= safe.top)
        assertTrue(placement.x + placement.width <= safe.right)
        assertTrue(placement.y + placement.height <= safe.bottom)
        assertTrue(placement.width > 0 && placement.height > 0)
    }
}
