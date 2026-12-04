package com.mobiusmuse.innerorbit.overlay

import com.mobiusmuse.innerorbit.overlay.IslandActionRouting.Action
import com.mobiusmuse.innerorbit.overlay.IslandActionRouting.Control
import org.junit.Assert.assertEquals
import org.junit.Test

class IslandActionRoutingTest {
    @Test fun collapsedTapStillExpands() { assertEquals(Action.EXPAND, IslandActionRouting.resolve(IslandGesture.Release.TAP, false)) }
    @Test fun collapsedHoldOpensWorkshop() { assertEquals(Action.WORKSHOP, IslandActionRouting.resolve(IslandGesture.Release.LONG_PRESS, false)) }
    @Test fun expandedHoldDoesNotOpenWorkshop() { assertEquals(Action.NONE, IslandActionRouting.resolve(IslandGesture.Release.LONG_PRESS, true, Control.WORKSHOP)) }
    @Test fun workshopControlOpensWorkshop() { assertEquals(Action.WORKSHOP, IslandActionRouting.resolve(IslandGesture.Release.COLLAPSE_CONTROL, true, Control.WORKSHOP)) }
    @Test fun collapseControlStillCollapses() { assertEquals(Action.COLLAPSE, IslandActionRouting.resolve(IslandGesture.Release.COLLAPSE_CONTROL, true, Control.COLLAPSE)) }
    @Test fun bodyCannotActivateEitherControl() { assertEquals(Action.NONE, IslandActionRouting.resolve(IslandGesture.Release.TAP, true, Control.WORKSHOP)) }
    @Test fun dragWinsOverWorkshopControl() { assertEquals(Action.DRAG, IslandActionRouting.resolve(IslandGesture.Release.DRAG, true, Control.WORKSHOP)) }
    @Test fun swipeWinsOverWorkshopControl() { assertEquals(Action.COLLAPSE, IslandActionRouting.resolve(IslandGesture.Release.SWIPE_DOWN, true, Control.WORKSHOP)) }
    @Test fun cancelledReleaseDoesNothing() { assertEquals(Action.NONE, IslandActionRouting.resolve(IslandGesture.Release.NONE, false)) }
    @Test fun longHoldFollowedByMovementRemainsDrag() {
        val gesture = IslandGesture(8f, 500)
        gesture.down(100f, 100f, 0); gesture.awaitLongPress(); gesture.move(150f, 100f)
        assertEquals(Action.DRAG, IslandActionRouting.resolve(gesture.up(150f, 100f, 900), false))
    }
    @Test fun previousAndNextRouteOnlyFromCapturedControls() {
        assertEquals(Action.PREVIOUS, IslandActionRouting.resolve(IslandGesture.Release.COLLAPSE_CONTROL, true, Control.PREVIOUS))
        assertEquals(Action.NEXT, IslandActionRouting.resolve(IslandGesture.Release.COLLAPSE_CONTROL, true, Control.NEXT))
        assertEquals(Action.NONE, IslandActionRouting.resolve(IslandGesture.Release.TAP, true, Control.NEXT))
    }
    @Test fun navigationControlDragAndSwipeKeepGesturePriority() {
        assertEquals(Action.DRAG, IslandActionRouting.resolve(IslandGesture.Release.DRAG, true, Control.NEXT))
        assertEquals(Action.COLLAPSE, IslandActionRouting.resolve(IslandGesture.Release.SWIPE_DOWN, true, Control.PREVIOUS))
    }

}
