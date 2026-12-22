package com.mobiusmuse.innerorbit.rotation

import org.junit.Assert.*
import org.junit.Test

class RotationEnvironmentTest {
    private val ready = RotationEnvironment(serviceReady = true)
    @Test fun unattachedServiceCannotRotate() { assertFalse(RotationEnvironment().allows(false)) }
    @Test fun readyVisibleCollapsedInteractiveServiceMayRotate() { assertTrue(ready.allows(true)) }
    @Test fun screenOffAlwaysPauses() { assertFalse(ready.copy(screenOn = false).allows(false)) }
    @Test fun expansionAndTransitionsPause() { assertFalse(ready.copy(presentationBlocked = true).allows(false)) }
    @Test fun pressAndDragPause() { assertFalse(ready.copy(interacting = true).allows(false)) }
    @Test fun hiddenLandscapePauses() { assertFalse(ready.copy(hidden = true).allows(false)) }
    @Test fun batterySaverPausesOnlyWhenOptedIn() {
        assertFalse(ready.copy(powerSave = true).allows(true)); assertTrue(ready.copy(powerSave = true).allows(false))
    }
    @Test fun clearingOneGateDoesNotClearOthers() {
        val state = ready.copy(screenOn = false, interacting = true, powerSave = true)
        assertFalse(state.copy(screenOn = true).allows(false))
        assertFalse(state.copy(interacting = false).allows(false))
        assertTrue(state.copy(screenOn = true, interacting = false).allows(false))
    }
}
