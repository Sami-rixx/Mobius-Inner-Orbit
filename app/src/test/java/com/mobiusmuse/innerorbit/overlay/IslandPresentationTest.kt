package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class IslandPresentationTest {
    @Test fun startsCollapsedAndNeverRestoresExpandedState() {
        val state = IslandPresentation()
        assertEquals(IslandPresentation.State.COLLAPSED, state.state)
        assertFalse(state.blocksRotation)
        assertFalse(state.isTransitioning)
    }

    @Test fun expansionBlocksFutureRotationBeforeAnimationCompletes() {
        val state = IslandPresentation()
        assertTrue(state.begin(true))
        assertEquals(IslandPresentation.State.EXPANDING, state.state)
        assertTrue(state.blocksRotation)
        assertTrue(state.isTransitioning)
        assertFalse(state.isExpanded)
    }

    @Test fun expandedRemainsRotationBlockedWithoutTimer() {
        val state = IslandPresentation()
        state.begin(true)
        state.finish(true)
        assertTrue(state.isExpanded)
        assertTrue(state.blocksRotation)
        assertFalse(state.isTransitioning)
    }

    @Test fun collapseRemainsBlockedUntilItFinishes() {
        val state = IslandPresentation()
        state.finish(true)
        state.begin(false)
        assertEquals(IslandPresentation.State.COLLAPSING, state.state)
        assertTrue(state.blocksRotation)
        state.finish(false)
        assertFalse(state.blocksRotation)
    }

    @Test fun collapseCanReverseAnInProgressExpansion() {
        val state = IslandPresentation()
        state.begin(true)
        assertTrue(state.begin(false))
        assertEquals(IslandPresentation.State.COLLAPSING, state.state)
    }

    @Test fun expansionCanReverseCollapseWithoutLosingRotationGate() {
        val state = IslandPresentation()
        state.finish(true)
        state.begin(false)
        assertTrue(state.begin(true))
        assertTrue(state.blocksRotation)
        assertEquals(IslandPresentation.State.EXPANDING, state.state)
    }

    @Test fun repeatedRequestsForSameTargetDoNotRestartAnimation() {
        val state = IslandPresentation()
        assertFalse(state.begin(false))
        assertTrue(state.begin(true))
        assertFalse(state.begin(true))
        state.finish(true)
        assertFalse(state.begin(true))
        assertTrue(state.begin(false))
        assertFalse(state.begin(false))
    }

    @Test fun resetOnDisableScreenOffOrConfigurationAlwaysCollapses() {
        for (target in listOf(IslandPresentation.State.EXPANDING, IslandPresentation.State.EXPANDED,
            IslandPresentation.State.COLLAPSING)) {
            val state = IslandPresentation()
            state.begin(true)
            if (target != IslandPresentation.State.EXPANDING) state.finish(true)
            if (target == IslandPresentation.State.COLLAPSING) state.begin(false)
            state.reset()
            assertEquals(IslandPresentation.State.COLLAPSED, state.state)
            assertFalse(state.isTransitioning)
            assertFalse(state.blocksRotation)
        }
    }

    @Test fun runtimeRotationGateTracksPresentationAndServiceState() {
        try {
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
            assertTrue(OverlayRuntime.rotationBlocked)
            OverlayRuntime.publish(OverlayRuntime.Phase.ON)
            assertFalse(OverlayRuntime.rotationBlocked)
            for (phase in listOf(IslandPresentation.State.EXPANDING, IslandPresentation.State.EXPANDED,
                IslandPresentation.State.COLLAPSING)) {
                OverlayRuntime.publishPresentation(phase)
                assertTrue(OverlayRuntime.rotationBlocked)
            }
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
            assertEquals(IslandPresentation.State.COLLAPSED, OverlayRuntime.presentationState)
            assertTrue(OverlayRuntime.rotationBlocked)
        } finally {
            OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
        }
    }
}
