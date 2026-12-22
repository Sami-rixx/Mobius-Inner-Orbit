package com.mobiusmuse.innerorbit.content

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

internal interface ContentStorage {
    fun primary(): ByteArray?
    fun backup(): ByteArray?
    fun commit(bytes: ByteArray)
    fun restore(bytes: ByteArray)
    fun quarantine()
}

/** Single-owner, same-directory fsynced temp + atomic rename. No non-atomic fallback. */
internal class AtomicContentFile(
    private val file: File,
    private val beforeReplace: (File) -> Unit = {}, // Fault injection for actual-file unit tests.
) : ContentStorage {
    private val backupFile = File(file.parentFile, "${file.name}.bak")
    override fun primary(): ByteArray? = read(file)
    override fun backup(): ByteArray? = read(backupFile)

    private fun read(source: File): ByteArray? {
        if (!source.exists()) return null
        // Bound the stream as well as metadata (a growing/foreign file must not allocate unbounded RAM).
        if (source.length() > MAX_BYTES) throw InvalidContent("Content document exceeds size limit")
        return source.inputStream().use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                if (output.size() + count > MAX_BYTES) throw InvalidContent("Content document exceeds size limit")
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
    }

    override fun commit(bytes: ByteArray) {
        requireSize(bytes) // Reject before backup rotation or any disk change.
        // Only previously validated committed primary data is rotated into backup.
        primary()?.let { replace(backupFile, it) }
        replace(file, bytes)
    }

    override fun restore(bytes: ByteArray) { requireSize(bytes); replace(file, bytes) }
    private fun requireSize(bytes: ByteArray) {
        if (bytes.size > MAX_BYTES) throw IOException("Content exceeds private storage limit; no data changed")
    }
    companion object { internal const val MAX_BYTES = 5 * 1024 * 1024 }

    private fun replace(target: File, bytes: ByteArray) {
        val parent = checkNotNull(target.parentFile)
        if (!parent.isDirectory && !parent.mkdirs()) throw IOException("Cannot create private content directory")
        val temporary = File(parent, "${target.name}.new")
        try {
            FileOutputStream(temporary).use { it.write(bytes); it.fd.sync() }
            beforeReplace(target)
            Files.move(temporary.toPath(), target.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        } finally { temporary.delete() }
    }

    override fun quarantine() {
        for (source in listOf(file, backupFile)) {
            if (source.exists()) {
                val destination = File(source.parentFile, "${source.name}.corrupt-${java.util.UUID.randomUUID()}")
                Files.move(source.toPath(), destination.toPath(), ATOMIC_MOVE)
            }
        }
    }
}
