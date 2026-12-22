package com.mobiusmuse.innerorbit.workshop

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.content.*
import com.mobiusmuse.innerorbit.overlay.GlassPalette
import com.mobiusmuse.innerorbit.overlay.IslandContent
import com.mobiusmuse.innerorbit.overlay.IslandView
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "mdpi", application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WorkshopVisualTest {
    @get:Rule val temporary = TemporaryFolder()
    private fun children(v: View): List<View> = listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { children(v.getChildAt(it)) } else emptyList()
    private fun scene(route: WorkshopRoute = WorkshopRoute(), check: (Activity, WorkshopScreen, WorkshopStore, View) -> Unit) = runBlocking {
        val controller = Robolectric.buildActivity(Activity::class.java)
        val activity = controller.get(); activity.setTheme(R.style.Theme_InnerOrbit); controller.setup()
        val store = WorkshopStore(JsonAffirmationRepository(AtomicContentFile(File(temporary.root, "${System.nanoTime()}.json")), seed = { SevenChakras.seed(100) }),
            MemorySettings(), CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), initialRoute = route)
        try {
            withTimeout(5000) { store.state.first { it.loaded } }
            val screen = WorkshopScreen(activity, store, {}, {}, {}, {})
            screen.render(store.state.value)
            val root = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
            root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY)); root.layout(0, 0, 400, 900)
            check(activity, screen, store, root)
        } finally { store.close(); controller.pause().stop().destroy() }
    }
    @Test fun brandedHomeHasSerifHeadingAnd48dpControls() = scene { activity, _, _, root ->
        val views = children(root)
        val heading = views.filterIsInstance<TextView>().first { it.text == "Inner Orbit · Workshop" }
        assertEquals(WorkshopBrand.GOLD, heading.currentTextColor); assertTrue(heading.isAccessibilityHeading)
        assertEquals(activity.resources.getFont(R.font.source_serif_4_smtext), heading.typeface)
        views.filterIsInstance<Button>().forEach { assertTrue(it.minimumHeight >= 48); assertNotNull(it.background); assertFalse(it.isAllCaps) }
    }
    @Test fun settingsSlidersSwitchesAndSpinnersHave48dpMinimum() = scene(WorkshopRoute(WorkshopPage.SETTINGS)) { _, _, _, root ->
        children(root).filter { it is SeekBar || it is Switch || it is Spinner || it is EditText }.forEach { assertTrue(it.minimumHeight >= 48) }
        children(root).filterIsInstance<SeekBar>().forEach { assertFalse(it.contentDescription.isNullOrBlank()) }
    }
    @Test fun editorFieldsHaveAssociatedLabelsAndRetainTypedDraftOnRender() = scene { _, screen, store, root ->
        store.edit(); screen.render(store.state.value)
        val fields = children(root).filterIsInstance<EditText>()
        assertTrue(fields.size >= 4)
        fields.forEach { field -> assertTrue(children(root).any { it is TextView && it.labelFor == field.id }) }
        fields.first().setText("Retained draft")
        screen.render(store.state.value)
        assertSame(fields.first(), children(root).filterIsInstance<EditText>().first())
        assertEquals("Retained draft", store.state.value.draft!!.text)
    }
    @Test fun brandInkAndGoldExceedNormalTextContrast() {
        assertTrue(((GlassPalette.luminance(WorkshopBrand.INK) + .05) / (GlassPalette.luminance(WorkshopBrand.BLUE) + .05)) >= 4.5)
        assertTrue(((GlassPalette.luminance(WorkshopBrand.GOLD) + .05) / (GlassPalette.luminance(WorkshopBrand.BLUE) + .05)) >= 4.5)
    }
    @Test fun islandTalkBackActionsPreserveTightBounds() = scene { activity, _, _, _ ->
        val island = IslandView(activity, IslandContent("Short", "Full thought", "Collection"))
        activity.setContentView(island) // Exercise native long-click with an actual View parent.
        var expands = 0; var workshop = 0
        island.onExpand = { expands++ }; island.onWorkshop = { workshop++ }
        assertTrue(island.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null))
        assertTrue(island.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK, null))
        assertEquals(1, expands); assertEquals(1, workshop)
        island.inputBlocked = true
        island.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null)
        assertEquals(1, expands)
    }
    @Test fun expandedIslandDefaultActionsHave48dpTargetsAndNames() = scene { activity, _, _, _ ->
        val island = IslandView(activity, IslandContent("Short", "Full thought", "Collection"))
        val size = island.expandedSize(384, 224)
        island.renderReveal(1f, true)
        island.measure(View.MeasureSpec.makeMeasureSpec(size.first, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(size.second, View.MeasureSpec.EXACTLY))
        island.layout(0, 0, size.first, size.second)
        val buttons = children(island).filterIsInstance<Button>()
        assertEquals(4, buttons.size)
        buttons.forEach { assertTrue("${it.text}: ${it.width}x${it.height}", it.width >= 48 && it.height >= 48)
            assertTrue(!it.text.isNullOrBlank() || !it.contentDescription.isNullOrBlank()) }
        assertEquals(setOf("Previous thought", "Next thought"), buttons.mapNotNull { it.contentDescription?.toString() }.toSet())
    }
    @Test fun confirmationButtonsAreBrandedAndKeepNativeClickBehavior() = scene { activity, _, _, _ ->
        var confirmed = false
        val dialog = android.app.AlertDialog.Builder(activity).setTitle("Discard unsaved changes?")
            .setMessage("Saved thoughts remain unchanged.").setPositiveButton("Confirm") { _, _ -> confirmed = true }
            .setNegativeButton("Cancel", null).show()
        WorkshopBrand.dialog(dialog)
        val confirm = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
        assertTrue(confirm.minimumHeight >= 48); assertNotNull(confirm.background)
        confirm.performClick()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        assertTrue(confirmed)
        dialog.dismiss()
    }
    @Test fun exportBrandedWorkshopHomeSettingsEditor() {
        listOf(WorkshopPage.HOME, WorkshopPage.SETTINGS, WorkshopPage.EDITOR).forEach { page ->
            scene(WorkshopRoute(page)) { _, _, _, root ->
                val bitmap = Bitmap.createBitmap(400, 900, Bitmap.Config.ARGB_8888)
                root.draw(Canvas(bitmap))
                val output = File(System.getProperty("innerorbit.visualsDir", "build/visuals")).apply { mkdirs() }
                File(output, "workshop-${page.name.lowercase()}.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                bitmap.recycle()
            }
        }
    }
}
