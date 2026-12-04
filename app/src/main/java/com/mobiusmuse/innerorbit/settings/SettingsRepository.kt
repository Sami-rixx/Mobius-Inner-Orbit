package com.mobiusmuse.innerorbit.settings

import com.mobiusmuse.innerorbit.content.SevenChakras
import kotlinx.coroutines.flow.Flow

internal data class ContentSettings(
    val activeCollectionId: String = SevenChakras.COLLECTION_ID,
    val favouritesOnly: Boolean = false,
    val appearance: IslandAppearance = IslandAppearance(),
    val behaviour: IslandBehaviour = IslandBehaviour(),
    val positionResetRevision: Long = 0,
    val rotation: com.mobiusmuse.innerorbit.rotation.RotationSettings = com.mobiusmuse.innerorbit.rotation.RotationSettings(),
    val islandEnabled: Boolean = false,
    val recoveryReason: com.mobiusmuse.innerorbit.lifecycle.RecoveryReason? = null,
)

internal interface SettingsRepository {
    val settings: Flow<ContentSettings>
    suspend fun initialize()
    suspend fun setIslandEnabled(enabled: Boolean)
    suspend fun setRecoveryReason(reason: com.mobiusmuse.innerorbit.lifecycle.RecoveryReason?)
    suspend fun setRotationMode(mode: com.mobiusmuse.innerorbit.rotation.RotationMode)
    suspend fun setRotationInterval(minutes: Int)
    suspend fun setBehaviour(setting: BehaviourSetting, enabled: Boolean)
    suspend fun requestPositionReset()
    suspend fun setAppearance(setting: AppearanceSetting, value: Float)
    suspend fun setActiveCollection(id: String)
    suspend fun setFavouritesOnly(enabled: Boolean)
}
