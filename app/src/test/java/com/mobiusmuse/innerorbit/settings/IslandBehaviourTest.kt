package com.mobiusmuse.innerorbit.settings

import org.junit.Assert.*
import org.junit.Test

class IslandBehaviourTest {
    @Test fun quietDefaultsPreserveM5Visibility() {
        val defaults = IslandBehaviour()
        BehaviourSetting.entries.forEach { assertFalse(defaults.value(it)) }
        assertFalse(defaults.hidden(true)); assertFalse(defaults.hidden(false))
    }
    @Test fun landscapeToggleNeverHidesPortrait() {
        val settings = IslandBehaviour(hideInLandscape = true)
        assertTrue(settings.hidden(true)); assertFalse(settings.hidden(false))
    }
    @Test fun changingOneToggleDoesNotChangeTheOthers() {
        BehaviourSetting.entries.forEach { setting ->
            val changed = IslandBehaviour().changed(setting, true)
            BehaviourSetting.entries.forEach { assertEquals(it == setting, changed.value(it)) }
        }
    }
    @Test fun resetRevisionIncrementsStrictly() { assertEquals(2L, PositionResetRevision.next(PositionResetRevision.next(0))) }
    @Test fun oldPositionRevisionIsInvalidAfterReset() {
        assertTrue(PositionResetRevision.matches(0, 0)); assertFalse(PositionResetRevision.matches(0, 1))
        assertTrue(PositionResetRevision.matches(1, 1)); assertFalse(PositionResetRevision.matches(-1, -1))
    }
    @Test(expected = IllegalArgumentException::class) fun resetRevisionCannotOverflow() { PositionResetRevision.next(Long.MAX_VALUE) }
    @Test(expected = IllegalArgumentException::class) fun negativeResetRevisionRejected() { PositionResetRevision.next(-1) }
}
