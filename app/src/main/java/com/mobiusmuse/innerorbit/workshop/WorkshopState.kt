package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.Affirmation
import com.mobiusmuse.innerorbit.content.ContentNavigation
import com.mobiusmuse.innerorbit.content.ContentSnapshot
import com.mobiusmuse.innerorbit.settings.ContentSettings

internal enum class WorkshopPage { HOME, COLLECTION, FAVOURITES }
internal data class WorkshopRoute(val page: WorkshopPage = WorkshopPage.HOME, val collectionId: String? = null)
internal data class WorkshopState(
    val document: ContentSnapshot = ContentSnapshot(),
    val settings: ContentSettings = ContentSettings(),
    val route: WorkshopRoute = WorkshopRoute(),
    val loaded: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
) {
    val selection get() = ContentNavigation.select(document, settings)
    val collections get() = document.collections.sortedWith(compareBy<com.mobiusmuse.innerorbit.content.Collection> { it.sortOrder }.thenBy { it.id })
    val rows: List<Affirmation> get() = when (route.page) {
        WorkshopPage.COLLECTION -> document.affirmations.filter { it.collectionId == route.collectionId }
        WorkshopPage.FAVOURITES -> document.affirmations.filter { it.isFavourite }
        WorkshopPage.HOME -> emptyList()
    }.sortedWith(compareBy<Affirmation> { it.sortOrder }.thenBy { it.id })
}

internal object WorkshopRouting {
    fun normalize(route: WorkshopRoute, document: ContentSnapshot): WorkshopRoute =
        if (route.page == WorkshopPage.COLLECTION && document.collections.none { it.id == route.collectionId }) WorkshopRoute()
        else if (route.page != WorkshopPage.COLLECTION) route.copy(collectionId = null) else route

    fun restore(page: String?, collectionId: String?): WorkshopRoute {
        val parsed = WorkshopPage.entries.find { it.name == page } ?: WorkshopPage.HOME
        return WorkshopRoute(parsed, collectionId)
    }
}
