package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class IslandMotionTest {
    @Test fun exactEndpointsAndSymmetricMidpoint() {
        assertEquals(0f, IslandMotion.ease(0f)); assertEquals(1f, IslandMotion.ease(1f)); assertEquals(.5f, IslandMotion.ease(.5f))
    }
    @Test fun easingIsMonotonicAndNeverOvershoots() {
        var previous = 0f
        repeat(1001) { i -> val current = IslandMotion.ease(i / 1000f)
            assertTrue(current in 0f..1f); assertTrue(current >= previous); previous = current
        }
    }
    @Test fun gentleEndpointVelocityWithoutBounce() {
        assertTrue(IslandMotion.ease(.01f) < .001f); assertTrue(1 - IslandMotion.ease(.99f) < .001f)
    }
    @Test fun malformedFractionsCannotEscapeBounds() {
        assertEquals(0f, IslandMotion.ease(Float.NaN)); assertEquals(0f, IslandMotion.ease(-1f)); assertEquals(1f, IslandMotion.ease(2f))
    }
    @Test fun previewAndCardNeverGhostThroughEachOther() {
        repeat(101) { i -> val r = i / 100f
            assertTrue(IslandMotion.previewAlpha(r) == 0f || IslandMotion.cardAlpha(r) == 0f)
        }
    }
    @Test fun fadeEndpointsRestoreOpaqueStableText() {
        assertEquals(1f, IslandMotion.previewAlpha(0f)); assertEquals(0f, IslandMotion.cardAlpha(0f))
        assertEquals(0f, IslandMotion.previewAlpha(1f)); assertEquals(1f, IslandMotion.cardAlpha(1f))
    }
    @Test fun cornerRadiusAlwaysFitsTinyActualWindow() {
        repeat(101) { i -> assertTrue(IslandMotion.radius(2, 1, 3f, i / 100f) in 0f..0.5f) }
        assertEquals(18f, IslandMotion.radius(120, 36, 1f, 0f)); assertEquals(16f, IslandMotion.radius(280, 156, 1f, 1f))
    }
    @Test fun easedBoundsKeepAcceptedDurationAndRightAnchor() {
        assertEquals(270L, IslandTransitionGeometry.DURATION_MILLIS)
        val safe = IslandGeometry.SafeArea(0, 0, 400, 800)
        val from = IslandGeometry.Placement(292, 40, 100, 36); val to = IslandGeometry.Placement(112, 40, 280, 156)
        repeat(101) { i -> val frame = IslandTransitionGeometry.frame(from, to, IslandMotion.ease(i / 100f), safe, 8)
            assertEquals(392, frame.x + frame.width); assertTrue(frame.width in 100..280); assertTrue(frame.height in 36..156)
        }
    }
}
