package com.mobiusmuse.innerorbit.content

/** Editable fields only. Identity, origin, favourite flag and timestamps remain repository-owned. */
internal data class AffirmationInput(val text: String, val shortText: String,
    val personalNote: String = "", val attribution: String = "", val collectionId: String)

internal object ContentEditing {
    fun validate(input: AffirmationInput) {
        require(input.text.isNotBlank() && input.text.length <= 4000) { "Full text is required (maximum 4000 characters)." }
        require(input.shortText.isNotBlank() && input.shortText.length <= 80 && '\n' !in input.shortText && '\r' !in input.shortText) {
            "A concise, single-line preview is required (maximum 80 characters)."
        }
        require(input.personalNote.length <= 2000) { "Personal note must be at most 2000 characters." }
        require(input.attribution.length <= 200) { "Attribution must be at most 200 characters." }
    }
    fun name(value: String): String = value.trim().also {
        require(it.isNotBlank() && it.length <= 80) { "Collection name is required (maximum 80 characters)." }
    }
    fun isSeedId(id: String) = id.startsWith("builtin.affirmation.chakra.")

    fun removeRows(document: ContentSnapshot, ids: Set<String>): ContentSnapshot = document.copy(
        affirmations = document.affirmations.filterNot { it.id in ids },
        currentAffirmationId = document.currentAffirmationId?.takeUnless { it in ids },
        seedDeletions = (document.seedDeletions + ids.filter(::isSeedId)).distinct(),
        seedOverrides = document.seedOverrides.filterNot { it in ids },
    )
}
