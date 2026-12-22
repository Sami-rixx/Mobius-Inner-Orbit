package com.mobiusmuse.innerorbit.workshop

import com.mobiusmuse.innerorbit.content.ContentSnapshot
import com.mobiusmuse.innerorbit.content.SeedMerger
import com.mobiusmuse.innerorbit.content.SevenChakras
import org.junit.Assert.*
import org.junit.Test

class WorkshopRoutingTest {
    private val document = SeedMerger.merge(ContentSnapshot(), SevenChakras.seed(100))
    @Test fun unknownSavedPageRestoresHome() { assertEquals(WorkshopRoute(), WorkshopRouting.restore("UNKNOWN", null)) }
    @Test fun missingCollectionFallsBackHome() {
        assertEquals(WorkshopRoute(), WorkshopRouting.normalize(WorkshopRoute(WorkshopPage.COLLECTION, "missing"), document))
    }
    @Test fun validCollectionRouteIsPreserved() {
        val route = WorkshopRoute(WorkshopPage.COLLECTION, SevenChakras.COLLECTION_ID)
        assertEquals(route, WorkshopRouting.normalize(route, document))
    }
    @Test fun favouritesRouteDoesNotRetainUnrelatedCollectionFilter() {
        assertEquals(WorkshopRoute(WorkshopPage.FAVOURITES), WorkshopRouting.normalize(WorkshopRoute(WorkshopPage.FAVOURITES, "stale"), document))
    }
    @Test fun favouritesListIncludesAllCollectionsWithoutChangingIslandFilter() {
        val source = document.copy(affirmations = document.affirmations.map { it.copy(isFavourite = it.sortOrder % 2 == 0) })
        val state = WorkshopState(document = source, route = WorkshopRoute(WorkshopPage.FAVOURITES))
        assertEquals(4, state.rows.size)
        assertTrue(state.rows.all { it.isFavourite })
        assertFalse(state.settings.favouritesOnly)
    }
    @Test fun collectionListIsScopedAndDoesNotMixRows() {
        assertEquals(7, WorkshopState(document = document, route = WorkshopRoute(WorkshopPage.COLLECTION, SevenChakras.COLLECTION_ID)).rows.size)
        assertEquals(0, WorkshopState(document = document, route = WorkshopRoute(WorkshopPage.COLLECTION, "missing")).rows.size)
    }
    @Test fun settingsRestoresAndBackReturnsHome() {
        val route = WorkshopRouting.restore("SETTINGS", null)
        assertEquals(WorkshopPage.SETTINGS, route.page)
        assertEquals(WorkshopRoute(), WorkshopRouting.back(route))
    }
    @Test fun settingsRouteDropsStaleContentIdentity() {
        assertEquals(WorkshopRoute(WorkshopPage.SETTINGS), WorkshopRouting.normalize(
            WorkshopRoute(WorkshopPage.SETTINGS, "stale", "stale"), document))
    }

}
