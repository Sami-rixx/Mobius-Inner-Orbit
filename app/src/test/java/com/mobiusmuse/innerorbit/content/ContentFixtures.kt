package com.mobiusmuse.innerorbit.content

internal fun fixture() = ContentSnapshot(collections = listOf(
    Collection("c", "Collection", "collection", "Description", Origin.USER, 0, 10, 10)),
    affirmations = listOf(Affirmation("a", "c", "Full thought.", "Short.", null, "Personal note", false, 0, 10, 10)),
    currentAffirmationId = "a")
