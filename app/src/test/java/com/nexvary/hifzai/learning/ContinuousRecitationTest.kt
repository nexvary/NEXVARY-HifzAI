package com.nexvary.hifzai.learning

import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

class ContinuousRecitationTest {
    private val locator = ChapterLocator(listOf(
        VerifiedVerse(1, 1, "بداية ألف باء جيم دال"),
        VerifiedVerse(1, 2, "مثال ألف باء جيم دال"),
        VerifiedVerse(1, 3, "هاء واو زاي حاء")
    )) { it.text }

    @Test fun uniqueAnchorsCanCrossVersesAndFollowRetriesWithoutGuessing() {
        assertNull(locator.locate("ألف باء جيم دال"))
        assertNull(locator.locate("واو زاي حاء"))
        assertNull(locator.locate("نص مجهول بلا تطابق"))
        assertEquals(ReaderPosition(1, 3, 2), locator.locate("جيم دال هاء واو"))
        assertEquals(ReaderPosition(1, 2, 5), locator.locate("مثال أَلِف، باء جيم دال"))
        assertEquals(ReaderPosition(1, 1, 5), locator.locate("بداية ألف باء جيم دال"))
    }

    @Test fun debtVerseSupportsIncrementalLocationsInsideRealChapter() {
        val chapter = File("src/main/assets/quran/uthmani-v1.1.txt").readLines()
            .filter { it.startsWith("2|") }.map {
                val fields = it.split('|')
                VerifiedVerse(2, fields[1].toInt(), fields[2])
            }
        val index = ChapterLocator(chapter) { it.text }
        val words = QuranSearchIndex.normalize(chapter.single { it.verse == 282 }.text).trim().split(' ')
        for (end in listOf(24, 70, 103, words.size)) {
            assertEquals(ReaderPosition(2, 282, end), index.locate(words.subList(end - 12, end).joinToString(" ")))
        }
    }

    @Test fun threeMinutesAndPartialReadsPreserveAllSamplesInOrder() {
        var left = 180 * 16000 + 77
        var observed = 0L
        var windows = 0
        assertTrue(streamPcm({ left == 0 }, { buffer, max ->
            val n = minOf(left, max, 213)
            buffer.fill(1234, 0, n)
            left -= n
            n
        }) {
            assertTrue(it.pcm.size <= 16 * 16000)
            assertTrue(it.pcm.all { sample -> sample == 1234 / 32768f })
            observed += it.pcm.size
            assertEquals(observed, it.endSample)
            it.pcm.fill(0f)
            windows++
        })
        assertEquals(180L * 16000 + 77, observed)
        assertEquals(12, windows)
    }

    @Test fun slowConsumerGetsGapCountAndOldAudioIsErased() {
        val box = LiveMailbox()
        val old = FloatArray(320) { 1f }
        box.offer(LivePart(old, 320, false))
        val new = FloatArray(320) { 1f }
        box.offer(LivePart(new, 640, false))
        assertEquals(1L, box.gaps)
        assertTrue(old.all { it == 0f })
        box.wipe()
        assertTrue(new.all { it == 0f })
        box.finish()
        assertNull(box.next())
    }

    @Test fun firstLocationAppearsBeforeCaptureEndsAndPcmIsWiped() {
        val published = CountDownLatch(1)
        var frames = 0
        var decoded: FloatArray? = null
        val summary = followCapture(locator, read = { buffer, n ->
            if (frames == 400) check(published.await(5, TimeUnit.SECONDS))
            buffer.fill(if (frames++ < 380) 3000 else 0)
            n
        }, stopInput = {}, stopping = { frames >= 410 }, cancelled = { false },
            decode = { decoded = it; "هاء واو زاي حاء" },
            update = { if (it.position != null) published.countDown() })
        assertEquals(ReaderPosition(1, 3, 4), summary?.position)
        assertEquals(8L, summary?.seconds)
        assertTrue(checkNotNull(decoded).all { it == 0f })
    }

    @Test fun cancellationDuringInferenceSuppressesLateLocationAndWipesPcm() {
        val cancelled = java.util.concurrent.atomic.AtomicBoolean()
        var pcm: FloatArray? = null
        var frames = 0
        followCapture(locator, read = { data, size ->
            data.fill(2000)
            frames++
            size
        }, stopInput = {}, stopping = { frames >= 800 || cancelled.get() }, cancelled = cancelled::get,
            decode = {
                pcm = it
                cancelled.set(true)
                "هاء واو زاي حاء"
            }, update = { error("cancelled update") })
        assertTrue(checkNotNull(pcm).all { it == 0f })
    }

    @Test fun interruptedInputNeverPublishesPartialResult() {
        var reads = 0
        assertNull(followCapture(locator, read = { _, n -> if (reads++ < 30) n else -6 },
            stopInput = {}, stopping = { false }, cancelled = { false },
            decode = { error("interrupted") }, update = { error("stale result") }))
    }
}
