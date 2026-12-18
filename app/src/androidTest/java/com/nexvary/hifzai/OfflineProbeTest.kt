package com.nexvary.hifzai

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.nexvary.hifzai.learning.*
import org.junit.Assert.*
import org.junit.Test

class OfflineProbeTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun sparseSnapshotMatchesIndividualLookups() {
        val store = ProgressStore(context)
        val corpus = QuranCorpus.load(context)
        val prefs = context.getSharedPreferences("hifz_progress_v1", Context.MODE_PRIVATE)
        // Instrumentation owns only disposable profiles. Preserve other keys between tests.
        val prefix = "history_"
        val original = prefs.all.filterKeys { it.startsWith(prefix) }
        check(original.values.all { it is String })
        fun clearHistory() = prefs.edit().also { editor ->
            prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        }
        try {
            val row = """[{"day":0,"grade":"GOOD","hints":0,"exposed":false,"difficulty":"NONE","kind":"RECALL"}]"""
            val seed = clearHistory()
            corpus.verses.take(20).forEach { seed.putString("history_${it.id}", row) }
            check(seed.putString("history_01001", row).putString("history_1008", row)
                .putString("history_114006", "[").putInt("history_114005", 1).commit())
            fun scan() = corpus.verses.mapNotNull { v ->
                store.history(v.id).takeIf { it.isNotEmpty() }?.let { v.id to it }
            }.toMap()
            val expected = scan()
            assertEquals(20, expected.size)
            assertEquals(expected, store.retainedHistories(corpus))
            fun median(block: () -> Map<Int, List<RecallObservation>>) = List(5) {
                val start = System.nanoTime()
                val result = block()
                val elapsed = System.nanoTime() - start
                assertEquals(expected, result)
                elapsed
            }.sorted()[2]
            val full = median(::scan)
            val sparse = median { store.retainedHistories(corpus) }
            context.filesDir.resolve("history-benchmark.json").writeText(
                """{"rows":20,"samples":5,"scan_ns":$full,"snapshot_ns":$sparse}""")
        } finally {
            val restore = clearHistory()
            original.forEach { (key, value) -> restore.putString(key, value as String) }
            check(restore.commit())
        }
    }

    @Test fun deniedMicrophoneFailsBeforeCapture() {
        val subject = if (InstrumentationRegistry.getArguments().getString("revoked") == "yes") context
            else object : android.content.ContextWrapper(context) {
                override fun getApplicationContext(): Context = this
                override fun checkSelfPermission(permission: String): Int =
                    if (permission == android.Manifest.permission.RECORD_AUDIO)
                        android.content.pm.PackageManager.PERMISSION_DENIED else super.checkSelfPermission(permission)
            }
        assertEquals(android.content.pm.PackageManager.PERMISSION_DENIED,
            subject.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO))
        var result: LocalTranscription.State? = null
        val engine = LocalTranscription(subject) { result = it }
        try {
            engine.start()
            assertTrue(result is LocalTranscription.State.Unable)
        } finally { engine.close() }
        val practice = PrivateRecitationPractice(subject)
        assertTrue(runCatching { practice.start() }.exceptionOrNull() is SecurityException)
        assertFalse(practice.isRecording || practice.hasRecording)
    }
}
