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
import kotlinx.coroutines.launch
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

    @Test fun allBehaviourTogglesPersistWithoutChangingAppearanceOrContent() = runBlocking {
        val repo = repository(); repo.setActiveCollection("mine"); repo.setFavouritesOnly(true)
        repo.setAppearance(AppearanceSetting.OPACITY, .5f)
        BehaviourSetting.entries.forEach { repo.setBehaviour(it, true) }
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository(); reopened.initialize(); val saved = reopened.settings.first()
        BehaviourSetting.entries.forEach { assertTrue(saved.behaviour.value(it)) }
        assertEquals(.5f, saved.appearance.opacity); assertEquals("mine", saved.activeCollectionId); assertTrue(saved.favouritesOnly)
    }
    @Test fun resetRequestsAreDurableAndDoNotResetOtherSettings() = runBlocking {
        val repo = repository(); repo.setAppearance(AppearanceSetting.FONT, 1.1f)
        repo.requestPositionReset(); repo.requestPositionReset()
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val saved = repository().settings.first()
        assertEquals(2L, saved.positionResetRevision); assertEquals(1.1f, saved.appearance.fontScale)
    }
    @Test fun malformedBehaviourAndResetKeysFailSafe() {
        val values = mutablePreferencesOf(stringPreferencesKey("hideInLandscape") to "true",
            stringPreferencesKey("hapticsEnabled") to "yes",
            androidx.datastore.preferences.core.longPreferencesKey("positionResetRevision") to -1L)
        val saved = DataStoreSettingsRepository.decode(values)
        assertEquals(IslandBehaviour(), saved.behaviour); assertEquals(0L, saved.positionResetRevision)
    }
    @Test fun independentConcurrentAppearanceWritesDoNotClobberFields() = runBlocking {
        val repo = repository()
        kotlinx.coroutines.coroutineScope {
            launch { repo.setAppearance(AppearanceSetting.OPACITY, .4f) }
            launch { repo.setAppearance(AppearanceSetting.SIZE, 1.1f) }
            launch { repo.setAppearance(AppearanceSetting.FONT, .9f) }
        }
        assertEquals(IslandAppearance(.4f, 1.1f, .9f), repo.settings.first().appearance)
    }

    @Test fun legacyM6AutomaticToggleMigratesToSequentialAndDefaultInterval() {
        val values = mutablePreferencesOf(androidx.datastore.preferences.core.booleanPreferencesKey("automaticRotationEnabled") to true)
        assertEquals(com.mobiusmuse.innerorbit.rotation.RotationSettings(com.mobiusmuse.innerorbit.rotation.RotationMode.SEQUENTIAL), DataStoreSettingsRepository.decode(values).rotation)
    }
    @Test fun rotationModeAndBoundedIntervalPersistAndToggleStayConsistent() = runBlocking {
        val repo = repository(); repo.setRotationMode(com.mobiusmuse.innerorbit.rotation.RotationMode.SHUFFLE); repo.setRotationInterval(Int.MAX_VALUE)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository(); val saved = reopened.settings.first()
        assertEquals(com.mobiusmuse.innerorbit.rotation.RotationMode.SHUFFLE, saved.rotation.mode)
        assertEquals(1440, saved.rotation.intervalMinutes); assertTrue(saved.behaviour.automaticRotationEnabled)
        reopened.setRotationMode(com.mobiusmuse.innerorbit.rotation.RotationMode.MANUAL)
        assertFalse(reopened.settings.first().behaviour.automaticRotationEnabled)
    }

    @Test fun enabledIntentSurvivesReopenAndInitializationUntilExplicitDisable() = runBlocking {
        val repo = repository(); repo.setIslandEnabled(true)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository(); reopened.initialize(); assertTrue(reopened.settings.first().islandEnabled)
        reopened.setIslandEnabled(false); reopened.initialize(); assertFalse(reopened.settings.first().islandEnabled)
    }
    @Test fun recoveryGuidancePersistsAndClearsWithoutChangingEnabledIntent() = runBlocking {
        val repo = repository(); repo.setIslandEnabled(true)
        repo.setRecoveryReason(com.mobiusmuse.innerorbit.lifecycle.RecoveryReason.BACKGROUND_START_BLOCKED)
        scopes.last().coroutineContext[Job]?.cancelAndJoin()
        val reopened = repository(); assertEquals(com.mobiusmuse.innerorbit.lifecycle.RecoveryReason.BACKGROUND_START_BLOCKED, reopened.settings.first().recoveryReason)
        reopened.setRecoveryReason(null); assertNull(reopened.settings.first().recoveryReason); assertTrue(reopened.settings.first().islandEnabled)
    }
    @Test fun legacyM6OrMalformedIntentCannotAccidentallyBootEnable() {
        assertFalse(DataStoreSettingsRepository.decode(mutablePreferencesOf()).islandEnabled)
        val bad = mutablePreferencesOf(stringPreferencesKey("islandEnabled") to "true", stringPreferencesKey("recoveryReason") to "unknown")
        assertFalse(DataStoreSettingsRepository.decode(bad).islandEnabled); assertNull(DataStoreSettingsRepository.decode(bad).recoveryReason)
    }

}
