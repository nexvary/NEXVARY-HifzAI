package com.nexvary.hifzai.learning

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ReferencePolicyTest {
    private val corpus by lazy { QuranCorpus.parse(File("src/main/assets/quran/uthmani-v1.1.txt").readText(),
        File("src/main/assets/quran/surah-metadata.txt").readText()) }

    @Test fun allMatchesKeepCanonicalOrderAndBoundedSearchStillStops() {
        val all = corpus.searchIndex.allMatches("من")
        assertTrue(all.size > 48)
        assertEquals(all.take(40), corpus.searchIndex.search("من"))
        assertEquals(corpus.verses.filter { QuranSearchIndex.normalize(corpus.ayahText(it)).contains("من") }, all)
        assertTrue(corpus.searchIndex.allMatches("  ").isEmpty())
    }

    @Test fun remindersRejectUnknownOrExtraData() {
        for (topic in QuestionTopic.entries) for (done in listOf(false, true)) {
            val item = TeacherQuestion(1001, topic, done)
            assertEquals(item, TeacherQuestion.decode(item.encoded(), corpus))
        }
        for (bad in listOf("1008/SOUND/0", "1001/SOUND/2", "001001/SOUND/0", "1001/SOUND/0/x", "1001/x/0"))
            assertNull(TeacherQuestion.decode(bad, corpus))
    }

    @Test fun onlyPinnedSourceDestinationsCanLeaveReader() {
        assertTrue(ReferencePolicy.permits(QuranCorpus.SOURCE_LINK))
        assertTrue(ReferencePolicy.permits("https://tanzil.net/docs/Quran_Metadata"))
        listOf("http://tanzil.net/", "https://tanzil.net.example/", "https://tanzil.net@other/",
            "https://tanzil.net/?id=1", "https://tanzil.net/#fragment", "file:///tmp/x",
            "https://tanzil.net/\u202e", "intent:other").forEach { assertFalse(ReferencePolicy.permits(it)) }
    }
    @Test fun reviewFlagsRejectNoncanonicalOrUnknownReferences() {
        listOf("1008/DISPLAY", "001001/DISPLAY", "1001/NOTE", "2001/OTHER/x", "0/OTHER").forEach {
            assertNull(ReviewFlag.decode(it, corpus))
        }
        for (category in ContentIssue.entries) {
            val flag = ReviewFlag(114006, category)
            assertEquals(flag, ReviewFlag.decode(flag.encoded(), corpus))
        }
    }
    @Test fun seededAddressFuzzUsesIndependentBoundsAndNeverAliasesInvalidReferences() {
        val random = kotlin.random.Random(800)
        val sizes = corpus.surahs.associate { it.number to it.ayahCount }
        repeat(30000) {
            val c = if (it % 13 == 0) random.nextInt() else random.nextInt(-2, 118)
            val v = if (it % 17 == 0) random.nextInt() else random.nextInt(-1, 290)
            val found = corpus.find(c, v)
            assertEquals(v in 1..(sizes[c] ?: 0), found != null)
            if (found != null) {
                assertEquals(c, found.chapter); assertEquals(v, found.verse)
                assertEquals(c to v, QuranSearchIndex.address("$c:$v"))
            }
        }
    }
    @Test fun countryAndNormalizedNameComposeWithoutChangingTheRegister() {
        assertEquals(3, ReciterCatalog.filtered(ReciterCountry.EGYPT,"").size)
        assertEquals(3, ReciterCatalog.filtered(ReciterCountry.SAUDI_ARABIA,"").size)
        assertTrue(ReciterCatalog.filtered(ReciterCountry.EGYPT,"السديس").isEmpty())
        assertEquals("maher-al-muaiqly", ReciterCatalog.filtered(null, " مَاهِر ").single().slug)
        assertEquals(6, ReciterCatalog.all.size)
    }
}
