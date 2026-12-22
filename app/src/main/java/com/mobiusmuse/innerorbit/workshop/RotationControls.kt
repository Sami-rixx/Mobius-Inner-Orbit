package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.text.InputType
import android.widget.*
import com.mobiusmuse.innerorbit.rotation.RotationMode

internal class RotationControls(activity: Activity, parent: LinearLayout, private val store: WorkshopStore) {
    private var rendering = false
    private val mode = Spinner(activity)
    private val interval = EditText(activity).apply { inputType = InputType.TYPE_CLASS_NUMBER; setSingleLine(); hint = "Minutes (1–1440)"; contentDescription = hint }
    private val save = Button(activity).apply { text = "Apply interval"; setOnClickListener {
        val value = interval.text.toString().toIntOrNull()
        if (value == null || value !in 1..1440) interval.error = "Use 1–1440 minutes. Default 25."
        else { interval.clearFocus(); store.setRotationInterval(value) }
    } }
    init {
        parent.addView(TextView(activity).apply { text = "Rotation"; textSize = 20f })
        mode.adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, listOf("Manual", "Sequential", "Shuffle"))
        mode.contentDescription = "Rotation mode"
        mode.setSelection(store.state.value.settings.rotation.mode.ordinal, false)
        mode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val chosen = RotationMode.entries[position]
                if (!rendering && store.state.value.settings.rotation.mode != chosen) store.setRotationMode(chosen)
            }
        }
        parent.addView(mode); parent.addView(TextView(activity).apply { text = "Interval in minutes · default 25" })
        parent.addView(interval); parent.addView(save)
        parent.addView(TextView(activity).apply { text = "Previous/Next reset the interval. Automatic rotation uses only the active collection and favourites filter." })
    }
    fun render(state: WorkshopState) {
        rendering = true
        mode.setSelection(state.settings.rotation.mode.ordinal)
        if (!interval.hasFocus()) interval.setText(state.settings.rotation.intervalMinutes.toString())
        mode.isEnabled = !state.busy; save.isEnabled = !state.busy
        rendering = false
    }
}
