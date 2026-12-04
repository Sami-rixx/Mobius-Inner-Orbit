package com.mobiusmuse.innerorbit.lifecycle

import org.junit.Assert.*
import org.junit.Test

class RecoveryPolicyTest {
    @Test fun disabledNeverBootStartsEvenWithMissingPermission() { assertEquals(RecoveryPolicy.BootAction.SKIP_DISABLED, RecoveryPolicy.boot(false, false, 33, false)) }
    @Test fun previouslyEnabledAndroid13MayAttemptBootExemption() { assertEquals(RecoveryPolicy.BootAction.START, RecoveryPolicy.boot(true, true, 33, false)) }
    @Test fun missingOverlayPermissionIsExplainedInsteadOfStarted() { assertEquals(RecoveryPolicy.BootAction.PERMISSION_REQUIRED, RecoveryPolicy.boot(true, false, 33, false)) }
    @Test fun backgroundRestrictedDeviceDefersToExplicitEnable() { assertEquals(RecoveryPolicy.BootAction.DEFER_RESTRICTED, RecoveryPolicy.boot(true, true, 33, true)) }
    @Test fun unreviewedModernBootPolicyDefersConservatively() { assertEquals(RecoveryPolicy.BootAction.DEFER_PLATFORM, RecoveryPolicy.boot(true, true, 35, false)) }
    @Test fun supportedOlderVersionsMayAttemptBoot() {
        listOf(26, 28, 31, 34).forEach { assertEquals(RecoveryPolicy.BootAction.START, RecoveryPolicy.boot(true, true, it, false)) }
    }
    @Test fun stickyRestoreRequiresBothIntentAndPermission() {
        assertTrue(RecoveryPolicy.shouldRestore(true, true))
        assertFalse(RecoveryPolicy.shouldRestore(false, true)); assertFalse(RecoveryPolicy.shouldRestore(true, false))
        assertFalse(RecoveryPolicy.shouldRestore(false, false))
    }
    @Test fun everyRecoveryReasonHasExplicitUserGuidance() {
        RecoveryReason.entries.forEach { assertTrue(it.guidance.contains("Enable")); assertTrue(it.guidance.isNotBlank()) }
    }
}
