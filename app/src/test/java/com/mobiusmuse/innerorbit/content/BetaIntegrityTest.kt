package com.mobiusmuse.innerorbit.content

import java.io.File
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BetaIntegrityTest {
    @get:Rule val temporary = TemporaryFolder()
    private val file get() = File(temporary.root, "content.json")
    private fun oversized(target: File) { java.io.RandomAccessFile(target, "rw").use { it.setLength(AtomicContentFile.MAX_BYTES + 1L) } }
    @Test fun oversizedPrimaryRecoversBackupWithoutUnboundedRead() = runBlocking {
        File(temporary.root, "content.json.bak").writeBytes(ContentJson.encode(fixture()))
        oversized(file)
        val repo = JsonAffirmationRepository(AtomicContentFile(file)); repo.initialize()
        assertEquals(fixture(), repo.snapshot.value); assertEquals(fixture(), ContentJson.decode(file.readBytes()))
    }
    @Test fun oversizedPrimaryAndBackupAreQuarantined() = runBlocking {
        oversized(file); oversized(File(temporary.root, "content.json.bak"))
        val repo = JsonAffirmationRepository(AtomicContentFile(file)); repo.initialize()
        assertEquals(ContentSnapshot(), repo.snapshot.value)
        assertEquals(2, temporary.root.listFiles()!!.count { ".corrupt-" in it.name })
    }
    @Test fun oversizedWriteCannotRotateValidBackup() {
        val storage = AtomicContentFile(file); val bytes = ContentJson.encode(fixture()); storage.commit(bytes)
        try { storage.commit(ByteArray(AtomicContentFile.MAX_BYTES + 1)); fail("Expected limit") } catch (_: IOException) { }
        assertArrayEquals(bytes, file.readBytes()); assertNull(storage.backup())
    }
    @Test fun backupRenameFailureRetainsBothCommitsAndSnapshot() = runBlocking {
        val storage = AtomicContentFile(file); val original = ContentJson.encode(fixture())
        storage.commit(original); storage.commit(original)
        val repo = JsonAffirmationRepository(AtomicContentFile(file) { if (it.name.endsWith(".bak")) throw IOException("backup rename") })
        repo.initialize()
        try { repo.transaction { it.copy(currentAffirmationId = null) }; fail("Expected failure") } catch (_: IOException) { }
        assertEquals(fixture(), repo.snapshot.value); assertArrayEquals(original, storage.primary()); assertArrayEquals(original, storage.backup())
        assertFalse(File(temporary.root, "content.json.bak.new").exists())
    }
    @Test fun failedRestoreNeverQuarantinesOrReseedsValidBackup() = runBlocking {
        file.writeText("partial"); val backup = File(temporary.root, "content.json.bak").apply { writeBytes(ContentJson.encode(fixture())) }
        val repo = JsonAffirmationRepository(AtomicContentFile(file) { if (it == file) throw IOException("restore") }, seed = { SevenChakras.seed(1) })
        try { repo.initialize(); fail("Expected failure") } catch (_: IOException) { }
        assertEquals("partial", file.readText()); assertEquals(fixture(), ContentJson.decode(backup.readBytes()))
        assertFalse(temporary.root.listFiles()!!.any { ".corrupt-" in it.name })
    }
    @Test fun futureBackupNeverDowngradesWhenPrimaryInvalid() = runBlocking {
        file.writeText("bad"); val backup = File(temporary.root, "content.json.bak").apply { writeText("{\"schemaVersion\":3}") }
        try { JsonAffirmationRepository(AtomicContentFile(file)).initialize(); fail("Expected future refusal") } catch (_: UnsupportedContentVersion) { }
        assertEquals("bad", file.readText()); assertTrue(backup.readText().contains(":3"))
    }
    @Test fun malformedUtf8QuarantinedVerbatim() = runBlocking {
        val bytes = byteArrayOf(0xC3.toByte(), 0x28); file.writeBytes(bytes)
        JsonAffirmationRepository(AtomicContentFile(file)).initialize()
        assertArrayEquals(bytes, temporary.root.listFiles()!!.single { ".corrupt-" in it.name }.readBytes())
    }
    @Test fun hundredConcurrentTogglesPersistWithoutLostUpdates() = runBlocking {
        val repo = JsonAffirmationRepository(AtomicContentFile(file)); repo.transaction { fixture() }
        val id = fixture().affirmations.first().id
        coroutineScope { (1..100).map { async(Dispatchers.Default) { repo.toggleFavourite(id) } }.awaitAll() }
        assertEquals(fixture().affirmations.first().isFavourite, repo.snapshot.value.affirmations.first().isFavourite)
        assertEquals(repo.snapshot.value, ContentJson.decode(file.readBytes()))
    }
}
