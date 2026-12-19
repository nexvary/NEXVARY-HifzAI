package com.nexvary.hifzai.learning

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class CaptureSafetyTest {
    private val corpus get() = File("src/main/assets/quran/uthmani-v1.1.txt").readLines()
        .filter { it.firstOrNull()?.isDigit() == true }

    @Test fun limitsWinEvenWhenStopRacesLastRead() {
        val signal = SignalWindow(0, 1000, 0)
        for (limit in listOf(AudioInputGate.MAX_SAMPLES, LONG_CAPTURE)) {
            for (stop in listOf(false, true)) assertEquals(CaptureEnd.LIMIT, captureEnd(limit, limit, stop, signal))
            assertEquals(CaptureEnd.INTERRUPTED, captureEnd(null, limit, false, signal))
            assertEquals(CaptureEnd.INTERRUPTED, captureEnd(16000, limit, false, signal))
            assertEquals(CaptureEnd.SHORT, captureEnd(7999, limit, true, signal))
            assertEquals(CaptureEnd.QUIET, captureEnd(16000, limit, true, null))
            assertEquals(CaptureEnd.USER, captureEnd(16000, limit, true, signal))
        }
    }

    @Test fun continuousNoiseCannotForceSplitAndQuietCutCoversEachSampleOnce() {
        val pcm = FloatArray(LONG_CAPTURE) { if (it % 2 == 0) 0.2f else -0.2f }
        assertNull(captureEnds(pcm, pcm.size - 1))
        pcm.fill(0f, 26 * 16000, 27 * 16000)
        val ends = checkNotNull(captureEnds(pcm, pcm.size - 1))
        assertEquals(2, ends.size)
        assertTrue(ends.first() in 26 * 16000 + 3200..27 * 16000 - 3200)
        assertEquals(pcm.size - 1, ends.last())
        assertTrue((listOf(0) + ends).zipWithNext().all { (a,b) -> b - a in 8000..480000 })
        assertEquals(listOf(480000), captureEnds(pcm, 480000))
    }

    @Test fun everyClippedPrefixOfDebtVerseIsWithheld() {
        val verse = corpus.single { it.startsWith("2|282|") }.substringAfter("2|282|")
        val words = QuranSearchIndex.normalize(verse).trim().split(' ')
        assertTrue(words.size > 100)
        for (size in 1 until words.size)
            assertNull("prefix $size", LexicalAligner.inspectDraft(verse, words.take(size).joinToString(" ")))
        assertEquals(0, checkNotNull(LexicalAligner.inspectDraft(verse, verse)).distance)
    }

    @Test fun insufficientAnchorsAndRepeatedGapsAbstain() {
        assertNull(LexicalAligner.inspectDraft("a b c d", "b c d"))
        assertNull(LexicalAligner.inspectDraft("a b b c d", "a b c d"))
        assertNull(LexicalAligner.inspectDraft("a b c b c", "a b c"))
        assertEquals(1, checkNotNull(LexicalAligner.inspectDraft("a b c d", "a x c d")).substitutions)
    }

    @Test fun completionNeverRevealsSingleWordOrTrailingMarks() {
        assertNull(completionCue("مثال"))
        assertNull(completionCue("مثال ۖ"))
        assertEquals("مِثَال", completionCue("مِثَال ثان"))
    }

    @Test fun fullIndexAgreesWithPriorNormalizationAndLookupOrder() {
        val marks = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
        val spaces = Regex("\\s+")
        fun prior(text: String) = text.replace(marks, "")
            .replace('ٱ', 'ا').replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace(spaces, " ")
        val verses = corpus.map {
            val (chapter, verse, text) = it.split('|', limit = 3)
            VerifiedVerse(chapter.toInt(), verse.toInt(), text)
        }
        assertEquals(6236, verses.size)
        val expected = verses.map { prior(it.text) }
        assertEquals(expected, verses.map { QuranSearchIndex.normalize(it.text) })
        val index = QuranSearchIndex(verses)
        for (query in listOf("الله", "إلى", "الرّحمن", "في  الأرض")) {
            val needle = prior(query)
            assertEquals(verses.filterIndexed { i, _ -> needle in expected[i] }, index.allMatches(query))
        }
    }
}
