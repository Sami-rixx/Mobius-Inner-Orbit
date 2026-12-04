package com.mobiusmuse.innerorbit.position

import android.content.Context
import android.util.Log
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.mobiusmuse.innerorbit.overlay.OverlayService
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// One delegate/file per process, not one DataStore instance per service recreation.
private val Context.positionDataStore by preferencesDataStore(
    name = "island_position",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * Main-thread entry points. Writes outlive service disable, are ordered, and are
 * awaited before the next enable reads. No writes per MOVE, polling, or blocking UI I/O.
 */
internal object PositionPersistence {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var pendingSave: Job? = null

    suspend fun load(context: Context, resetRevision: Long = 0): IslandPosition? {
        pendingSave?.join()
        return try {
            DataStorePositionRepository(context.applicationContext.positionDataStore).load(resetRevision)
        } catch (error: IOException) {
            Log.w(OverlayService.TAG, "Position read failed; using safe default", error)
            null
        } catch (error: SecurityException) {
            Log.w(OverlayService.TAG, "Position read blocked; using safe default", error)
            null
        }
    }

    fun save(context: Context, position: IslandPosition, resetRevision: Long = 0) {
        val app = context.applicationContext
        val previous = pendingSave
        pendingSave = applicationScope.launch {
            previous?.join()
            try {
                DataStorePositionRepository(app.positionDataStore).save(position, resetRevision)
                Log.i(OverlayService.TAG, "Settled island position saved")
            } catch (error: IOException) {
                Log.w(OverlayService.TAG, "Position write failed; last durable position retained", error)
            } catch (error: SecurityException) {
                Log.w(OverlayService.TAG, "Position write blocked; last durable position retained", error)
            }
        }
    }
}
