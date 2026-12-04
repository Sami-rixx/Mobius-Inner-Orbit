package com.mobiusmuse.innerorbit.rotation

internal enum class RotationMode { MANUAL, SEQUENTIAL, SHUFFLE }
internal data class RotationSettings(val mode: RotationMode = RotationMode.MANUAL, val intervalMinutes: Int = 25) {
    val intervalMillis get() = intervalMinutes.coerceIn(1, 1440) * 60_000L
    companion object {
        fun interval(value: Int) = value.coerceIn(1, 1440)
        fun decodeMode(value: String?, enabled: Boolean): RotationMode = if (!enabled) RotationMode.MANUAL else
            RotationMode.entries.find { it.name == value && it != RotationMode.MANUAL } ?: RotationMode.SEQUENTIAL
    }
}
