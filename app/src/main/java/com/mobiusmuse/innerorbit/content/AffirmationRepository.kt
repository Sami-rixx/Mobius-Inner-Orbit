package com.mobiusmuse.innerorbit.content

import kotlinx.coroutines.flow.StateFlow

/** No files, JSON or Android types cross this boundary. Room may replace the implementation later. */
internal interface AffirmationRepository {
    val snapshot: StateFlow<ContentSnapshot>
    suspend fun initialize()
}
