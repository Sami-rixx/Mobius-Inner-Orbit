package com.mobiusmuse.innerorbit.settings

import com.mobiusmuse.innerorbit.rotation.RotationMode
import com.mobiusmuse.innerorbit.rotation.RotationSettings
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Separate position/content files: adding content settings never rewrites the accepted M2 position schema. */
internal class DataStoreSettingsRepository(private val store: DataStore<Preferences>) : SettingsRepository {
    override val settings = store.data.map(::decode).distinctUntilChanged()
    override suspend fun initialize() {
        store.edit { values ->
            val current = decode(values)
            values[ACTIVE] = current.activeCollectionId
            values[FAVOURITES] = current.favouritesOnly
        }
    }
    override suspend fun setIslandEnabled(enabled: Boolean) { store.edit { it[ENABLED] = enabled } }
    override suspend fun setRecoveryReason(reason: com.mobiusmuse.innerorbit.lifecycle.RecoveryReason?) {
        store.edit { if (reason == null) it.remove(RECOVERY) else it[RECOVERY] = reason.name }
    }
    override suspend fun setRotationMode(mode: RotationMode) {
        store.edit { it[MODE] = mode.name; it[behaviourKey(BehaviourSetting.AUTOMATIC_ROTATION)] = mode != RotationMode.MANUAL }
    }
    override suspend fun setRotationInterval(minutes: Int) { store.edit { it[INTERVAL] = RotationSettings.interval(minutes) } }
    override suspend fun setBehaviour(setting: BehaviourSetting, enabled: Boolean) {
        store.edit { values ->
            values[behaviourKey(setting)] = enabled
            if (setting == BehaviourSetting.AUTOMATIC_ROTATION && enabled) {
                val saved = try { values[MODE] } catch (_: ClassCastException) { null }
                values[MODE] = RotationSettings.decodeMode(saved, true).name
            }
        }
    }
    override suspend fun requestPositionReset() {
        store.edit { it[RESET] = PositionResetRevision.next(decode(it).positionResetRevision) }
    }
    override suspend fun setAppearance(setting: AppearanceSetting, value: Float) {
        store.edit { it[appearanceKey(setting)] = setting.bounded(value) }
    }
    override suspend fun setActiveCollection(id: String) {
        require(id.isNotBlank())
        store.edit { it[ACTIVE] = id }
    }
    override suspend fun setFavouritesOnly(enabled: Boolean) { store.edit { it[FAVOURITES] = enabled } }

    companion object {
        private val ENABLED = booleanPreferencesKey("islandEnabled")
        private val RECOVERY = stringPreferencesKey("recoveryReason")
        private val MODE = stringPreferencesKey("rotationMode")
        private val INTERVAL = intPreferencesKey("rotationIntervalMinutes")
        private val RESET = longPreferencesKey("positionResetRevision")
        private fun behaviourKey(setting: BehaviourSetting) = booleanPreferencesKey(when (setting) {
            BehaviourSetting.HAPTICS -> "hapticsEnabled"
            BehaviourSetting.BATTERY_CONSCIOUS -> "batteryConsciousMode"
            BehaviourSetting.HIDE_IN_LANDSCAPE -> "hideInLandscape"
            BehaviourSetting.AUTOMATIC_ROTATION -> "automaticRotationEnabled"
        })
        private fun behaviourValue(values: Preferences, setting: BehaviourSetting) =
            try { values[behaviourKey(setting)] ?: false } catch (_: ClassCastException) { false }
        private val ACTIVE = stringPreferencesKey("activeCollectionId")
        private val FAVOURITES = booleanPreferencesKey("favouritesOnly")
        private fun appearanceKey(setting: AppearanceSetting) = floatPreferencesKey(when (setting) {
            AppearanceSetting.OPACITY -> "opacity"; AppearanceSetting.SIZE -> "sizeScale"; AppearanceSetting.FONT -> "fontScale"
        })
        private fun appearanceValue(values: Preferences, setting: AppearanceSetting): Float =
            setting.bounded(try { values[appearanceKey(setting)] ?: 1f } catch (_: ClassCastException) { 1f })
        fun decode(values: Preferences): ContentSettings {
            val defaults = ContentSettings()
            val active = try { values[ACTIVE]?.takeIf { it.isNotBlank() } } catch (_: ClassCastException) { null }
            val favourites = try { values[FAVOURITES] } catch (_: ClassCastException) { null }
            return ContentSettings(active ?: defaults.activeCollectionId, favourites ?: false, IslandAppearance(
                appearanceValue(values, AppearanceSetting.OPACITY), appearanceValue(values, AppearanceSetting.SIZE),
                appearanceValue(values, AppearanceSetting.FONT)), IslandBehaviour(
                    behaviourValue(values, BehaviourSetting.HAPTICS), behaviourValue(values, BehaviourSetting.BATTERY_CONSCIOUS),
                    behaviourValue(values, BehaviourSetting.HIDE_IN_LANDSCAPE), behaviourValue(values, BehaviourSetting.AUTOMATIC_ROTATION)),
                try { (values[RESET] ?: 0L).coerceAtLeast(0) } catch (_: ClassCastException) { 0L },
                RotationSettings(RotationSettings.decodeMode(try { values[MODE] } catch (_: ClassCastException) { null },
                    behaviourValue(values, BehaviourSetting.AUTOMATIC_ROTATION)),
                    RotationSettings.interval(try { values[INTERVAL] ?: 25 } catch (_: ClassCastException) { 25 })),
                try { values[ENABLED] ?: false } catch (_: ClassCastException) { false },
                try { values[RECOVERY]?.let { name -> com.mobiusmuse.innerorbit.lifecycle.RecoveryReason.entries.find { it.name == name } } }
                    catch (_: ClassCastException) { null })
        }
    }
}
