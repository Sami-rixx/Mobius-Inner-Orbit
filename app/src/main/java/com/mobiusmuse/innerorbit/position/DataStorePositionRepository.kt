package com.mobiusmuse.innerorbit.position

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mobiusmuse.innerorbit.overlay.IslandGeometry
import kotlinx.coroutines.flow.first

/** Typed, versioned position-only Preferences DataStore. Unknown/incomplete schemas reset safely. */
internal class DataStorePositionRepository(private val store: DataStore<Preferences>) {
    suspend fun load(): IslandPosition? = decode(store.data.first())

    suspend fun save(position: IslandPosition) {
        store.edit { values ->
            values[SCHEMA] = 1
            values[X] = position.x
            values[Y] = position.y
            values[EDGE] = position.preferredEdge.name
            values[DISPLAY_WIDTH] = position.display.width
            values[DISPLAY_HEIGHT] = position.display.height
            values[ROTATION] = position.display.rotation
            values[DENSITY] = position.display.densityDpi
            values[SAFE_LEFT] = position.display.safe.left
            values[SAFE_TOP] = position.display.safe.top
            values[SAFE_RIGHT] = position.display.safe.right
            values[SAFE_BOTTOM] = position.display.safe.bottom
            values[PILL_WIDTH] = position.pillWidth
            values[PILL_HEIGHT] = position.pillHeight
        }
    }

    companion object {
        private val SCHEMA = intPreferencesKey("position_schema")
        private val X = intPreferencesKey("x")
        private val Y = intPreferencesKey("y")
        private val EDGE = stringPreferencesKey("preferred_edge")
        private val DISPLAY_WIDTH = intPreferencesKey("display_width")
        private val DISPLAY_HEIGHT = intPreferencesKey("display_height")
        private val ROTATION = intPreferencesKey("rotation")
        private val DENSITY = intPreferencesKey("density_dpi")
        private val SAFE_LEFT = intPreferencesKey("safe_left")
        private val SAFE_TOP = intPreferencesKey("safe_top")
        private val SAFE_RIGHT = intPreferencesKey("safe_right")
        private val SAFE_BOTTOM = intPreferencesKey("safe_bottom")
        private val PILL_WIDTH = intPreferencesKey("pill_width")
        private val PILL_HEIGHT = intPreferencesKey("pill_height")

        fun decode(values: Preferences): IslandPosition? {
            return try {
                if (values[SCHEMA] != 1) null else {
                    val edge = when (values[EDGE]) {
                        "LEFT" -> IslandGeometry.Edge.LEFT
                        "RIGHT" -> IslandGeometry.Edge.RIGHT
                        else -> return null
                    }
                    IslandPosition(
                        values[X] ?: return null, values[Y] ?: return null, edge,
                        DisplayConfiguration(
                            values[DISPLAY_WIDTH] ?: return null, values[DISPLAY_HEIGHT] ?: return null,
                            values[ROTATION] ?: return null, values[DENSITY] ?: return null,
                            IslandGeometry.SafeArea(
                                values[SAFE_LEFT] ?: return null, values[SAFE_TOP] ?: return null,
                                values[SAFE_RIGHT] ?: return null, values[SAFE_BOTTOM] ?: return null,
                            ),
                        ),
                        values[PILL_WIDTH] ?: return null, values[PILL_HEIGHT] ?: return null,
                    )
                }
            } catch (_: ClassCastException) {
                null // A key with a wrong stored type is invalid, not an application crash.
            }
        }
    }
}
