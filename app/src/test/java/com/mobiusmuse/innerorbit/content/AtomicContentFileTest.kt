package com.mobiusmuse.innerorbit.content

import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AtomicContentFileTest {
    @get:Rule val temporary = TemporaryFolder()
    private fun file() = File(temporary.root, "content.json")

    @Test fun firstWriteAndReopenAreComplete() = runBlocking {
        val repo = JsonAffirmationRepository(AtomicContentFile(file()))
        repo.transaction { fixture() }
        val reopened = JsonAffirmationRepository(AtomicContentFile(file()))
        reopened.initialize()
        assertEquals(fixture(), reopened.snapshot.value)
    }
    @Test fun failedRenameRetainsOldDocumentAndInMemoryState() = runBlocking {
        val target = file()
        AtomicContentFile(target).commit(ContentJson.encode(fixture()))
        val repo = JsonAffirmationRepository(AtomicContentFile(target) { if (it == target) throw IOException("Injected failure") })
        repo.initialize()
        try { repo.transaction { it.copy(currentAffirmationId = null) }; fail("Write should fail") } catch (_: IOException) { }
        assertEquals(fixture(), ContentJson.decode(target.readBytes()))
        assertEquals(fixture(), repo.snapshot.value)
        assertFalse(File(temporary.root, "content.json.new").exists())
    }
    @Test fun corruptPrimaryRestoresValidBackup() = runBlocking {
        val storage = AtomicContentFile(file())
        storage.commit(ContentJson.encode(fixture()))
        storage.commit(ContentJson.encode(fixture().copy(currentAffirmationId = null)))
        file().writeText("broken")
        val repo = JsonAffirmationRepository(storage)
        repo.initialize()
        assertEquals(fixture(), repo.snapshot.value)
        assertEquals(fixture(), ContentJson.decode(file().readBytes()))
    }
    @Test fun bothInvalidAreQuarantinedNotDiscarded() = runBlocking {
        file().writeText("broken")
        File(temporary.root, "content.json.bak").writeText("also broken")
        val repo = JsonAffirmationRepository(AtomicContentFile(file()))
        repo.initialize()
        assertEquals(ContentSnapshot(), repo.snapshot.value)
        assertEquals(2, temporary.root.listFiles()!!.count { ".corrupt-" in it.name })
    }
    @Test fun interruptedTemporaryFileNeverReplacesCommittedData() = runBlocking {
        AtomicContentFile(file()).commit(ContentJson.encode(fixture()))
        File(temporary.root, "content.json.new").writeText("partial")
        val repo = JsonAffirmationRepository(AtomicContentFile(file()))
        repo.initialize()
        assertEquals(fixture(), repo.snapshot.value)
    }
    @Test fun futureSchemaIsPreservedRatherThanReplacedWithBackup() = runBlocking {
        file().writeText("{\"schemaVersion\":3}")
        val repo = JsonAffirmationRepository(AtomicContentFile(file()))
        try { repo.initialize(); fail("Expected newer-schema refusal") } catch (_: UnsupportedContentVersion) { }
        assertTrue(file().readText().contains(":3"))
    }
    @Test fun invalidMutationNeverTouchesDisk() = runBlocking {
        val repo = JsonAffirmationRepository(AtomicContentFile(file()))
        repo.transaction { fixture() }
        val bytes = file().readBytes()
        try { repo.transaction { it.copy(currentAffirmationId = "missing") }; fail("Invalid mutation") } catch (_: InvalidContent) { }
        assertArrayEquals(bytes, file().readBytes())
    }
}
