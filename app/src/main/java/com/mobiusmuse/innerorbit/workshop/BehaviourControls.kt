package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import com.mobiusmuse.innerorbit.settings.BehaviourSetting

internal class BehaviourControls(activity: Activity, parent: LinearLayout, private val store: WorkshopStore) {
    private var rendering = false
    private val rotation: RotationControls
    private val switches = mutableMapOf<BehaviourSetting, Switch>()
    private val reset = Button(activity).apply { text = "Reset position · top-right"; setOnClickListener { store.resetPosition() } }
    init {
        parent.addView(TextView(activity).apply { text = "Behaviour"; textSize = 20f })
        listOf(BehaviourSetting.HAPTICS to "Interaction haptics (respects Android system settings)",
            BehaviourSetting.BATTERY_CONSCIOUS to "Battery Conscious Mode (pause rotation in Battery Saver)",
            BehaviourSetting.HIDE_IN_LANDSCAPE to "Hide island in landscape",
            BehaviourSetting.AUTOMATIC_ROTATION to "Automatic rotation (Sequential / Shuffle below)").forEach { (setting, title) ->
            val toggle = Switch(activity).apply {
                text = title; setPadding(0, 12, 0, 12)
                setOnCheckedChangeListener { _, enabled -> if (!rendering) store.setBehaviour(setting, enabled) }
            }
            switches[setting] = toggle; parent.addView(toggle)
        }
        rotation = RotationControls(activity, parent, store)
        parent.addView(reset)
        parent.addView(TextView(activity).apply { text = "Reset works while enabled, hidden or disabled. It preserves your appearance and content. Automatic rotation is opt-in; Manual mode keeps the current thought. An explicitly enabled island may restore after system kill/reboot; Disable prevents recovery. Android/OEM restrictions apply." })
    }
    fun render(state: WorkshopState) {
        rendering = true
        rotation.render(state)
        switches.forEach { (setting, view) -> view.isChecked = state.settings.behaviour.value(setting); view.isEnabled = !state.busy }
        reset.isEnabled = !state.busy
        rendering = false
    }
}
