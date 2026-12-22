package com.mobiusmuse.innerorbit.workshop

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.mobiusmuse.innerorbit.overlay.IslandTypography

/** Shared native presentation only: no event listeners, new screens, or state ownership. */
internal object WorkshopBrand {
    const val BLUE = 0xFF0A2463.toInt()
    const val INK = 0xFFF7F5EE.toInt()
    const val GOLD = 0xFFE8CE91.toInt()
    const val MUTED = 0xFFC5D0E7.toInt()
    private const val SURFACE = 0xFF102D64.toInt()
    private val textColors get() = ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(MUTED, INK))
    private fun dp(view: View, value: Int) = (view.resources.displayMetrics.density * value).toInt()
    private fun panel(view: View, fill: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(view, 12).toFloat()
        setStroke(dp(view, 1).coerceAtLeast(1), GOLD)
    }
    fun dialog(dialog: android.app.AlertDialog) {
        dialog.window?.let { window ->
            window.setBackgroundDrawable(GradientDrawable().apply {
                setColor(BLUE); cornerRadius = dp(window.decorView, 16).toFloat()
            })
            apply(window.decorView)
        }
    }
    fun apply(view: View) {
        when (view) {
            is Button -> {
                view.isAllCaps = false; view.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                view.setTextColor(textColors); view.textSize = 15f
                view.minHeight = dp(view, 48); view.minimumHeight = dp(view, 48)
                view.setPadding(dp(view, 16), dp(view, 10), dp(view, 16), dp(view, 10))
                view.backgroundTintList = null; view.stateListAnimator = null; view.elevation = 0f
                view.background = RippleDrawable(ColorStateList.valueOf(0x33E8CE91), panel(view, SURFACE), panel(view, Color.WHITE))
            }
            is EditText -> {
                view.setTextColor(INK); view.setHintTextColor(MUTED); view.typeface = Typeface.SANS_SERIF
                view.textSize = 16f; view.minimumHeight = dp(view, 48)
                view.backgroundTintList = ColorStateList.valueOf(GOLD)
                view.setPadding(dp(view, 12), dp(view, 12), dp(view, 12), dp(view, 12))
            }
            is Switch -> {
                view.setTextColor(INK); view.textSize = 16f; view.typeface = Typeface.SANS_SERIF
                view.minimumHeight = dp(view, 48); view.setPadding(0, dp(view, 12), 0, dp(view, 12))
                val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
                view.thumbTintList = ColorStateList(states, intArrayOf(GOLD, MUTED))
                view.trackTintList = ColorStateList(states, intArrayOf(0xFF60759F.toInt(), 0xFF435478.toInt()))
            }
            is TextView -> {
                val heading = view.textSize / view.resources.displayMetrics.scaledDensity >= 18f
                view.setTextColor(if (heading) GOLD else INK)
                view.typeface = if (heading) IslandTypography.typeface(view.context) else Typeface.SANS_SERIF
                view.isAccessibilityHeading = heading
                view.setLineSpacing(dp(view, 3).toFloat(), 1f)
                view.setPadding(0, dp(view, if (heading) 20 else 8), 0, dp(view, 10))
            }
            is SeekBar -> {
                view.minimumHeight = dp(view, 48)
                view.thumbTintList = ColorStateList.valueOf(GOLD); view.progressTintList = ColorStateList.valueOf(GOLD)
            }
            is Spinner -> view.minimumHeight = dp(view, 48)
        }
        // Parent spacing is assigned once per pass, never accumulated across Flow emissions.
        (view.layoutParams as? LinearLayout.LayoutParams)?.let {
            it.bottomMargin = dp(view, 8)
            if (view is Button && it.width == 0) { it.marginStart = dp(view, 3); it.marginEnd = dp(view, 3) }
            view.layoutParams = it
        }
        if (view is ViewGroup && view !is Spinner) for (i in 0 until view.childCount) apply(view.getChildAt(i))
    }
}
