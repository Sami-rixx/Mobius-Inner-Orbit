package com.mobiusmuse.innerorbit.overlay

import com.mobiusmuse.innerorbit.settings.AppearanceSetting
import kotlin.math.max
import kotlin.math.pow

/** Shared colour/contrast contract, independent of Android drawing and external pixels. */
internal object GlassPalette {
    const val TOP = 0xFF14346F.toInt()
    const val BASE = 0xFF0A2463.toInt()
    const val BOTTOM = 0xFF071A4D.toInt()
    const val INK = 0xFFFFFFFF.toInt()
    const val READING_OPACITY = .80f
    fun opacity(value: Float) = AppearanceSetting.OPACITY.bounded(value)
    // Additional localized substrate, not a clamp on the user's whole-surface opacity.
    fun readingVeil(value: Float): Float {
        val alpha = opacity(value)
        return if (alpha >= READING_OPACITY) 0f else (READING_OPACITY - alpha) / (1f - alpha)
    }
    fun over(foreground: Int, alpha: Float, background: Int): Int {
        val a = alpha.coerceIn(0f, 1f)
        fun channel(shift: Int) = (((foreground ushr shift and 255) * a + (background ushr shift and 255) * (1f - a)) + .5f).toInt()
        return (255 shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }
    fun luminance(color: Int): Double {
        fun channel(shift: Int): Double {
            val value = (color ushr shift and 255) / 255.0
            return if (value <= .04045) value / 12.92 else ((value + .055) / 1.055).pow(2.4)
        }
        return .2126 * channel(16) + .7152 * channel(8) + .0722 * channel(0)
    }
    fun whiteContrast(background: Int) = 1.05 / (luminance(background) + .05)
    fun conservativeReadingColor(underlay: Int, value: Float): Int {
        val a = opacity(value)
        var color = over(TOP, a, underlay)
        color = over(INK, .055f * a, color) // Conservative maximum bloom+specular, even where they do not overlap.
        return over(BOTTOM, readingVeil(a), color)
    }
}
