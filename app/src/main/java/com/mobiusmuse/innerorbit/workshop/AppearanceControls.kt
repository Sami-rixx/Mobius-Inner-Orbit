package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.mobiusmuse.innerorbit.settings.AppearanceSetting
import com.mobiusmuse.innerorbit.settings.IslandAppearance
import kotlin.math.roundToInt

/** Keep active sliders stable across durable DataStore emissions; final thumb release is always saved. */
internal class AppearanceControls(activity: Activity, parent: LinearLayout, store: WorkshopStore) {
    private data class Slider(val setting: AppearanceSetting, val title: String, val label: TextView, val bar: SeekBar, var tracking: Boolean = false)
    private val sliders = mutableListOf<Slider>()
    init {
        parent.addView(TextView(activity).apply { text = "Appearance"; textSize = 20f })
        listOf(AppearanceSetting.OPACITY to "Background opacity", AppearanceSetting.SIZE to "Island size",
            AppearanceSetting.FONT to "Font size").forEach { (setting, title) ->
            val label = TextView(activity)
            val bar = SeekBar(activity).apply { max = 100; contentDescription = title }
            val slider = Slider(setting, title, label, bar); sliders.add(slider)
            parent.addView(label); parent.addView(bar)
            fun current() = setting.minimum + bar.progress / 100f * (setting.maximum - setting.minimum)
            fun show(value: Float) { label.text = "$title: ${(value * 100).roundToInt()}% (${(setting.minimum * 100).roundToInt()}–${(setting.maximum * 100).roundToInt()}%)" }
            bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    show(current()); if (fromUser) store.setAppearance(setting, current())
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) { slider.tracking = true }
                override fun onStopTrackingTouch(seekBar: SeekBar?) { slider.tracking = false; store.setAppearance(setting, current()) }
            })
        }
        parent.addView(TextView(activity).apply { text = "Applied live. Text stays opaque; font fit is bounded to the pill and safe screen area." })
    }
    fun render(appearance: IslandAppearance) {
        sliders.forEach { slider -> if (!slider.tracking) {
            val value = appearance.safe().value(slider.setting)
            slider.label.text = "${slider.title}: ${(value * 100).roundToInt()}%"
            slider.bar.progress = ((value - slider.setting.minimum) / (slider.setting.maximum - slider.setting.minimum) * 100).roundToInt()
        } }
    }
}
