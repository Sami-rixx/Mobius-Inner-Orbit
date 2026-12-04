package com.mobiusmuse.innerorbit.content

import org.junit.Assert.*
import org.junit.Test

class ContentIntegrityTest {
    @Test fun roundTripPreservesAllArchitectureFields() { assertEquals(fixture(), ContentJson.decode(ContentJson.encode(fixture()))) }
    @Test fun emptyDocumentIsValid() { ContentIntegrity.validate(ContentSnapshot()) }
    @Test fun unicodeAndEscapedNotesRoundTrip() {
        val source = fixture().let { it.copy(affirmations = listOf(it.affirmations[0].copy(text = "Möbius — 成长", personalNote = "\"note\"\nnext"))) }
        assertEquals(source, ContentJson.decode(ContentJson.encode(source)))
    }
    @Test(expected = InvalidContent::class) fun duplicateCollectionIdsRejected() {
        ContentIntegrity.validate(fixture().let { it.copy(collections = it.collections + it.collections) })
    }
    @Test(expected = InvalidContent::class) fun duplicateAffirmationIdsRejected() {
        ContentIntegrity.validate(fixture().let { it.copy(affirmations = it.affirmations + it.affirmations) })
    }
    @Test(expected = InvalidContent::class) fun orphanRejected() {
        ContentIntegrity.validate(fixture().copy(collections = emptyList()))
    }
    @Test(expected = InvalidContent::class) fun blankPreviewRejected() {
        ContentIntegrity.validate(fixture().let { it.copy(affirmations = listOf(it.affirmations[0].copy(shortText = " "))) })
    }
    @Test(expected = InvalidContent::class) fun invalidTimestampRejected() {
        ContentIntegrity.validate(fixture().let { it.copy(affirmations = listOf(it.affirmations[0].copy(updatedAt = 0))) })
    }
    @Test(expected = InvalidContent::class) fun invalidCurrentIdRejected() {
        ContentIntegrity.validate(fixture().copy(currentAffirmationId = "missing"))
    }
    @Test(expected = UnsupportedContentVersion::class) fun newerSchemaNeverSilentlyDowngraded() {
        ContentJson.decode("{\"schemaVersion\":2}".toByteArray())
    }
    @Test(expected = InvalidContent::class) fun incompleteJsonRejected() { ContentJson.decode("{".toByteArray()) }
    @Test(expected = InvalidContent::class) fun numericStringNotCoerced() {
        ContentJson.decode(String(ContentJson.encode(fixture())).replace("\"schemaVersion\": 1", "\"schemaVersion\": \"1\"").toByteArray())
    }
    @Test(expected = InvalidContent::class) fun trailingGarbageRejected() { ContentJson.decode(ContentJson.encode(fixture()) + " garbage".toByteArray()) }
}
