package com.mobiusmuse.innerorbit.position

import com.mobiusmuse.innerorbit.overlay.IslandGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PositionRestorationTest {
    private val portrait = DisplayConfiguration(1080, 2400, 0, 480,
        IslandGeometry.SafeArea(0, 72, 1080, 2250))
    private val saved = IslandPosition(24, 800, IslandGeometry.Edge.LEFT, portrait, 332, 108)

    @Test fun sameDisplayRestoresExactSettledPositionAndEdge() {
        assertEquals(IslandGeometry.Placement(24, 800, 332, 108),
            PositionRestoration.restore(saved, portrait, 332, 108, 24))
    }

    @Test fun missingPositionUsesM1Default() {
        assertEquals(IslandGeometry.topRight(portrait.safe, 332, 108, 24),
            PositionRestoration.restore(null, portrait, 332, 108, 24))
    }

    @Test fun landscapeKeepsEdgeAndRelativeVerticalLocation() {
        val landscape = DisplayConfiguration(2400, 1080, 1, 480,
            IslandGeometry.SafeArea(80, 24, 2300, 1020))
        val restored = PositionRestoration.restore(saved, landscape, 332, 108, 24)
        assertEquals(104, restored.x)
        val before = (saved.y - portrait.safe.top).toDouble() / (portrait.safe.bottom - portrait.safe.top - saved.pillHeight)
        val after = (restored.y - landscape.safe.top).toDouble() / (landscape.safe.bottom - landscape.safe.top - restored.height)
        assertEquals(before, after, 0.002)
    }

    @Test fun extremeSavedCoordinatesAreClampedBeforeArithmetic() {
        val restored = PositionRestoration.restore(saved.copy(x = Int.MAX_VALUE, y = Int.MIN_VALUE),
            portrait, 332, 108, 24)
        assertEquals(24, restored.x)
        assertEquals(96, restored.y)
        assertTrue(restored.y + restored.height <= portrait.safe.bottom)
    }

    @Test fun invalidSavedDisplayResetsToTopRight() {
        val invalid = saved.copy(display = portrait.copy(width = -1))
        assertEquals(IslandGeometry.topRight(portrait.safe, 332, 108, 24),
            PositionRestoration.restore(invalid, portrait, 332, 108, 24))
    }

    @Test fun invalidDensityAndRotationResetRatherThanTrustingOldFrame() {
        for (display in listOf(portrait.copy(densityDpi = 0), portrait.copy(rotation = 9))) {
            assertEquals(IslandGeometry.topRight(portrait.safe, 332, 108, 24),
                PositionRestoration.restore(saved.copy(display = display), portrait, 332, 108, 24))
        }
    }

    @Test fun invalidPillSizeResetsSafely() {
        assertEquals(IslandGeometry.topRight(portrait.safe, 332, 108, 24),
            PositionRestoration.restore(saved.copy(pillWidth = Int.MAX_VALUE), portrait, 332, 108, 24))
    }

    @Test fun outOfDisplaySavedInsetsResetSafely() {
        val invalid = portrait.copy(safe = IslandGeometry.SafeArea(-100, 0, 5000, 2500))
        assertEquals(IslandGeometry.topRight(portrait.safe, 332, 108, 24),
            PositionRestoration.restore(saved.copy(display = invalid), portrait, 332, 108, 24))
    }

    @Test fun canonicalAnchorAvoidsRotationRoundTripDrift() {
        val landscape = DisplayConfiguration(2400, 1080, 1, 480,
            IslandGeometry.SafeArea(80, 24, 2300, 1020))
        repeat(50) {
            PositionRestoration.restore(saved, landscape, 332, 108, 24)
            assertEquals(IslandGeometry.Placement(24, 800, 332, 108),
                PositionRestoration.restore(saved, portrait, 332, 108, 24))
        }
    }

    @Test fun rightEdgeIsRetainedWhenDisplayDensityAndSizeChange() {
        val resized = DisplayConfiguration(720, 1600, 0, 320,
            IslandGeometry.SafeArea(0, 48, 720, 1500))
        val restored = PositionRestoration.restore(saved.copy(preferredEdge = IslandGeometry.Edge.RIGHT),
            resized, 222, 72, 16)
        assertEquals(482, restored.x)
        assertTrue(restored.y >= 64 && restored.y + restored.height <= 1484)
    }

    @Test fun changedPillDimensionsAreClampedToCurrentSafeArea() {
        val restored = PositionRestoration.restore(saved, portrait, 2400, 5000, 24)
        assertEquals(portrait.safe.right - portrait.safe.left, restored.width)
        assertEquals(portrait.safe.bottom - portrait.safe.top, restored.height)
        assertEquals(portrait.safe.left, restored.x)
        assertEquals(portrait.safe.top, restored.y)
    }

    @Test fun hugeOldCoordinatesWithValidMetadataStayBoundedInNewFrame() {
        val landscape = DisplayConfiguration(2400, 1080, 1, 480,
            IslandGeometry.SafeArea(80, 24, 2300, 1020))
        val restored = PositionRestoration.restore(saved.copy(x = Int.MIN_VALUE, y = Int.MAX_VALUE),
            landscape, 332, 108, 24)
        assertEquals(104, restored.x)
        assertEquals(888, restored.y)
    }

    @Test fun zeroVerticalTravelDoesNotDivideByZero() {
        val tinyDisplay = DisplayConfiguration(100, 100, 0, 160,
            IslandGeometry.SafeArea(0, 0, 100, 100))
        val old = saved.copy(display = tinyDisplay, x = 0, y = 0, pillWidth = 100, pillHeight = 100)
        assertEquals(96, PositionRestoration.restore(old, portrait, 332, 108, 24).y)
    }

    @Test(expected = IllegalStateException::class)
    fun invalidCurrentFrameIsRejectedForSafeServiceStop() {
        PositionRestoration.restore(saved, portrait.copy(width = 0), 332, 108, 24)
    }

}
