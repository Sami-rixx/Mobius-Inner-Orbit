package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Paint
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.content.Origin
import kotlin.math.min

/** Native Views. Active editor widgets are retained during Flow updates so typing/focus never reset. */
internal class WorkshopScreen(private val activity: Activity, private val store: WorkshopStore,
    onEnable: () -> Unit, onDisable: () -> Unit,
    private val onFixOverlay: () -> Unit, private val onFixNotifications: () -> Unit) {
    private val root = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(16), dp(24), 0); setBackgroundColor(WorkshopBrand.BLUE) }
    private val status = TextView(activity).apply { textSize = 14f }
    private val feedback = TextView(activity).apply { textSize = 14f; accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
    private val enable = Button(activity).apply { setText(R.string.enable_island); setOnClickListener { onEnable() } }
    private val disable = Button(activity).apply { setText(R.string.disable_island); setOnClickListener { onDisable() } }
    private val body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    private val back = Button(activity).apply { text = "Back"; setOnClickListener { requestBack() } }
    private var lastRoute: WorkshopRoute? = null
    private var editorViews = false
    private var behaviourControls: BehaviourControls? = null
    private var appearanceControls: AppearanceControls? = null
    private var permissionText: TextView? = null
    private var permissionSummary = "Checking permissions…"
    fun permissions(overlay: Boolean, notifications: Boolean) {
        permissionSummary = "Overlay: ${if (overlay) "Allowed" else "Not allowed"}\nNotifications: ${if (notifications) "Allowed" else "Not allowed / blocked"}"
        permissionText?.text = permissionSummary
    }
    private val formViews = mutableListOf<View>()

    init {
        root.addView(TextView(activity).apply { text = "Inner Orbit · Workshop"; textSize = 22f; setTextColor(WorkshopBrand.GOLD) })
        root.addView(status)
        val controls = LinearLayout(activity)
        controls.addView(enable, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        controls.addView(disable, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(controls); root.addView(feedback); root.addView(back)
        root.addView(ScrollView(activity).apply { isFillViewport = true; addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        status.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        WorkshopBrand.apply(root)
        activity.setContentView(root)
    }
    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()
    fun runtimeStatus(message: String, running: Boolean, starting: Boolean) {
        status.text = message; enable.isEnabled = !running && !starting; disable.isEnabled = running || starting
    }
    fun message(value: String) { feedback.text = value }
    fun requestBack() {
        val state = store.state.value
        if (state.busy) return
        if (state.dirty) confirm("Discard unsaved changes?", "Your saved content will not change.") { store.back() }
        else store.back()
    }
    private fun confirm(title: String, message: String, action: () -> Unit) {
        val dialog = AlertDialog.Builder(activity).setTitle(title).setMessage(message)
            .setPositiveButton("Confirm") { _, _ -> action() }.setNegativeButton(android.R.string.cancel, null).show()
        dialog.window?.let { window ->
            window.setBackgroundDrawable(android.graphics.drawable.GradientDrawable().apply {
                setColor(WorkshopBrand.BLUE); cornerRadius = dp(16).toFloat()
            })
            WorkshopBrand.apply(window.decorView)
        }
    }
    private fun label(text: String, size: Float = 16f) = TextView(activity).apply {
        this.text = text; textSize = size; setPadding(0, dp(8), 0, dp(8)); body.addView(this)
    }
    private fun button(text: String, action: () -> Unit): Button = Button(activity).apply {
        this.text = text; isEnabled = !store.state.value.busy; setOnClickListener { action() }; body.addView(this); formViews.add(this)
    }
    private fun field(title: String, value: String, limit: Int, multiline: Boolean = false, changed: (String) -> Unit): EditText {
        val heading = label(title)
        return EditText(activity).apply {
            id = View.generateViewId(); heading.labelFor = id; isSaveEnabled = false
            inputType = InputType.TYPE_CLASS_TEXT or if (multiline) InputType.TYPE_TEXT_FLAG_MULTI_LINE else InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            if (!multiline) setSingleLine(true)
            filters = arrayOf(InputFilter.LengthFilter(limit)); setText(value)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s?.toString() ?: "") }
                override fun afterTextChanged(s: Editable?) = Unit
            })
            body.addView(this); formViews.add(this)
        }
    }
    fun render(state: WorkshopState) {
        back.visibility = if (state.route.page == WorkshopPage.HOME) View.GONE else View.VISIBLE
        back.isEnabled = !state.busy
        feedback.text = state.error ?: if (state.busy) "Saving…" else state.settings.recoveryReason?.guidance ?: ""
        if (state.route.page == WorkshopPage.SETTINGS && lastRoute == state.route && appearanceControls != null) {
            appearanceControls?.render(state.settings.appearance); behaviourControls?.render(state); return
        }
        if (editorViews && lastRoute == state.route && state.loaded) {
            formViews.forEach { it.isEnabled = !state.busy }; return
        }
        body.removeAllViews(); behaviourControls = null; appearanceControls = null; permissionText = null; formViews.clear(); editorViews = false; lastRoute = state.route
        if (!state.loaded) { label("Loading local thoughts…"); WorkshopBrand.apply(body); return }
        when (state.route.page) {
            WorkshopPage.HOME -> {
                button("Settings") { store.navigate(WorkshopRoute(WorkshopPage.SETTINGS)) }
                label("Your orbit", 20f)
                label("${state.selection.collection?.name ?: "No active collection"}\n${state.selection.affirmation?.shortText ?: "No matching thoughts"}")
                label(if (state.settings.favouritesOnly) "Island filter: favourites only" else "Island filter: all thoughts", 14f)
                button(if (state.settings.favouritesOnly) "Show all on island" else "Only favourites on island") { store.filterFavourites(!state.settings.favouritesOnly) }
                button("Favourites · ${state.document.affirmations.count { it.isFavourite }}") { store.navigate(WorkshopRoute(WorkshopPage.FAVOURITES)) }
                button("New collection") { store.editCollection() }
                label("Collections", 20f)
                state.collections.forEach { collection ->
                    val count = state.document.affirmations.count { it.collectionId == collection.id }
                    val origin = if (collection.origin == Origin.BUILT_IN) "Built-in" else "Your collection"
                    button("${collection.name} · $origin · $count") { store.navigate(WorkshopRoute(WorkshopPage.COLLECTION, collection.id)) }
                }
            }
            WorkshopPage.COLLECTION, WorkshopPage.FAVOURITES -> {
                val collection = state.collections.find { it.id == state.route.collectionId }
                label(if (state.route.page == WorkshopPage.FAVOURITES) "All favourites" else collection?.name ?: "Collection", 20f)
                if (collection != null) button(if (state.selection.collection?.id == collection.id) "Active island collection" else "Use collection on island") { store.activateCollection(collection.id) }
                if (collection?.origin == Origin.USER) {
                    button("Rename collection") { store.editCollection(collection.id) }
                    button("Delete collection") { confirm("Delete ${collection.name}?", "All thoughts in this collection, including favourites, will be permanently removed.") { store.deleteCollection(collection.id) } }
                } else if (collection != null) label("Built-in collection · cannot be renamed or deleted", 14f)
                button("Add thought") { store.edit(collectionId = collection?.id) }
                if (state.rows.isEmpty()) label("No thoughts here yet.")
                state.rows.forEach { row ->
                    label(row.shortText, 18f); label(row.text)
                    if (state.route.page == WorkshopPage.FAVOURITES) label(state.collections.find { it.id == row.collectionId }?.name ?: "")
                    row.attribution?.let { label(it, 14f) }; row.personalNote?.let { label(it, 14f) }
                    button(if (state.selection.affirmation?.id == row.id) "Showing on island" else "Show on island") { store.showOnIsland(row.id) }
                    button("Edit thought") { store.edit(row.id) }.contentDescription = "Edit thought: ${row.shortText}"
                    button(if (row.isFavourite) "Remove favourite" else "Favourite") { store.toggleFavourite(row.id) }.contentDescription = "${if (row.isFavourite) "Remove favourite" else "Favourite"}: ${row.shortText}"
                    button("Delete thought") { confirm("Delete thought?", "This removes the saved thought. Cancelling keeps it unchanged.") { store.deleteThought(row.id) } }.contentDescription = "Delete thought: ${row.shortText}"
                }
            }
            WorkshopPage.SETTINGS -> {
                label("Settings", 22f)
                label("Permission Status", 20f)
                permissionText = label(permissionSummary)
                button("Manage overlay permission") { onFixOverlay() }
                button("Manage notification permission") { onFixNotifications() }
                label("Notification denial does not block the foreground service. Its notification may be absent from the drawer; Android still exposes the active service in system interfaces.", 14f)
                appearanceControls = AppearanceControls(activity, body, store).also { it.render(state.settings.appearance) }
                behaviourControls = BehaviourControls(activity, body, store).also { it.render(state) }
                label("Private by design · offline · no analytics or app inspection", 14f)
            }
            WorkshopPage.COLLECTION_FORM -> {
                editorViews = true
                label(if (state.route.collectionId == null) "New collection" else "Rename collection", 20f)
                field("Collection name", state.collectionName, 80) { store.updateCollectionName(it) }
                button("Save collection") { store.saveCollection() }
            }
            WorkshopPage.EDITOR -> {
                editorViews = true
                val draft = state.draft ?: return
                label(if (state.route.affirmationId == null) "New thought" else "Edit thought", 20f)
                field("Full affirmation", draft.text, 4000, true) { store.state.value.draft?.let { current -> store.updateDraft(current.copy(text = it)) } }
                val preview = field("Short preview · keep it tiny", draft.shortText, 80) { store.state.value.draft?.let { current -> store.updateDraft(current.copy(shortText = it)) } }
                label("One authored line that fits the pill; no automatic ellipsis.", 14f)
                field("Personal note (optional)", draft.personalNote, 2000, true) { store.state.value.draft?.let { current -> store.updateDraft(current.copy(personalNote = it)) } }
                field("Attribution (optional)", draft.attribution, 200) { store.state.value.draft?.let { current -> store.updateDraft(current.copy(attribution = it)) } }
                val heading = label("Collection")
                val choices = state.collections
                val spinner = Spinner(activity).apply {
                    id = View.generateViewId(); heading.labelFor = id
                    adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, choices.map { it.name })
                    setSelection(choices.indexOfFirst { it.id == draft.collectionId }.coerceAtLeast(0))
                    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                            val chosen = choices.getOrNull(position)?.id ?: return
                            store.state.value.draft?.let { store.updateDraft(it.copy(collectionId = chosen)) }
                        }
                    }
                }
                spinner.contentDescription = "Thought collection"
                body.addView(spinner); formViews.add(spinner)
                label("Saving shows this thought on the island immediately (and clears the favourites-only filter).", 14f)
                button("Save thought") {
                    val current = store.state.value.draft ?: return@button
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = com.mobiusmuse.innerorbit.overlay.IslandTypography.typeface(activity)
                        textSize = 13 * activity.resources.displayMetrics.scaledDensity
                    }
                    val available = min(dp(240), activity.resources.displayMetrics.widthPixels - dp(16)) - dp(24)
                    if (paint.measureText(current.shortText.trim()) > available) {
                        preview.error = "Shorten the preview to fit the tiny pill."; preview.requestFocus()
                    } else store.saveDraft()
                }
            }
        }
        WorkshopBrand.apply(body)
        formViews.forEach { it.isEnabled = !state.busy }
    }
}
