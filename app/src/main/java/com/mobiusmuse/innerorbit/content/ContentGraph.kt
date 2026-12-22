package com.mobiusmuse.innerorbit.content

import android.content.Context
import android.util.Log
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.mobiusmuse.innerorbit.settings.DataStoreSettingsRepository
import com.mobiusmuse.innerorbit.settings.SettingsRepository
import java.io.File

private val Context.contentSettingsStore by preferencesDataStore(
    name = "content_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Application lifetime singleton owns exactly one JSON writer and one content-settings DataStore. */
internal class ContentGraph(context: Context) {
    private val app = context.applicationContext
    val settings: SettingsRepository = DataStoreSettingsRepository(app.contentSettingsStore)
    val affirmations: AffirmationRepository = JsonAffirmationRepository(
        AtomicContentFile(File(app.filesDir, "content/affirmations.json")),
        reportRecovery = { Log.w("InnerOrbit", it) },
        seed = { SevenChakras.seed(System.currentTimeMillis()) },
    )
}
