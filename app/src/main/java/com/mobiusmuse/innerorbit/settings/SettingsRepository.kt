package com.mobiusmuse.innerorbit.settings

import com.mobiusmuse.innerorbit.content.SevenChakras
import kotlinx.coroutines.flow.Flow

internal data class ContentSettings(
    val activeCollectionId: String = SevenChakras.COLLECTION_ID,
    val favouritesOnly: Boolean = false,
    val appearance: IslandAppearance = IslandAppearance(),
)

internal interface SettingsRepository {
    val settings: Flow<ContentSettings>
    suspend fun initialize()
    suspend fun setAppearance(setting: AppearanceSetting, value: Float)
    suspend fun setActiveCollection(id: String)
    suspend fun setFavouritesOnly(enabled: Boolean)
}
