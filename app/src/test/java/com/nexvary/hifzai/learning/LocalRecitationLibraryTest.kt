package com.nexvary.hifzai.learning

import java.io.ByteArrayInputStream
import java.io.File
import java.security.MessageDigest
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalRecitationLibraryTest {
    @get:Rule val folder = TemporaryFolder()
    private val today = LocalDate.now().toEpochDay()
    private val corpus by lazy {
        QuranCorpus.parse(File("src/main/assets/quran/uthmani-v1.1.txt").readText(),
            File("src/main/assets/quran/surah-metadata.txt").readText())
    }
    private val bytes = byteArrayOf(1, 2, 3)
    private val address = RecordingAddress(1, 1)

    private fun entry(revoked: Boolean = false): CatalogRecording {
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        return CatalogRecording(RecitationRights("test", "generator", "https://example.invalid/test",
            hash, "Synthetic bytes", "synthetic-test-only", "hafs-an-asim", true, true, revoked = revoked),
            address, bytes.size.toLong(), "synthetic-reference")
    }

    @Test fun importChecksActualBytesEvenWhenCachedAndPreservesValidCopy() {
        val directory = folder.newFolder()
        val library = LocalRecitationLibrary(RecitationCatalog.create(listOf(entry()), corpus, setOf("generator")),
            directory) { error("No bundled recording") }
        val saved = library.importReviewed("test") { bytes.inputStream() }
        for (bad in listOf(bytes.copyOf(2), bytes.copyOf(4), byteArrayOf(3, 2, 1))) {
            assertTrue(runCatching { library.importReviewed("test") { bad.inputStream() } }.isFailure)
            assertArrayEquals(bytes, saved.file.readBytes())
            assertEquals(1, directory.list()!!.size)
        }
        assertTrue(runCatching { library.importReviewed("unknown") { error("must not open") } }
            .exceptionOrNull() is IllegalArgumentException)
    }

    @Test fun inspectDoesNotOpenSourcesModifyFilesOrTrustOldRights() {
        val dir = folder.newFolder()
        fun library(entry: CatalogRecording) = LocalRecitationLibrary(
            RecitationCatalog.create(listOf(entry), corpus, setOf("generator")), dir) { error("Unexpected read") }
        val library = library(entry())
        val saved = library.importReviewed("test") { bytes.inputStream() }
        val unknown = File(dir, "other.audio").apply { writeBytes(bytes) }
        assertEquals(LocalRecitationLibrary.Audit(1,0,0,1), library.inspect(today))
        assertEquals(LocalRecitationLibrary.Audit(0,1,0,1), library(entry(true)).inspect(today))
        saved.file.writeBytes(bytes.reversedArray())
        assertEquals(LocalRecitationLibrary.Audit(0,0,1,1), library.inspect(today))
        assertArrayEquals(bytes.reversedArray(), saved.file.readBytes())
        assertArrayEquals(bytes, unknown.readBytes())
    }

    @Test fun quotaAndRemovalOnlyTouchCacheFiles() {
        val dir = folder.newFolder()
        val library = LocalRecitationLibrary(RecitationCatalog.create(listOf(entry()), corpus, setOf("generator")),
            dir) { bytes.inputStream() }
        val keep = File(dir, "unrelated").apply { writeText("keep") }
        library.importReviewed("test") { bytes.inputStream() }
        assertEquals(3L, library.usage().bytes)
        assertTrue(library.stored("test"))
        assertTrue(library.removeRecording("test"))
        assertFalse(library.stored("test"))
        assertEquals(0, library.usage().files)
        library.importReviewed("test") { bytes.inputStream() }
        assertTrue(library.clearFiles())
        assertTrue(keep.isFile)
        assertEquals(0L, library.usage().bytes)
    }

    @Test fun reusesValidBytesAndReplacesACorruptCacheEntry() {
        var reads = 0
        val directory = folder.newFolder()
        val library = LocalRecitationLibrary(RecitationCatalog.create(listOf(entry()), corpus, setOf("generator")),
            directory) { reads++; ByteArrayInputStream(bytes) }
        fun bind() = library.bindRange(address, address, "generator", today).single().file
        val cached = bind()
        assertArrayEquals(bytes, cached.readBytes())
        assertEquals(cached, bind())
        assertEquals(1, reads)
        cached.writeBytes(byteArrayOf(3, 2, 1))
        assertArrayEquals(bytes, bind().readBytes())
        assertEquals(2, reads)
        assertEquals(listOf(cached), directory.listFiles()!!.toList())
    }

    @Test fun rejectsWithdrawnRightsBeforeReadingSourceBytes() {
        val directory = folder.newFolder()
        val library = LocalRecitationLibrary(RecitationCatalog.create(listOf(entry(revoked = true)),
            corpus, setOf("generator")), directory) { error("Withdrawn recording must not be opened") }
        assertTrue(runCatching { library.bindRange(address, address, "generator", today) }
            .exceptionOrNull() is IllegalArgumentException)
        assertTrue(directory.list()!!.isEmpty())
    }
}
