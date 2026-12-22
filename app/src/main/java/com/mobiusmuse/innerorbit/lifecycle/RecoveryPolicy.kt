package com.mobiusmuse.innerorbit.lifecycle

internal enum class RecoveryReason(val guidance: String) {
    PERMISSION_REQUIRED("Overlay permission is missing. Restore it in Settings, then explicitly Enable the island."),
    BACKGROUND_START_BLOCKED("Android blocked background recovery. Open Workshop and tap Enable. Review Android/OEM battery restrictions if this repeats."),
    MANUAL_ENABLE_REQUIRED("Automatic recovery was deferred on this Android version. Open Workshop and tap Enable."),
    SERVICE_ERROR("The island stopped safely after a local error. Open Workshop and tap Enable to retry; do not clear app data.")
}
internal object RecoveryPolicy {
    enum class BootAction { SKIP_DISABLED, PERMISSION_REQUIRED, DEFER_RESTRICTED, DEFER_PLATFORM, START }
    fun boot(enabled: Boolean, overlayAllowed: Boolean, sdk: Int, backgroundRestricted: Boolean): BootAction = when {
        !enabled -> BootAction.SKIP_DISABLED
        !overlayAllowed -> BootAction.PERMISSION_REQUIRED
        backgroundRestricted -> BootAction.DEFER_RESTRICTED
        sdk >= 35 -> BootAction.DEFER_PLATFORM // Conservative until modern FGS type/boot policy is reviewed for this target33 prototype.
        else -> BootAction.START // BOOT_COMPLETED exemption; Android/OEM may still reject the actual request.
    }
    fun shouldRestore(enabled: Boolean, overlayAllowed: Boolean) = enabled && overlayAllowed
}
