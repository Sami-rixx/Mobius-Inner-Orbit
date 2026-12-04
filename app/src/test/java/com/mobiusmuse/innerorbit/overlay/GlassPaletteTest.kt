package com.mobiusmuse.innerorbit.overlay

import org.junit.Assert.*
import org.junit.Test

class GlassPaletteTest {
    @Test fun brandBaseIsUnchanged() { assertEquals(0xFF0A2463.toInt(), GlassPalette.BASE) }
    @Test fun opacityRemainsBoundedAndNonfiniteDefaultsSafe() {
        assertEquals(.2f, GlassPalette.opacity(-1f)); assertEquals(1f, GlassPalette.opacity(Float.NaN))
    }
    @Test fun additionalVeilIsLocalizedAndOnlyNeededAtLowOpacity() {
        assertEquals(0f, GlassPalette.readingVeil(1f)); assertEquals(0f, GlassPalette.readingVeil(.8f))
        assertTrue(GlassPalette.readingVeil(.2f) in 0f..1f)
    }
    @Test fun readingSubstrateMaintainsMinimumEffectiveOpacity() {
        (20..100).forEach { value -> val a = value / 100f
            assertTrue(a + (1 - a) * GlassPalette.readingVeil(a) >= .7999f)
        }
    }
    @Test fun conservativeWhiteContrastPassesAcrossRgbBackgroundCubeAndSliderRange() {
        (0..255 step 51).forEach { red -> (0..255 step 51).forEach { green -> (0..255 step 51).forEach { blue ->
            val background = (255 shl 24) or (red shl 16) or (green shl 8) or blue
            (20..100 step 5).forEach { opacity ->
                assertTrue("Contrast failed on $background at $opacity", GlassPalette.whiteContrast(
                    GlassPalette.conservativeReadingColor(background, opacity / 100f)) >= 4.5)
            }
        } } }
    }
    @Test fun contrastCalculationRecognizesBlackAndWhite() {
        assertEquals(21.0, GlassPalette.whiteContrast(0xFF000000.toInt()), .001)
        assertEquals(1.0, GlassPalette.whiteContrast(0xFFFFFFFF.toInt()), .001)
    }
}
