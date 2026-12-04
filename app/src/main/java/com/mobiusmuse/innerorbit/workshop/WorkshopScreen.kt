package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.content.Origin

/** Native-Views rendering only. Repository operations/state never live in widgets. */
internal class WorkshopScreen(private val activity: Activity, private val store: WorkshopStore,
    onEnable: () -> Unit, onDisable: () -> Unit) {
    private val root = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), 0) }
    private val status = TextView(activity).apply { textSize = 14f }
    private val feedback = TextView(activity).apply { textSize = 14f; accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
    private val enable = Button(activity).apply { setText(R.string.enable_island); setOnClickListener { onEnable() } }
    private val disable = Button(activity).apply { setText(R.string.disable_island); setOnClickListener { onDisable() } }
    private val body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private val back = Button(activity).apply { text = "Back to home"; setOnClickListener { store.back() } }

    init {
        root.addView(TextView(activity).apply { text = "Inner Orbit · Workshop"; textSize = 22f; setTextColor(activity.getColor(R.color.deep_muse_blue)) })
        root.addView(status)
        val controls = LinearLayout(activity)
        controls.addView(enable, LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(disable, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(controls)
        root.addView(feedback)
        root.addView(back)
        root.addView(ScrollView(activity).apply { isFillViewport = true; addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        activity.setContentView(root)
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()
    fun runtimeStatus(message: String, running: Boolean, starting: Boolean) {
        status.text = message
        enable.isEnabled = !running && !starting
        disable.isEnabled = running || starting
    }
    fun message(value: String) { feedback.text = value }
    private fun label(text: String, size: Float = 16f) {
        body.addView(TextView(activity).apply { this.text = text; textSize = size; setPadding(0, dp(8), 0, dp(8)) })
    }
    private fun button(text: String, action: () -> Unit) {
        body.addView(Button(activity).apply { this.text = text; setOnClickListener { action() } })
    }

    fun render(state: WorkshopState) {
        body.removeAllViews()
        back.visibility = if (state.route.page == WorkshopPage.HOME) View.GONE else View.VISIBLE
        if (state.error != null) feedback.text = state.error
        if (!state.loaded) { label("Loading local thoughts…"); return }
        when (state.route.page) {
            WorkshopPage.HOME -> {
                label("Your orbit", 20f)
                label("${state.selection.collection?.name ?: "No active collection"}\n${state.selection.affirmation?.shortText ?: "No matching thoughts"}")
                button("Favourites · ${state.document.affirmations.count { it.isFavourite }}") { store.navigate(WorkshopRoute(WorkshopPage.FAVOURITES)) }
                label("Collections", 20f)
                state.collections.forEach { collection ->
                    val count = state.document.affirmations.count { it.collectionId == collection.id }
                    val origin = if (collection.origin == Origin.BUILT_IN) "Built-in" else "Your collection"
                    button("${collection.name} · $origin · $count") { store.navigate(WorkshopRoute(WorkshopPage.COLLECTION, collection.id)) }
                }
            }
            WorkshopPage.COLLECTION, WorkshopPage.FAVOURITES -> {
                label(if (state.route.page == WorkshopPage.FAVOURITES) "All favourites" else state.collections.find { it.id == state.route.collectionId }?.name ?: "Collection", 20f)
                if (state.rows.isEmpty()) label("No thoughts here yet.")
                state.rows.forEach { row ->
                    label(row.shortText, 18f)
                    label(row.text)
                    if (state.route.page == WorkshopPage.FAVOURITES) label(state.collections.find { it.id == row.collectionId }?.name ?: "")
                }
            }
        }
    }
}
