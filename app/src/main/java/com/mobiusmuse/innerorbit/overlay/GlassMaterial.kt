package com.mobiusmuse.innerorbit.overlay

import android.graphics.*
import kotlin.math.min

/** Static simulated material. Shaders/path cached by geometry; no bitmap, blur, timer or invalidation loop. */
internal class GlassMaterial(private val density: Float) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bloom = Paint(Paint.ANTI_ALIAS_FLAG)
    private val veil = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GlassPalette.BOTTOM }
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val reflection = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val top = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()
    private val bounds = RectF()
    private val readingBounds = RectF()
    private val rimBounds = RectF()
    private val reflectionBounds = RectF()
    private var width = -1
    private var height = -1
    private var radius = -1f
    private var opacity = -1f

    private fun prepare(w: Int, h: Int, r: Float, alpha: Float) {
        if (w != width || h != height) {
            width = w; height = h
            bounds.set(0f, 0f, w.toFloat(), h.toFloat())
            fill.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
                intArrayOf(GlassPalette.TOP, GlassPalette.BASE, GlassPalette.BOTTOM), floatArrayOf(0f, .46f, 1f), Shader.TileMode.CLAMP)
            bloom.shader = RadialGradient(w * .24f, 0f, (w * .72f).coerceAtLeast(1f),
                Color.WHITE, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            shadow.shader = LinearGradient(0f, (h - 10 * density).coerceAtLeast(0f), 0f, h.toFloat(),
                Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP)
            reflection.shader = LinearGradient(0f, 0f, 0f, (h * .30f).coerceAtLeast(1f),
                Color.WHITE, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            rim.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFFB4CEE8.toInt(), 0xFF395382.toInt(), 0xFF809ABE.toInt()), null, Shader.TileMode.CLAMP)
            top.shader = LinearGradient(0f, 0f, w.toFloat(), 0f,
                intArrayOf(Color.TRANSPARENT, 0xFFDCEBFA.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            readingBounds.set(2 * density, 2 * density, w - 2 * density, h - 2 * density)
            rimBounds.set(.5f * density, .5f * density, w - .5f * density, h - .5f * density)
            reflectionBounds.set(w * -.10f, -h * .28f, w * .86f, h * .28f)
            radius = -1f
        }
        if (r != radius) {
            radius = r
            path.reset(); path.addRoundRect(bounds, r, r, Path.Direction.CW)
        }
        if (alpha != opacity) {
            opacity = alpha
            fill.alpha = (255 * alpha).toInt()
            bloom.alpha = (255 * .035f * alpha).toInt()
            reflection.alpha = (255 * .020f * alpha).toInt()
            veil.alpha = (255 * GlassPalette.readingVeil(alpha)).toInt()
            shadow.alpha = (255 * .18f * alpha).toInt()
            rim.alpha = (255 * .30f * alpha).toInt()
            top.alpha = (255 * .18f * alpha).toInt()
        }
    }
    fun draw(canvas: Canvas, w: Int, h: Int, cornerRadius: Float, opacity: Float) {
        if (w <= 0 || h <= 0) return
        val r = cornerRadius.coerceIn(0f, min(w, h) / 2f)
        prepare(w, h, r, GlassPalette.opacity(opacity))
        val checkpoint = canvas.save()
        canvas.clipPath(path)
        canvas.drawRect(bounds, fill)
        canvas.drawRect(bounds, bloom)
        canvas.drawOval(reflectionBounds, reflection)
        if (readingBounds.width() > 0 && readingBounds.height() > 0) {
            val innerRadius = (r - 2 * density).coerceAtLeast(0f)
            canvas.drawRoundRect(readingBounds, innerRadius, innerRadius, veil)
        }
        canvas.drawRect(bounds, shadow)
        val insetRadius = (r - .5f * density).coerceAtLeast(0f)
        rim.strokeWidth = density
        canvas.drawRoundRect(rimBounds, insetRadius, insetRadius, rim)
        // Clip to the upper inner lip: lighting never washes through the central reading line.
        canvas.clipRect(0f, 0f, w.toFloat(), 2.5f * density)
        top.strokeWidth = 1.2f * density
        canvas.drawRoundRect(rimBounds, insetRadius, insetRadius, top)
        canvas.restoreToCount(checkpoint)
    }
}
