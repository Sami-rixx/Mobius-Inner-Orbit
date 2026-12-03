package com.mobiusmuse.innerorbit.overlay

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Tests process-local bookkeeping, not Android Service/WindowManager behavior. */
class OverlayRuntimeTest {
    private val registered = mutableListOf<() -> Unit>()

    @Before fun reset() { OverlayRuntime.publish(OverlayRuntime.Phase.OFF) }

    @After fun cleanup() {
        registered.forEach { OverlayRuntime.removeObserver(it) }
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
    }

    @Test fun startRequestIsNotReportedAsRunning() {
        OverlayRuntime.publish(OverlayRuntime.Phase.STARTING)
        assertEquals(OverlayRuntime.Phase.STARTING, OverlayRuntime.phase)
        OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        assertEquals(OverlayRuntime.Phase.ON, OverlayRuntime.phase)
    }

    @Test fun failedStartIsOffAndReasonCanBeClearedOnRetry() {
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF, "permission missing")
        assertEquals(OverlayRuntime.Phase.OFF, OverlayRuntime.phase)
        assertEquals("permission missing", OverlayRuntime.error)
        OverlayRuntime.publish(OverlayRuntime.Phase.STARTING)
        assertNull(OverlayRuntime.error)
    }

    @Test fun repeatedObservationDoesNotDuplicateUiCallbacks() {
        var calls = 0
        val observer = observe { calls++ }
        OverlayRuntime.observe(observer)
        OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        assertEquals(1, calls)
    }

    @Test fun stoppedActivityObserverIsNotCalled() {
        var calls = 0
        val observer = observe { calls++ }
        OverlayRuntime.removeObserver(observer)
        OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        assertEquals(0, calls)
    }

    @Test fun observerCanUnsubscribeDuringCallback() {
        var calls = 0
        lateinit var observer: () -> Unit
        observer = observe { calls++; OverlayRuntime.removeObserver(observer) }
        OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
        assertEquals(1, calls)
    }

    @Test fun disableStateIsNotPersistedAsEnabled() {
        OverlayRuntime.publish(OverlayRuntime.Phase.ON)
        OverlayRuntime.publish(OverlayRuntime.Phase.OFF)
        assertEquals(OverlayRuntime.Phase.OFF, OverlayRuntime.phase)
        assertNull(OverlayRuntime.error)
    }

    private fun observe(callback: () -> Unit): () -> Unit {
        registered.add(callback)
        OverlayRuntime.observe(callback)
        return callback
    }
}
