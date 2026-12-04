package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class IslandSizingTest {
    @Test fun defaultEmptyPreviewUsesAcceptedMinimum() {
        assertEquals(IslandSurfaceGeometry.Size(88, 36), IslandSizing.collapsed(1f, 1f, 0f, 1000, 1000))
    }
    @Test fun widthAndHeightScaleTogetherWithinBounds() {
        val a = IslandSizing.collapsed(2f, 1f, 200f, 1000, 1000)
        val b = IslandSizing.collapsed(2f, 1.25f, 200f, 1000, 1000)
        assertEquals((a.width * 1.25f).toInt(), b.width); assertEquals((a.height * 1.25f).toInt(), b.height)
    }
    @Test fun invalidScalesNeverProduceInvalidWindow() {
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, -1f, 0f, Float.MAX_VALUE).forEach {
            val size = IslandSizing.collapsed(3f, it, 300f, 500, 800)
            assertTrue(size.width in 1..500); assertTrue(size.height in 1..800)
        }
    }
    @Test fun tinySafeAreasClampBothAxes() {
        assertEquals(IslandSurfaceGeometry.Size(2, 3), IslandSizing.collapsed(3f, 1.25f, 800f, 2, 3))
    }
    @Test fun evenEmptySafeAreasProducePositiveDimensions() {
        assertEquals(IslandSurfaceGeometry.Size(1, 1), IslandSizing.collapsed(1f, 1f, 100f, 0, -1))
    }
    @Test fun longOrNonfiniteMeasurementDoesNotOverflow() {
        listOf(Float.MAX_VALUE, Float.POSITIVE_INFINITY, Float.NaN, -1f).forEach {
            assertTrue(IslandSizing.collapsed(3f, 1.25f, it, 900, 1200).width in 1..900)
        }
    }
    @Test fun systemFontScaleCannotEscapePixelBounds() {
        assertEquals(60f, IslandSizing.fontPixels(3f, 300f, 1.2f, 13f))
        assertEquals(30f, IslandSizing.fontPixels(3f, .1f, .85f, 13f))
    }
    @Test fun fittingLongTextStaysBounded() {
        val size = IslandSizing.fittedFont(39f, 400f, 300f, 80f, 3f)
        assertTrue(size in 24f..60f); assertTrue(size < 39f)
    }
}
