package com.mobiusmuse.innerorbit.settings

internal enum class AppearanceSetting(val minimum: Float, val maximum: Float) {
    OPACITY(0.20f, 1f), SIZE(0.85f, 1.25f), FONT(0.85f, 1.20f);
    fun bounded(value: Float): Float = if (value.isFinite()) value.coerceIn(minimum, maximum) else 1f
}

/** Untrusted persisted floats are normalized both at the storage and drawing boundaries. */
internal data class IslandAppearance(val opacity: Float = 1f, val sizeScale: Float = 1f, val fontScale: Float = 1f) {
    fun safe() = IslandAppearance(AppearanceSetting.OPACITY.bounded(opacity),
        AppearanceSetting.SIZE.bounded(sizeScale), AppearanceSetting.FONT.bounded(fontScale))
    fun value(setting: AppearanceSetting) = when (setting) {
        AppearanceSetting.OPACITY -> opacity; AppearanceSetting.SIZE -> sizeScale; AppearanceSetting.FONT -> fontScale
    }
    fun changed(setting: AppearanceSetting, value: Float): IslandAppearance = when (setting) {
        AppearanceSetting.OPACITY -> copy(opacity = setting.bounded(value))
        AppearanceSetting.SIZE -> copy(sizeScale = setting.bounded(value))
        AppearanceSetting.FONT -> copy(fontScale = setting.bounded(value))
    }.safe()
}
