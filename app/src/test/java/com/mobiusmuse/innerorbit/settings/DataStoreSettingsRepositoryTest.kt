package com.mobiusmuse.innerorbit.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mobiusmuse.innerorbit.content.SevenChakras
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()
    private val scopes = mutableListOf<CoroutineScope>()
    private fun repository(): DataStoreSettingsRepository {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scopes.add(scope)
        return DataStoreSettingsRepository(PreferenceDataStoreFactory.create(scope = scope,
            produceFile = { File(temporary.root, "content_settings.preferences_pb") }))
    }
    @After fun cleanup() = runBlocking { scopes.forEach { it.coroutineContext[Job]?.cancelAndJoin() } }
    @Test fun defaultsArePersistedOnInitialization() = runBlocking {
        val repo = repository()
        repo.initialize()
        assertEquals(ContentSettings(SevenChakras.COLLECTION_ID, false), repo.settings.first())
    }
    @Test fun changedSelectionAndFavouriteFilterSurviveReopen() = runBlocking {
        val first = repository()
        first.initialize()
        first.setActiveCollection("user.collection")
        first.setFavouritesOnly(true)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository()
        reopened.initialize()
        assertEquals(ContentSettings("user.collection", true), reopened.settings.first())
    }
    @Test fun initializationNeverResetsExistingChoices() = runBlocking {
        val repo = repository()
        repo.setFavouritesOnly(true)
        repo.initialize()
        assertTrue(repo.settings.first().favouritesOnly)
    }
    @Test fun wrongTypeAndBlankKeysUseSafeDefaults() {
        val values = mutablePreferencesOf(stringPreferencesKey("favouritesOnly") to "wrong",
            stringPreferencesKey("activeCollectionId") to " ")
        assertEquals(ContentSettings(), DataStoreSettingsRepository.decode(values))
    }
    @Test fun blankCollectionCannotBePersisted() = runBlocking {
        try { repository().setActiveCollection(" "); fail("Expected validation") } catch (_: IllegalArgumentException) { }
    }
}
