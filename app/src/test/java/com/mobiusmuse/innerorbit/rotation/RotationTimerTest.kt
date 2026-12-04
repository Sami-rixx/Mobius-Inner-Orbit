package com.mobiusmuse.innerorbit.rotation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RotationTimerTest {
    private val plan = RotationTimer.Plan(RotationSettings(RotationMode.SEQUENTIAL, 1), listOf("a", "b"), "c", false)
    @Test fun defaultIntervalDoesNotFireEarlyAndRepeatsWithoutTicks() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan.copy(settings = RotationSettings(RotationMode.SEQUENTIAL))); runCurrent()
        advanceTimeBy(1_499_999); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(1); runCurrent(); assertEquals(1, calls)
        advanceTimeBy(1_500_000); runCurrent(); assertEquals(2, calls); timer.close()
    }
    @Test fun manualModeHasNoSleepingJob() = runTest {
        val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { fail("Manual must not rotate") })
        timer.update(plan.copy(settings = RotationSettings())); runCurrent(); assertFalse(timer.waiting)
        advanceTimeBy(10_000_000); runCurrent(); timer.close()
    }
    @Test fun manualNavigationResetRestartsFullInterval() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(50_000); timer.reset(); runCurrent()
        advanceTimeBy(59_999); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(1); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun unchangedSettingsEmissionDoesNotResetDeadline() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(30_000); timer.update(plan); runCurrent()
        advanceTimeBy(30_000); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun collectionOrPoolChangeStartsNewInterval() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(50_000)
        timer.update(plan.copy(candidateIds = listOf("x", "y"), collectionId = "other")); runCurrent()
        advanceTimeBy(10_000); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(50_000); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun emptyOrSinglePoolHasNoTimer() = runTest {
        val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { fail("Not enough candidates") })
        timer.update(plan.copy(candidateIds = emptyList())); runCurrent(); assertFalse(timer.waiting)
        timer.update(plan.copy(candidateIds = listOf("a"))); runCurrent(); assertFalse(timer.waiting); timer.close()
    }
    @Test fun closePreventsLateCallbackAndCannotRearm() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(59_999); timer.close(); timer.reset(); timer.update(plan)
        advanceTimeBy(1_000_000); runCurrent(); assertEquals(0, calls); assertFalse(timer.waiting)
    }
    @Test fun saveFailureRetriesOnlyAtNextFullInterval() = runTest {
        var errors = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { throw java.io.IOException("Injected") }, { errors++ })
        timer.update(plan); runCurrent(); advanceTimeBy(60_000); runCurrent(); assertEquals(1, errors)
        advanceTimeBy(59_999); runCurrent(); assertEquals(1, errors)
        advanceTimeBy(1); runCurrent(); assertEquals(2, errors); timer.close()
    }
    @Test fun pauseCancelsDelayAndResumesRemainingTimeWithoutCatchup() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(20_000)
        timer.update(plan, false); runCurrent(); assertFalse(timer.waiting); assertEquals(40_000L, timer.remainingMillis)
        advanceTimeBy(900_000); runCurrent(); assertEquals(0, calls)
        timer.update(plan, true); runCurrent(); advanceTimeBy(39_999); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(1); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun manualResetWhileExpandedResumesFullIntervalAfterCollapse() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(50_000); timer.update(plan, false); timer.reset()
        advanceTimeBy(500_000); runCurrent(); assertEquals(60_000L, timer.remainingMillis)
        timer.update(plan); runCurrent(); advanceTimeBy(59_999); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(1); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun multiplePauseSourcesMustAllClear() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        var state = RotationEnvironment(serviceReady = true)
        timer.update(plan, state.allows(true)); runCurrent(); advanceTimeBy(30_000)
        state = state.copy(screenOn = false, powerSave = true); timer.update(plan, state.allows(true))
        advanceTimeBy(300_000); state = state.copy(screenOn = true); timer.update(plan, state.allows(true))
        assertFalse(timer.waiting); assertEquals(30_000L, timer.remainingMillis)
        state = state.copy(powerSave = false); timer.update(plan, state.allows(true)); runCurrent()
        advanceTimeBy(30_000); runCurrent(); assertEquals(1, calls); timer.close()
    }
    @Test fun pauseImmediatelyBeforeDeadlineCannotFireLateCancelledJob() = runTest {
        var calls = 0; val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        timer.update(plan); runCurrent(); advanceTimeBy(59_999); timer.update(plan, false)
        advanceTimeBy(1_000_000); runCurrent(); assertEquals(0, calls); timer.close()
    }
    @Test fun closingDuringCallbackDoesNotRearm() = runTest {
        var calls = 0; lateinit var timer: RotationTimer
        timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++; timer.close() })
        timer.update(plan); runCurrent(); advanceTimeBy(60_000); runCurrent()
        advanceTimeBy(1_000_000); runCurrent(); assertEquals(1, calls); assertFalse(timer.waiting)
    }
    @Test fun enablingBatteryModeInSaverPreservesRemainder() = runTest {
        val state = RotationEnvironment(serviceReady = true, powerSave = true)
        val timer = RotationTimer(backgroundScope, { testScheduler.currentTime }, { fail("Saver paused") })
        timer.update(plan, state.allows(false)); runCurrent(); advanceTimeBy(10_000)
        timer.update(plan, state.allows(true)); runCurrent(); advanceTimeBy(10_000_000)
        assertEquals(50_000L, timer.remainingMillis); assertFalse(timer.waiting); timer.close()
    }

    @Test fun processRecreationStartsFreshIntervalWithoutCatchup() = runTest {
        var calls = 0; val old = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        old.update(plan); runCurrent(); advanceTimeBy(50_000); old.close()
        advanceTimeBy(3_000_000)
        val restored = RotationTimer(backgroundScope, { testScheduler.currentTime }, { calls++ })
        restored.update(plan); runCurrent(); advanceTimeBy(59_999); runCurrent(); assertEquals(0, calls)
        advanceTimeBy(1); runCurrent(); assertEquals(1, calls); restored.close()
    }

}
