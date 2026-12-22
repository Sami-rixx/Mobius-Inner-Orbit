package com.mobiusmuse.innerorbit.content

import com.mobiusmuse.innerorbit.settings.SettingsRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** The running service observes durable repository/settings changes; no restart/refresh command. */
internal fun observeContent(repository: AffirmationRepository, settings: SettingsRepository) =
    combine(repository.snapshot, settings.settings) { document, preferences ->
        ContentNavigation.select(document, preferences)
    }.distinctUntilChanged()
