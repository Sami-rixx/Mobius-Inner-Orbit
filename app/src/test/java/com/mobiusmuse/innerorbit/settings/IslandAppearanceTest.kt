package com.mobiusmuse.innerorbit.settings

import org.junit.Assert.*
import org.junit.Test

class IslandAppearanceTest {
    @Test fun defaultsPreserveAcceptedM5Appearance() { assertEquals(IslandAppearance(1f, 1f, 1f), IslandAppearance().safe()) }
    @Test fun opacityIsNeverInvisibleOrAboveOpaque() {
        assertEquals(.2f, AppearanceSetting.OPACITY.bounded(-100f)); assertEquals(1f, AppearanceSetting.OPACITY.bounded(100f))
    }
    @Test fun sizeHasStrictPositiveBounds() {
        assertEquals(.85f, AppearanceSetting.SIZE.bounded(-1f)); assertEquals(1.25f, AppearanceSetting.SIZE.bounded(Float.MAX_VALUE))
    }
    @Test fun fontHasStrictBounds() {
        assertEquals(.85f, AppearanceSetting.FONT.bounded(0f)); assertEquals(1.2f, AppearanceSetting.FONT.bounded(2f))
    }
    @Test fun nanAndInfinitiesUseDefaultsForEverySetting() {
        AppearanceSetting.entries.forEach { setting -> listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach {
            assertEquals(1f, setting.bounded(it))
        } }
    }
    @Test fun changeOnlyTouchesRequestedField() {
        assertEquals(IslandAppearance(.5f, 1f, 1f), IslandAppearance().changed(AppearanceSetting.OPACITY, .5f))
    }
    @Test fun safeIsIdempotent() { val bad = IslandAppearance(Float.NaN, -5f, 900f); assertEquals(bad.safe(), bad.safe().safe()) }
}
