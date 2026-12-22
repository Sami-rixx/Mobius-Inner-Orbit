package com.mobiusmuse.innerorbit.overlay

import android.app.Application
import android.graphics.*
import android.view.View
import com.mobiusmuse.innerorbit.R
import com.mobiusmuse.innerorbit.settings.IslandAppearance
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Real Android Canvas/resources through native Robolectric; NOT RS4/WindowManager/device screenshots. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class, qualifiers = "en-rUS-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IslandVisualRenderTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val content = IslandContent("I am grounded.", "I am grounded, and I meet this moment with steadiness.", "The Seven Chakras")
    private val output get() = File(System.getProperty("innerorbit.visualsDir", "build/visuals")).apply { mkdirs() }
    private fun background(canvas: Canvas, name: String) {
        if (name == "photo") {
            val source = javaClass.classLoader!!.getResourceAsStream("visual/grace_hopper.jpg")!!.use { BitmapFactory.decodeStream(it) }
            canvas.drawBitmap(source, null, RectF(0f, 0f, 400f, 240f), Paint(Paint.FILTER_BITMAP_FLAG))
            source.recycle()
        } else canvas.drawColor(if (name == "white") Color.WHITE else Color.BLACK)
    }
    private fun scene(name: String, opacity: Float, expanded: Boolean, appearance: IslandAppearance = IslandAppearance(opacity = opacity)): Bitmap {
        val bitmap = Bitmap.createBitmap(400, 240, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap); background(canvas, name)
        val view = IslandView(context, content).apply { setAppearance(appearance) }
        val size = if (expanded) view.expandedSize(384, 224) else view.collapsedSize(384, 224)
        view.renderReveal(if (expanded) 1f else 0f, expanded)
        repeat(3) {
            view.measure(View.MeasureSpec.makeMeasureSpec(size.first, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(size.second, View.MeasureSpec.EXACTLY))
            view.layout(0, 0, size.first, size.second)
        }
        canvas.save(); canvas.translate((400 - size.first) / 2f, (240 - size.second) / 2f); canvas.clipRect(0, 0, size.first, size.second); view.draw(canvas); canvas.restore()
        return bitmap
    }
    @Test fun exportTwelveNativeCanvasPreviewsAcrossWhiteBlackAndPhoto() {
        var count = 0
        listOf("white", "black", "photo").forEach { name -> listOf(.2f, 1f).forEach { opacity -> listOf(false, true).forEach { expanded ->
            val bitmap = scene(name, opacity, expanded)
            val filename = "${if (expanded) "expanded" else "collapsed"}-$name-opacity${(opacity * 100).toInt()}.png"
            File(output, filename).outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle(); count++
        } } }
        assertEquals(12, count)
        File(output, "README.txt").writeText("M8 native Robolectric/API33/mdpi Canvas renders, not RS4 screenshots or approved goldens.\n" +
            "Bundled Source Serif 4 SmText, default13sp preview; default size/font, opacity20/100%; collapsed/expanded.\n" +
            "Five motion PNGs at 0/25/50/75/100 percent elapsed time use actual interpolated bounds; static frames are not FPS measurements.\n" +
            "White/black and Matplotlib Grace Hopper photo underlays. Photograph and license are test-only; see source provenance doc.\n" +
            "Review actual device legibility/material/animations with M8-device-checklist.md. PNGs test static endpoints, not OEM touch/animation.\n")
    }
    @Test fun actualMaterialPixelsProtectWhiteInkAcrossEveryUnderlayAndOpacity() {
        listOf("white", "black", "photo").forEach { name -> listOf(.2f, .5f, .8f, 1f).forEach { opacity ->
            val bitmap = Bitmap.createBitmap(400, 240, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap); background(canvas, name)
            canvas.translate(60f, 42f); GlassMaterial(1f).draw(canvas, 280, 156, 16f, opacity)
            for (y in 16..120 step 8) for (x in 24..256 step 8) {
                assertTrue("Ink contrast <$name/$opacity/$x/$y>", GlassPalette.whiteContrast(bitmap.getPixel(60 + x, 42 + y)) >= 4.5)
            }
            bitmap.recycle()
        } }
    }
    @Test fun packagedOpticalCutLoadsAndDefaultThirteenSpFitsSeedPreview() {
        val font = IslandTypography.typeface(context)
        assertEquals(context.resources.getFont(R.font.source_serif_4_smtext), font)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = font; textSize = 13f }
        val size = IslandSizing.collapsed(1f, 1f, paint.measureText(content.shortText), 384, 224)
        val actual = IslandTypography.fit(paint, 13f, size.height - 8f, 1f)
        assertEquals(13f, actual, .01f)
        assertTrue(paint.measureText(content.shortText) <= size.width - 24f)
        assertTrue(paint.hasGlyph("M")); assertTrue(paint.hasGlyph("é"))
        assertTrue(paint.measureText("Möbius — café") > 0)
    }
    @Test fun repeatedIdleDrawingIsPixelIdentical() {
        val a = scene("photo", .5f, false); val b = scene("photo", .5f, false)
        assertTrue(a.sameAs(b)); a.recycle(); b.recycle()
    }
    @Test fun minAndMaxSizeFontExtremesStayWithinOriginalSafeSurfaceLimits() {
        listOf(.85f, 1.25f).forEach { size -> listOf(.85f, 1.2f).forEach { font ->
            val view = IslandView(context, content).apply { setAppearance(IslandAppearance(.2f, size, font)) }
            val collapsed = view.collapsedSize(300, 100)
            assertTrue(collapsed.first in 1..300); assertTrue(collapsed.second in 1..100)
            val bitmap = scene("white", .2f, false, IslandAppearance(.2f, size, font)); bitmap.recycle()
        } }
    }
    @Test fun exportFiveMotionFramesUsingActualInterpolatedWindowBounds() {
        val view = IslandView(context, content)
        val pill = view.collapsedSize(384, 224)
        val expanded = view.expandedSize(384, 224)
        val safe = IslandGeometry.SafeArea(0, 0, 400, 240)
        val from = IslandGeometry.Placement(400 - 8 - pill.first, 40, pill.first, pill.second)
        val to = IslandGeometry.Placement(400 - 8 - expanded.first, 40, expanded.first, expanded.second)
        listOf(0f, .25f, .5f, .75f, 1f).forEach { time ->
            val progress = IslandMotion.ease(time)
            val frame = IslandTransitionGeometry.frame(from, to, progress, safe, 8)
            view.renderReveal(progress, time == 1f)
            repeat(3) {
                view.measure(View.MeasureSpec.makeMeasureSpec(frame.width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(frame.height, View.MeasureSpec.EXACTLY))
                view.layout(0, 0, frame.width, frame.height)
            }
            val bitmap = Bitmap.createBitmap(400, 240, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap); background(canvas, "white")
            canvas.save(); canvas.translate(frame.x.toFloat(), frame.y.toFloat())
            canvas.clipRect(0, 0, frame.width, frame.height); view.draw(canvas); canvas.restore()
            File(output, "motion-${(time * 100).toInt()}.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
        }
    }

}
