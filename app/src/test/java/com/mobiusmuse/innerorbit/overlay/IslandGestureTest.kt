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

}
