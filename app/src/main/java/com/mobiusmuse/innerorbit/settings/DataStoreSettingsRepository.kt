package com.mobiusmuse.innerorbit.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
    override suspend fun setActiveCollection(id: String) {
        require(id.isNotBlank())
        store.edit { it[ACTIVE] = id }
    }
    override suspend fun setFavouritesOnly(enabled: Boolean) { store.edit { it[FAVOURITES] = enabled } }

    companion object {
        private val ACTIVE = stringPreferencesKey("activeCollectionId")
        private val FAVOURITES = booleanPreferencesKey("favouritesOnly")
        fun decode(values: Preferences): ContentSettings {
            val defaults = ContentSettings()
            val active = try { values[ACTIVE]?.takeIf { it.isNotBlank() } } catch (_: ClassCastException) { null }
            val favourites = try { values[FAVOURITES] } catch (_: ClassCastException) { null }
            return ContentSettings(active ?: defaults.activeCollectionId, favourites ?: false)
        }
    }
}
