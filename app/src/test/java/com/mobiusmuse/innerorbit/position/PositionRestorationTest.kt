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
}
