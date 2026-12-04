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
}
