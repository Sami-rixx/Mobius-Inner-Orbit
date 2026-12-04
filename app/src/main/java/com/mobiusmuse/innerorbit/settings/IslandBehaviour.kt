package com.mobiusmuse.innerorbit.settings

internal enum class BehaviourSetting { HAPTICS, BATTERY_CONSCIOUS, HIDE_IN_LANDSCAPE, AUTOMATIC_ROTATION }
internal data class IslandBehaviour(val hapticsEnabled: Boolean = false, val batteryConsciousMode: Boolean = false,
    val hideInLandscape: Boolean = false, val automaticRotationEnabled: Boolean = false) {
    fun value(setting: BehaviourSetting) = when (setting) {
        BehaviourSetting.HAPTICS -> hapticsEnabled
        BehaviourSetting.BATTERY_CONSCIOUS -> batteryConsciousMode
        BehaviourSetting.HIDE_IN_LANDSCAPE -> hideInLandscape
        BehaviourSetting.AUTOMATIC_ROTATION -> automaticRotationEnabled
    }
    fun changed(setting: BehaviourSetting, enabled: Boolean) = when (setting) {
        BehaviourSetting.HAPTICS -> copy(hapticsEnabled = enabled)
        BehaviourSetting.BATTERY_CONSCIOUS -> copy(batteryConsciousMode = enabled)
        BehaviourSetting.HIDE_IN_LANDSCAPE -> copy(hideInLandscape = enabled)
        BehaviourSetting.AUTOMATIC_ROTATION -> copy(automaticRotationEnabled = enabled)
    }
    fun hidden(landscape: Boolean) = hideInLandscape && landscape
}

/** Durable reset intent also invalidates old positions when the service is off. No replay timer. */
internal object PositionResetRevision {
    fun next(value: Long): Long {
        require(value >= 0 && value < Long.MAX_VALUE) { "Position reset counter is invalid." }
        return value + 1
    }
    fun matches(saved: Long, requested: Long) = saved >= 0 && requested >= 0 && saved == requested
}
