package com.nexvary.hifzai.learning

import android.content.Context
import java.io.File
import java.io.IOException
import java.io.InputStream

internal class LocalRecitationLibrary(
    val catalog: RecitationCatalog,
    private val directory: File,
    private val source: (String) -> InputStream
) {
    /** Run on an I/O worker. Serialize installations even across Activity recreation. */
    fun bindRange(first: RecordingAddress, last: RecordingAddress, reader: String, today: Long): List<BoundRecitation> =
        synchronized(cacheLock) {
            val records = catalog.selectRange(first, last, reader, today)
            require(records.sumOf { it.byteLength } <= QUOTA_BYTES) {
                "اختر نطاقًا أصغر؛ حجمه يتجاوز مساحة التلاوات المحلية"
            }
            if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create recitation cache")
            val store = OfflineAudioStore(directory, QUOTA_BYTES)
            records.map { record ->
                val rights = record.rights
                val target = File(directory, rights.sha256 + ".audio")
                val cached = try {
                    catalog.bind(rights.recordingId, target, today)
                } catch (_: IllegalArgumentException) {
                    null
                } catch (_: IOException) {
                    null
                }
                cached ?: run {
                    if (!store.remove(rights)) throw IOException("Cannot replace invalid cache entry")
                    val installed = store.install(source(rights.recordingId), rights, record.byteLength)
                    changes.value++
                    try {
                        catalog.bind(rights.recordingId, installed, today)
                    } catch (error: IllegalArgumentException) {
                        store.remove(rights)
                        throw error
                    }
                }
            }
        }

    /** The picker supplies only bytes. Identity, address and rights come from the local register. */
    fun importReviewed(id: String, open: () -> InputStream): BoundRecitation = synchronized(cacheLock) {
        val today = java.time.LocalDate.now().toEpochDay()
        val record = catalog.sequence(listOf(id), today).single()
        require(catalog.available(record.address, record.rights.reciterId, today).singleOrNull() == record)
        val store = OfflineAudioStore(directory, QUOTA_BYTES)
        val file = store.install(open(), record.rights, record.byteLength)
        changes.value++
        catalog.bind(id, file, java.time.LocalDate.now().toEpochDay())
    }

    private val changes = kotlinx.coroutines.flow.MutableStateFlow(0L)
    val revision: kotlinx.coroutines.flow.StateFlow<Long> get() = changes

    data class Usage(val bytes: Long, val quota: Long, val files: Int)
    fun usage(): Usage = synchronized(cacheLock) {
        val files = directory.listFiles().orEmpty().filter { it.isFile && it.name.endsWith(".audio") }
        Usage(files.sumOf { it.length() }, QUOTA_BYTES, files.size)
    }

    data class Audit(val verified: Int, val unavailable: Int, val corrupt: Int, val unknown: Int)

    /** On-demand read-only inspection. Neither import nor playback relies on this snapshot. */
    fun inspect(today: Long): Audit = synchronized(cacheLock) {
        val index = catalog.recordings.groupBy { it.rights.sha256 }
        val files = if (!directory.exists()) emptyList() else
            (directory.listFiles() ?: throw IOException("Cannot inspect cache")).toList()
        var verified = 0
        var unavailable = 0
        var corrupt = 0
        var unknown = 0
        for (file in files) {
            if (!file.name.endsWith(".audio")) continue
            val record = index[file.name.removeSuffix(".audio")]?.singleOrNull()
            when {
                record == null || java.nio.file.Files.isSymbolicLink(file.toPath()) -> unknown++
                !record.eligible(today) -> unavailable++
                else -> try {
                    catalog.bind(record.rights.recordingId, file, today)
                    verified++
                } catch (_: IllegalArgumentException) {
                    corrupt++
                }
            }
        }
        Audit(verified, unavailable, corrupt, unknown)
    }

    fun clearFiles(): Boolean = synchronized(cacheLock) {
        (!directory.exists() || OfflineAudioStore(directory, QUOTA_BYTES).clear()).also { changes.value++ }
    }

    fun removeRecording(id: String): Boolean = synchronized(cacheLock) {
        // Permit deletion even after revocation. Only paths derived from our own catalog are used.
        val record = catalog.recordings.single { it.rights.recordingId == id }
        OfflineAudioStore(directory, QUOTA_BYTES).remove(record.rights).also { changes.value++ }
    }

    fun stored(id: String): Boolean = synchronized(cacheLock) {
        val record = catalog.recordings.single { it.rights.recordingId == id }
        File(directory, record.rights.sha256 + ".audio").isFile
    }

    companion object {
        private const val QUOTA_BYTES = 250_000_000L
        private val cacheLock = Any()

        fun bundled(context: Context, corpus: QuranCorpus): LocalRecitationLibrary {
            val app = context.applicationContext
            val catalog = runCatching {
                app.assets.open("recitation-register.json").bufferedReader().use {
                    PackagedRegister.read(it.readText(), corpus)
                }
            }.getOrElse { RecitationCatalog.create(emptyList(), corpus) }
            return LocalRecitationLibrary(catalog,
                File(app.noBackupFilesDir, "reviewed-recitation-cache")) { id ->
                app.assets.open("recitations/$id.audio")
            }
        }
    }
}
