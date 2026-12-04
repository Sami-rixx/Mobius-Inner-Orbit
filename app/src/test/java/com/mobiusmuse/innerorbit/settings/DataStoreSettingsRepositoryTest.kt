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
    @Test fun appearanceSurvivesReopenWithoutChangingContentSettings() = runBlocking {
        val repo = repository(); repo.setActiveCollection("mine"); repo.setFavouritesOnly(true)
        repo.setAppearance(AppearanceSetting.OPACITY, .45f); repo.setAppearance(AppearanceSetting.SIZE, 1.2f)
        repo.setAppearance(AppearanceSetting.FONT, .9f)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository(); reopened.initialize(); val value = reopened.settings.first()
        assertEquals(IslandAppearance(.45f, 1.2f, .9f), value.appearance)
        assertEquals("mine", value.activeCollectionId); assertTrue(value.favouritesOnly)
    }
    @Test fun invalidAppearanceWritesAreNormalizedBeforePublication() = runBlocking {
        val repo = repository(); repo.setAppearance(AppearanceSetting.OPACITY, Float.NaN)
        repo.setAppearance(AppearanceSetting.SIZE, -100f); repo.setAppearance(AppearanceSetting.FONT, 900f)
        assertEquals(IslandAppearance(1f, .85f, 1.2f), repo.settings.first().appearance)
    }
    @Test fun malformedStoredAppearanceUsesBoundedDefaults() {
        val values = mutablePreferencesOf(stringPreferencesKey("opacity") to "wrong",
            androidx.datastore.preferences.core.floatPreferencesKey("sizeScale") to Float.POSITIVE_INFINITY,
            androidx.datastore.preferences.core.floatPreferencesKey("fontScale") to -100f)
        assertEquals(IslandAppearance(1f, 1f, .85f), DataStoreSettingsRepository.decode(values).appearance)
    }

}
