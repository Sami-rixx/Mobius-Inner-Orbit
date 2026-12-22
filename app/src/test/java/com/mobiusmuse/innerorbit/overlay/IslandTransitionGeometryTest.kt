package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class IslandTransitionGeometryTest {
    private val safe = IslandGeometry.SafeArea(0, 24, 400, 800)
    private val pill = IslandGeometry.Placement(292, 40, 100, 36)
    private val card = IslandGeometry.Placement(112, 40, 280, 156)

    @Test fun durationIsRestrainedAndWithinApprovedRange() {
        assertEquals(270L, IslandTransitionGeometry.DURATION_MILLIS)
        assertTrue(IslandTransitionGeometry.DURATION_MILLIS in 250L..300L)
    }

    @Test fun fractionZeroUsesActualSmallWindowNotExpandedHitRegion() {
        assertEquals(pill, IslandTransitionGeometry.frame(pill, card, 0f, safe, 8))
    }

    @Test fun fractionOneUsesExactTargetBounds() {
        assertEquals(card, IslandTransitionGeometry.frame(pill, card, 1f, safe, 8))
    }

    @Test fun intermediateWindowActuallyResizesAndRetainsRightEdge() {
        assertEquals(IslandGeometry.Placement(202, 40, 190, 96),
            IslandTransitionGeometry.frame(pill, card, 0.5f, safe, 8))
    }

    @Test fun leftEdgeExpansionKeepsHorizontalAnchor() {
        val leftPill = pill.copy(x = 8)
        val leftCard = card.copy(x = 8)
        repeat(101) { index ->
            assertEquals(8, IslandTransitionGeometry.frame(leftPill, leftCard, index / 100f, safe, 8).x)
        }
    }

    @Test fun everyFrameIsBoundedAndDoesNotOvershoot() {
        var lastWidth = 0
        var lastHeight = 0
        repeat(101) { index ->
            val frame = IslandTransitionGeometry.frame(pill, card, index / 100f, safe, 8)
            assertTrue(frame.width in pill.width..card.width)
            assertTrue(frame.height in pill.height..card.height)
            assertTrue(frame.width >= lastWidth && frame.height >= lastHeight)
            assertTrue(frame.x >= safe.left + 8 && frame.x + frame.width <= safe.right - 8)
            assertTrue(frame.y >= safe.top + 8 && frame.y + frame.height <= safe.bottom - 8)
            lastWidth = frame.width
            lastHeight = frame.height
        }
    }

    @Test fun collapseEndsAtSmallHitRegionWithoutResidualCardSize() {
        assertEquals(pill, IslandTransitionGeometry.frame(card, pill, 1f, safe, 8))
    }

    @Test fun bottomExpansionAndCollapseRecoverExactPillY() {
        val bottomPill = pill.copy(y = 756)
        val bottomCard = card.copy(y = 636)
        assertEquals(bottomPill, IslandTransitionGeometry.frame(bottomCard, bottomPill, 1f, safe, 8))
        repeat(101) { index ->
            val frame = IslandTransitionGeometry.frame(bottomPill, bottomCard, index / 100f, safe, 8)
            assertTrue(frame.y + frame.height <= safe.bottom - 8)
        }
    }

    @Test fun interruptionCanReverseFromCurrentActualBounds() {
        val halfway = IslandTransitionGeometry.frame(pill, card, 0.5f, safe, 8)
        assertEquals(halfway, IslandTransitionGeometry.frame(halfway, pill, 0f, safe, 8))
        assertEquals(pill, IslandTransitionGeometry.frame(halfway, pill, 1f, safe, 8))
    }

    @Test fun badFractionsAreClampedWithoutNonFiniteCoordinates() {
        assertEquals(pill, IslandTransitionGeometry.frame(pill, card, Float.NaN, safe, 8))
        assertEquals(pill, IslandTransitionGeometry.frame(pill, card, -10f, safe, 8))
        assertEquals(card, IslandTransitionGeometry.frame(pill, card, 10f, safe, 8))
    }

    @Test fun narrowSafeAreaClampsBothSizeAndCoordinates() {
        val tiny = IslandGeometry.SafeArea(10, 20, 30, 40)
        val actual = IslandTransitionGeometry.frame(pill, card, 0.5f, tiny, 8)
        assertEquals(IslandGeometry.Placement(10, 20, 20, 20), actual)
    }
}
