package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandGestureTest {
    private fun gesture() = IslandGesture(8f, 500)

    @Test fun tapWithinSlopNeverStartsDrag() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertNull(input.move(104f, 103f))
        assertEquals(IslandGesture.Release.TAP, input.up(104f, 103f, 100))
        assertEquals(IslandGesture.State.IDLE, input.state)
    }

    @Test fun exactSlopIsNotDragging() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertNull(input.move(108f, 100f))
        assertEquals(IslandGesture.Release.TAP, input.up(108f, 100f, 100))
    }

    @Test fun diagonalBeyondSlopStartsDrag() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertEquals(IslandGesture.Delta(6f, 6f), input.move(106f, 106f))
        assertEquals(IslandGesture.State.DRAGGING, input.state)
        assertEquals(IslandGesture.Release.DRAG, input.up(106f, 106f, 100))
    }

    @Test fun longPressPendingThenReleaseIsInertLongPress() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertEquals(IslandGesture.State.PRESSED, input.state)
        input.awaitLongPress()
        assertEquals(IslandGesture.State.LONG_PRESS_PENDING, input.state)
        assertEquals(IslandGesture.Release.LONG_PRESS, input.up(100f, 100f, 600))
    }

    @Test fun draggingCanBeginAfterLongHold() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.awaitLongPress()
        input.move(150f, 200f)
        assertEquals(IslandGesture.Release.DRAG, input.up(150f, 200f, 1000))
    }

    @Test fun dragRemainsDragWhenPointerReturnsToStart() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.move(150f, 100f)
        assertEquals(IslandGesture.Delta(0f, 0f), input.move(100f, 100f))
        assertEquals(IslandGesture.Release.DRAG, input.up(100f, 100f, 100))
    }

    @Test fun cancelDiscardsGestureAndIgnoresRemainingUp() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.move(150f, 100f)
        assertTrue(input.cancel())
        assertEquals(IslandGesture.Release.NONE, input.up(150f, 100f, 100))
    }

    @Test fun finalUpCanCrossSlopWithoutLastMove() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertEquals(IslandGesture.Release.DRAG, input.up(150f, 100f, 100))
    }

    @Test fun pendingStateAloneDoesNotMakeShortHoldALongPress() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.awaitLongPress()
        assertEquals(IslandGesture.Release.TAP, input.up(100f, 100f, 200))
    }

    @Test fun longPressThresholdIsInclusive() {
        val input = gesture()
        input.down(100f, 100f, 10)
        assertEquals(IslandGesture.Release.LONG_PRESS, input.up(100f, 100f, 510))
    }

    @Test fun delayedLongPressArmDoesNotOverrideDrag() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.move(150f, 100f)
        input.awaitLongPress()
        assertEquals(IslandGesture.State.DRAGGING, input.state)
    }

    @Test fun delayedTimeoutAfterCancelDoesNothing() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.cancel()
        input.awaitLongPress()
        assertEquals(IslandGesture.State.IDLE, input.state)
    }

    @Test fun motionWithoutDownDoesNothing() {
        val input = gesture()
        assertNull(input.move(500f, 500f))
        assertEquals(IslandGesture.Release.NONE, input.up(500f, 500f, 100))
    }

    @Test fun negativeScreenDeltaPreservesDirection() {
        val input = gesture()
        input.down(500f, 500f, 0)
        assertEquals(IslandGesture.Delta(-100f, -200f), input.move(400f, 300f))
    }

    @Test fun nextDownResetsPreviousDragReference() {
        val input = gesture()
        input.down(500f, 500f, 0)
        input.move(400f, 300f)
        input.down(20f, 40f, 200)
        assertEquals(IslandGesture.Delta(20f, 0f), input.move(40f, 40f))
    }

    @Test fun nonFiniteDownNeverArmsGesture() {
        val input = gesture()
        input.down(Float.NaN, 100f, 0)
        assertEquals(IslandGesture.State.IDLE, input.state)
        input.down(100f, Float.POSITIVE_INFINITY, 0)
        assertEquals(IslandGesture.State.IDLE, input.state)
    }

    @Test fun nonFiniteUpResetsGestureWithoutReleaseAction() {
        val input = gesture()
        input.down(100f, 100f, 0)
        input.move(150f, 100f)
        assertEquals(IslandGesture.Release.NONE, input.up(Float.NaN, 100f, 100))
        assertEquals(IslandGesture.State.IDLE, input.state)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTouchSlopIsRejected() { IslandGesture(Float.NaN, 500) }


    @Test fun expandedBodyTapIsClassifiedWithoutCollapseControlAction() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Release.TAP, input.up(100f, 100f, 100))
    }

    @Test fun expandedCollapseControlRequiresDownAndUpOnControl() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true, collapseControl = true)
        assertEquals(IslandGesture.Release.COLLAPSE_CONTROL, input.up(100f, 100f, 100, collapseControl = true))
    }

    @Test fun bodyDownFollowedByControlUpCannotActivateCollapse() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Release.TAP, input.up(100f, 100f, 100, collapseControl = true))
    }

    @Test fun controlDownFollowedByBodyUpCannotActivateCollapse() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true, collapseControl = true)
        assertEquals(IslandGesture.Release.TAP, input.up(100f, 100f, 100, collapseControl = false))
    }

    @Test fun controlFlagsAreIgnoredOnCollapsedPill() {
        val input = gesture()
        input.down(100f, 100f, 0, collapseControl = true)
        assertEquals(IslandGesture.Release.TAP, input.up(100f, 100f, 100, collapseControl = true))
    }

    @Test fun longPressOnCollapseDoesNotClick() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true, collapseControl = true)
        input.awaitLongPress()
        assertEquals(IslandGesture.Release.LONG_PRESS, input.up(100f, 100f, 600, collapseControl = true))
    }

    @Test fun expandedDownwardSwipeDoesNotEmitWindowDragDeltas() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertNull(input.move(102f, 120f))
        assertEquals(IslandGesture.State.SWIPING_DOWN, input.state)
        assertEquals(IslandGesture.Release.SWIPE_DOWN, input.up(102f, 150f, 100))
    }

    @Test fun collapsedDownwardSwipeRemainsAnM2Drag() {
        val input = gesture()
        input.down(100f, 100f, 0)
        assertEquals(IslandGesture.Delta(2f, 20f), input.move(102f, 120f))
        assertEquals(IslandGesture.Release.DRAG, input.up(102f, 150f, 100))
    }

    @Test fun tinyExpandedDownwardJitterDoesNotCollapse() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Release.TAP, input.up(102f, 105f, 100))
    }

    @Test fun shortSwipeBeyondSlopButBelowSwipeThresholdIsInert() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertNull(input.move(100f, 112f))
        assertEquals(IslandGesture.Release.NONE, input.up(100f, 120f, 100))
    }

    @Test fun returnedSwipeCannotTurnIntoTapOrDrag() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        input.move(100f, 150f)
        assertEquals(IslandGesture.Release.NONE, input.up(100f, 100f, 100))
    }

    @Test fun expandedUpwardMotionRemainsDrag() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Delta(0f, -50f), input.move(100f, 50f))
        assertEquals(IslandGesture.Release.DRAG, input.up(100f, 50f, 100))
    }

    @Test fun initiallyHorizontalDragCannotLaterBecomeCollapseSwipe() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        input.move(150f, 102f)
        assertEquals(IslandGesture.Delta(50f, 200f), input.move(150f, 300f))
        assertEquals(IslandGesture.Release.DRAG, input.up(150f, 300f, 100))
    }

    @Test fun diagonalDirectionWithoutDownwardDominanceRemainsDrag() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Delta(20f, 20f), input.move(120f, 120f))
        assertEquals(IslandGesture.Release.DRAG, input.up(150f, 150f, 100))
    }

    @Test fun swipeControlDragCannotAlsoClickControl() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true, collapseControl = true)
        input.move(150f, 100f)
        assertEquals(IslandGesture.Release.DRAG, input.up(100f, 100f, 100, collapseControl = true))
    }

    @Test fun cancelSwipeClearsExpandedAndControlCapture() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true, collapseControl = true)
        input.move(100f, 150f)
        input.cancel()
        assertEquals(IslandGesture.Release.NONE, input.up(100f, 150f, 100, collapseControl = true))
        input.down(100f, 100f, 200)
        assertEquals(IslandGesture.Release.DRAG, input.up(100f, 150f, 300))
    }

    @Test fun finalUpWithoutMoveCanClassifySwipeDown() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Release.SWIPE_DOWN, input.up(100f, 150f, 100))
    }

    @Test fun longHoldCanStillBecomeSwipeButNeverOpensWorkshop() {
        val input = gesture()
        input.down(100f, 100f, 0, expanded = true)
        input.awaitLongPress()
        input.move(100f, 150f)
        assertEquals(IslandGesture.Release.SWIPE_DOWN, input.up(100f, 150f, 1500))
    }

    @Test fun explicitSwipeDistanceHasInclusiveThreshold() {
        val input = IslandGesture(8f, 500, 32f)
        input.down(100f, 100f, 0, expanded = true)
        assertEquals(IslandGesture.Release.SWIPE_DOWN, input.up(100f, 132f, 100))
    }

    @Test(expected = IllegalArgumentException::class)
    fun swipeThresholdBelowTouchSlopIsRejected() { IslandGesture(8f, 500, 4f) }

}
