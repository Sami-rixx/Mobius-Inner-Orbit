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
}
