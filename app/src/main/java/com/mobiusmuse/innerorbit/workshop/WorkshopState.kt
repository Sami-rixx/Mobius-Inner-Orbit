package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.Affirmation
import com.mobiusmuse.innerorbit.content.AffirmationInput
import com.mobiusmuse.innerorbit.content.ContentNavigation
import com.mobiusmuse.innerorbit.content.ContentSnapshot
import com.mobiusmuse.innerorbit.settings.ContentSettings

internal enum class WorkshopPage { HOME, COLLECTION, FAVOURITES, EDITOR, COLLECTION_FORM, SETTINGS }
internal data class WorkshopRoute(val page: WorkshopPage = WorkshopPage.HOME, val collectionId: String? = null,
    val affirmationId: String? = null, val returnToFavourites: Boolean = false)
internal data class EditorDraft(val text: String = "", val shortText: String = "", val personalNote: String = "",
    val attribution: String = "", val collectionId: String = "") {
    fun input() = AffirmationInput(text, shortText, personalNote, attribution, collectionId)
    companion object {
        fun from(row: Affirmation) = EditorDraft(row.text, row.shortText, row.personalNote ?: "", row.attribution ?: "", row.collectionId)
    }
}
internal data class WorkshopState(
    val document: ContentSnapshot = ContentSnapshot(), val settings: ContentSettings = ContentSettings(),
    val route: WorkshopRoute = WorkshopRoute(), val loaded: Boolean = false, val busy: Boolean = false,
    val error: String? = null, val draft: EditorDraft? = null, val originalDraft: EditorDraft? = null,
    val collectionName: String = "", val originalCollectionName: String = "",
) {
    val selection get() = ContentNavigation.select(document, settings)
    val collections get() = document.collections.sortedWith(compareBy<com.mobiusmuse.innerorbit.content.Collection> { it.sortOrder }.thenBy { it.id })
    val dirty get() = if (route.page == WorkshopPage.EDITOR) draft != originalDraft else
        route.page == WorkshopPage.COLLECTION_FORM && collectionName != originalCollectionName
    val rows: List<Affirmation> get() = when (route.page) {
        WorkshopPage.COLLECTION -> document.affirmations.filter { it.collectionId == route.collectionId }
        WorkshopPage.FAVOURITES -> document.affirmations.filter { it.isFavourite }
        else -> emptyList()
    }.sortedWith(compareBy<Affirmation> { it.sortOrder }.thenBy { it.id })
}
internal object WorkshopRouting {
    fun normalize(route: WorkshopRoute, document: ContentSnapshot): WorkshopRoute = when {
        route.page == WorkshopPage.COLLECTION && document.collections.none { it.id == route.collectionId } -> WorkshopRoute()
        route.page == WorkshopPage.EDITOR && route.affirmationId != null && document.affirmations.none { it.id == route.affirmationId } -> WorkshopRoute()
        route.page == WorkshopPage.COLLECTION_FORM && route.collectionId != null && document.collections.none { it.id == route.collectionId } -> WorkshopRoute()
        route.page in listOf(WorkshopPage.HOME, WorkshopPage.FAVOURITES, WorkshopPage.SETTINGS) -> route.copy(collectionId = null, affirmationId = null)
        else -> route
    }
    fun back(route: WorkshopRoute) = when {
        route.page == WorkshopPage.EDITOR && route.returnToFavourites -> WorkshopRoute(WorkshopPage.FAVOURITES)
        route.page in listOf(WorkshopPage.EDITOR, WorkshopPage.COLLECTION_FORM) && route.collectionId != null ->
            WorkshopRoute(WorkshopPage.COLLECTION, route.collectionId)
        else -> WorkshopRoute()
    }
    fun restore(page: String?, collectionId: String?, affirmationId: String? = null, favourites: Boolean = false): WorkshopRoute {
        val parsed = WorkshopPage.entries.find { it.name == page } ?: WorkshopPage.HOME
        return WorkshopRoute(parsed, collectionId, affirmationId, favourites)
    }
}
