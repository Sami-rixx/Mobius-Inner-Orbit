package com.mobiusmuse.innerorbit.position

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mobiusmuse.innerorbit.overlay.IslandGeometry
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Real temporary-file Preferences DataStore I/O on the JVM, not Android service/device tests. */
class DataStorePositionRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()
    private val scopes = mutableListOf<CoroutineScope>()
    private val sample = IslandPosition(24, 800, IslandGeometry.Edge.LEFT,
        DisplayConfiguration(1080, 2400, 0, 480, IslandGeometry.SafeArea(0, 72, 1080, 2250)), 332, 108)

    @After fun closeStores() = runBlocking {
        scopes.forEach { it.coroutineContext[Job]?.cancelAndJoin() }
    }

    private fun store(file: File): DataStore<Preferences> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scopes.add(scope)
        return PreferenceDataStoreFactory.create(
            scope = scope,
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { file },
        )
    }

    @Test fun emptyFileHasNoSavedPosition() = runBlocking {
        assertNull(DataStorePositionRepository(store(File(temporary.root, "position.preferences_pb"))).load())
    }

    @Test fun roundTripPersistsEveryPositionAndDisplayField() = runBlocking {
        val repository = DataStorePositionRepository(store(File(temporary.root, "position.preferences_pb")))
        repository.save(sample)
        assertEquals(sample, repository.load())
    }

    @Test fun reopeningAfterScopeShutdownRetainsPositionOnDisk() = runBlocking {
        val file = File(temporary.root, "position.preferences_pb")
        val first = DataStorePositionRepository(store(file))
        first.save(sample)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        assertEquals(sample, DataStorePositionRepository(store(file)).load())
    }

    @Test fun laterSettledWriteReplacesEarlierPosition() = runBlocking {
        val repository = DataStorePositionRepository(store(File(temporary.root, "position.preferences_pb")))
        repository.save(sample)
        val latest = sample.copy(x = 724, y = 1500, preferredEdge = IslandGeometry.Edge.RIGHT)
        repository.save(latest)
        assertEquals(latest, repository.load())
    }

    @Test fun unknownSchemaAndIncompleteRecordsAreIgnored() {
        assertNull(DataStorePositionRepository.decode(mutablePreferencesOf(intPreferencesKey("position_schema") to 2)))
        assertNull(DataStorePositionRepository.decode(mutablePreferencesOf(intPreferencesKey("position_schema") to 1)))
    }

    @Test fun unknownEdgeIsIgnoredWithoutCrashing() = runBlocking {
        val data = store(File(temporary.root, "position.preferences_pb"))
        val repository = DataStorePositionRepository(data)
        repository.save(sample)
        data.edit { it[stringPreferencesKey("preferred_edge")] = "UNKNOWN" }
        assertNull(repository.load())
    }

    @Test fun wrongStoredTypeResetsInsteadOfClassCastCrash() = runBlocking {
        val data = store(File(temporary.root, "position.preferences_pb"))
        val repository = DataStorePositionRepository(data)
        repository.save(sample)
        data.edit { it[stringPreferencesKey("x")] = "not a coordinate" }
        assertNull(repository.load())
    }

    @Test fun corruptedFileRecoversToEmptyPreferences() = runBlocking {
        val file = File(temporary.root, "position.preferences_pb")
        file.writeBytes(byteArrayOf(-1, -1, -1, -1, 127))
        val repository = DataStorePositionRepository(store(file))
        assertNull(repository.load())
        repository.save(sample)
        assertEquals(sample, repository.load())
    }
    @Test fun resetWhileDisabledInvalidatesSavedDragOnNextLoad() = runBlocking {
        val repo = DataStorePositionRepository(store(File(temporary.root, "position.preferences_pb")))
        repo.save(sample, 0)
        assertNull(repo.load(1))
        val topRight = IslandGeometry.topRight(sample.display.safe, sample.pillWidth, sample.pillHeight, 24)
        val reset = sample.copy(x = topRight.x, y = topRight.y, preferredEdge = IslandGeometry.Edge.RIGHT)
        repo.save(reset, 1)
        assertEquals(reset, repo.load(1))
    }
    @Test fun newDragAfterResetSurvivesReopenWithMatchingRevision() = runBlocking {
        val file = File(temporary.root, "position.preferences_pb")
        DataStorePositionRepository(store(file)).save(sample, 4)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = DataStorePositionRepository(store(file))
        assertEquals(sample, reopened.load(4)); assertNull(reopened.load(5))
    }
    @Test fun legacyPositionWithNoRevisionRemainsCompatibleUntilFirstReset() = runBlocking {
        val data = store(File(temporary.root, "position.preferences_pb")); val repo = DataStorePositionRepository(data)
        repo.save(sample)
        data.edit { it.remove(androidx.datastore.preferences.core.longPreferencesKey("positionResetRevision")) }
        assertEquals(sample, repo.load(0)); assertNull(repo.load(1))
    }
    @Test fun malformedPositionRevisionReturnsSafeDefault() = runBlocking {
        val data = store(File(temporary.root, "position.preferences_pb")); val repo = DataStorePositionRepository(data)
        repo.save(sample)
        data.edit { it[stringPreferencesKey("positionResetRevision")] = "wrong" }
        assertNull(repo.load(0))
    }

}
