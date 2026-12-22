package com.mobiusmuse.innerorbit.content

import kotlinx.coroutines.flow.StateFlow
import com.mobiusmuse.innerorbit.settings.ContentSettings

/** No files, JSON or Android types cross this boundary. Room may replace the implementation later. */
internal interface AffirmationRepository {
    val snapshot: StateFlow<ContentSnapshot>
    suspend fun initialize()
    suspend fun createCollection(name: String): Collection
    suspend fun renameCollection(id: String, name: String)
    suspend fun deleteCollection(id: String)
    suspend fun saveAffirmation(id: String?, input: AffirmationInput): Affirmation
    suspend fun deleteAffirmation(id: String)
    suspend fun selectAffirmation(id: String)
    suspend fun rotate(settings: ContentSettings, mode: com.mobiusmuse.innerorbit.rotation.RotationMode): ContentSelection
    suspend fun current(settings: ContentSettings): ContentSelection
    suspend fun next(settings: ContentSettings): ContentSelection
    suspend fun previous(settings: ContentSettings): ContentSelection
    suspend fun toggleFavourite(id: String): Affirmation
}
