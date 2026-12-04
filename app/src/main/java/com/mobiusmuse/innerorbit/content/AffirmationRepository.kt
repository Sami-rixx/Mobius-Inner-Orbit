package com.mobiusmuse.innerorbit.content

import kotlinx.coroutines.flow.StateFlow
import com.mobiusmuse.innerorbit.settings.ContentSettings

/** No files, JSON or Android types cross this boundary. Room may replace the implementation later. */
internal interface AffirmationRepository {
    val snapshot: StateFlow<ContentSnapshot>
    suspend fun initialize()
    suspend fun current(settings: ContentSettings): ContentSelection
    suspend fun next(settings: ContentSettings): ContentSelection
    suspend fun previous(settings: ContentSettings): ContentSelection
    suspend fun toggleFavourite(id: String): Affirmation
}
