package com.mobiusmuse.innerorbit.lifecycle

import android.app.Application
import android.content.ComponentName
import android.content.ContextWrapper
import android.content.Intent
import com.mobiusmuse.innerorbit.workshop.MemorySettings
import com.mobiusmuse.innerorbit.overlay.OverlayRuntime
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class OverlayCommandsTest {
    private class Platform : ContextWrapper(RuntimeEnvironment.getApplication()) {
        val events = mutableListOf<String>()
        var failStart = false
        override fun startForegroundService(intent: Intent): ComponentName {
            if (failStart) throw IllegalStateException("blocked")
            events.add("start"); return ComponentName(packageName, "OverlayService")
        }
        override fun stopService(intent: Intent): Boolean { events.add("stop"); return true }
    }
    @Test fun hundredRapidCommandsFinishDisabledInSubmissionOrder() = runTest {
        ShadowSettings.setCanDrawOverlays(true)
        val settings = MemorySettings(); val platform = Platform()
        val commands = OverlayCommands(platform, settings, backgroundScope)
        repeat(50) { commands.enable(); commands.disable() }; runCurrent()
        assertFalse(settings.settings.value.islandEnabled)
        assertEquals(List(50) { listOf("start", "stop") }.flatten(), platform.events)
    }
    @Test fun rapidDisableThenEnableFinishesEnabledAndOneLastStart() = runTest {
        ShadowSettings.setCanDrawOverlays(true)
        val settings = MemorySettings(); val platform = Platform()
        val commands = OverlayCommands(platform, settings, backgroundScope)
        repeat(20) { commands.enable(); commands.disable() }; commands.enable(); runCurrent()
        assertTrue(settings.settings.value.islandEnabled); assertEquals("start", platform.events.last())
    }
    @Test fun failedDurableEnableNeverStartsService() = runTest {
        ShadowSettings.setCanDrawOverlays(true)
        val settings = object : MemorySettings() { override suspend fun setIslandEnabled(enabled: Boolean) { throw java.io.IOException("disk") } }
        val platform = Platform(); OverlayCommands(platform, settings, backgroundScope).enable(); runCurrent()
        assertTrue(platform.events.isEmpty())
    }
    @Test fun failedDurableDisableStillStopsAndReportsFailure() = runTest {
        val settings = object : MemorySettings() { override suspend fun setIslandEnabled(enabled: Boolean) { throw java.io.IOException("disk") } }
        val platform = Platform(); OverlayCommands(platform, settings, backgroundScope).disable(); runCurrent()
        assertEquals(listOf("stop"), platform.events); assertNotNull(OverlayRuntime.error)
    }
    @Test fun deniedOverlayNeverStartsAndBlockedStartDoesNotRetry() = runTest {
        ShadowSettings.setCanDrawOverlays(false)
        val settings = MemorySettings(); val platform = Platform(); val commands = OverlayCommands(platform, settings, backgroundScope)
        commands.enable(); runCurrent(); assertTrue(platform.events.isEmpty()); assertEquals(RecoveryReason.PERMISSION_REQUIRED, settings.settings.value.recoveryReason)
        ShadowSettings.setCanDrawOverlays(true); platform.failStart = true
        commands.enable(); runCurrent(); assertTrue(platform.events.isEmpty()); assertEquals(RecoveryReason.BACKGROUND_START_BLOCKED, settings.settings.value.recoveryReason)
    }
}
