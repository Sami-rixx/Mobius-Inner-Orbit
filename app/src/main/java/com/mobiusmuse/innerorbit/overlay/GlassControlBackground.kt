package com.mobiusmuse.innerorbit.overlay

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable

/** Only user-pressed native ripple; no idle shimmer, exterior shadow or extra touch region. */
internal object GlassControlBackground {
    fun create(density: Float, opacity: Float): RippleDrawable {
        val a = GlassPalette.opacity(opacity)
        val surface = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(
            Color.argb((68 * a).toInt(), 33, 60, 113), Color.argb((90 * a).toInt(), 7, 26, 77))).apply {
            cornerRadius = 6 * density
            setStroke(density.toInt().coerceAtLeast(1), Color.argb((36 * a).toInt(), 205, 222, 242))
        }
        val mask = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = 6 * density }
        return RippleDrawable(ColorStateList.valueOf(Color.argb(32, 230, 240, 255)), surface, mask)
    }
}
