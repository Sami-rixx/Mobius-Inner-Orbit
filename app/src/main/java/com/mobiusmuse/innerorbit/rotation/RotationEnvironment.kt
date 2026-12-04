package com.mobiusmuse.innerorbit.rotation

/** Event-driven gates, not screen/battery polling. Presentation includes transition frames. */
internal data class RotationEnvironment(val serviceReady: Boolean = false, val screenOn: Boolean = true,
    val presentationBlocked: Boolean = false, val interacting: Boolean = false,
    val powerSave: Boolean = false, val hidden: Boolean = false) {
    fun allows(batteryConscious: Boolean) = serviceReady && screenOn && !presentationBlocked && !interacting && !hidden &&
        !(batteryConscious && powerSave)
}
