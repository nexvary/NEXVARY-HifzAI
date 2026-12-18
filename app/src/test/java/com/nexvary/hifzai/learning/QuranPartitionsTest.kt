package com.nexvary.hifzai.learning

import java.io.File
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class QuranPartitionsTest {
    private fun corpus() = QuranCorpus.parse(File("src/main/assets/quran/uthmani-v1.1.txt").readText(),
        File("src/main/assets/quran/surah-metadata.txt").readText())
    private val xml get() = File("src/main/assets/quran/metadata-v1.0.xml").readText()

    @Test fun everyGoalUnitCoversItsExactBoundsAcrossAllDurations() {
        val corpus = corpus()
        val index = QuranPartitions.parse(xml, corpus)
        for ((unit, start, count) in listOf(Triple(GoalUnit.VERSE, 1001, 6236),
            Triple(GoalUnit.PAGE, 1, 604), Triple(GoalUnit.JUZ, 1, 30))) {
            for (days in listOf(1, 7, 30)) {
                val schedule = StudySchedule.create(corpus, index, unit, start, count, 100, days)
                val portions = (1..days).map { schedule.portion(corpus, it) }
                assertEquals(corpus.verses, portions.flatten())
                assertTrue(portions.maxOf { it.size } - portions.minOf { it.size } <= 1)
            }
        }
        val last = StudySchedule.create(corpus, index, GoalUnit.VERSE, 114006, 1, 100, 7)
        assertEquals(114006, last.portion(corpus, 1).single().id)
        assertTrue(last.portion(corpus, 2).isEmpty())
        for ((unit, end) in listOf(GoalUnit.PAGE to 604, GoalUnit.JUZ to 30, GoalUnit.VERSE to 114006)) {
            assertTrue(runCatching { StudySchedule.create(corpus, index, unit, end, 2, 100, 1) }.isFailure)
        }
    }

    @Test fun pagesAndAjzaCoverExactlyTheSame6236CanonicalReferences() {
        val corpus = corpus()
        val index = QuranPartitions.parse(xml, corpus)
        assertEquals(604, index.ofKind(PartitionKind.PAGE).size)
        assertEquals(30, index.ofKind(PartitionKind.JUZ).size)
        for (kind in PartitionKind.entries) {
            val flattened = index.ofKind(kind).flatMap { index.verses(it, corpus) }
            assertEquals(corpus.verses.map { it.id }, flattened.map { it.id })
            flattened.forEachIndexed { i, verse -> assertSame(corpus.verses[i], verse) }
        }
    }
    @Test fun trustedKnownBoundaryAddressesAndSurahCrossings() {
        val corpus = corpus(); val index = QuranPartitions.parse(xml, corpus)
        val pages = index.ofKind(PartitionKind.PAGE)
        assertEquals(1001, pages.first().firstId); assertEquals(1007, pages.first().lastId)
        assertEquals(2001, pages[1].firstId); assertEquals(2005, pages[1].lastId)
        val juz = index.ofKind(PartitionKind.JUZ)
        assertEquals(1001, juz.first().firstId); assertEquals(2141, juz.first().lastId)
        assertEquals(78001, juz.last().firstId); assertEquals(114006, juz.last().lastId)
    }
    @Test fun corruptBoundaryAndXmlEntitiesRejected() {
        val corpus = corpus()
        assertTrue(runCatching { QuranPartitions.parse(xml.replace("<page index=\"2\" sura=\"2\" aya=\"1\"", "<page index=\"2\" sura=\"115\" aya=\"1\""), corpus) }.isFailure)
        assertTrue(runCatching { QuranPartitions.parse("<!DOCTYPE untrusted>"+xml, corpus) }.isFailure)
    }
    @Test fun generatedInvalidPartitionAddressesCannotAliasCanonicalBoundaries() {
        val corpus = corpus()
        val source = xml
        val starts = Regex("""<(?:page|juz) index="\d+" sura="(\d+)" aya="(\d+)" />""")
            .findAll(source).filter { it.groupValues[1].toInt() > 1 }.toList()
        val random = Random(193)
        for (start in starts.shuffled(random).take(64)) {
            val chapter = start.groupValues[1].toInt()
            val ayah = start.groupValues[2].toInt()
            val shift = random.nextInt(1, chapter)
            val invalidChapter = chapter - shift
            val invalidAyah = ayah + shift * 1000
            val replacement = start.value.replace("sura=\"$chapter\" aya=\"$ayah\"",
                "sura=\"$invalidChapter\" aya=\"$invalidAyah\"")
            val mutated = source.replaceRange(start.range, replacement)
            assertThrows("Rejected aliased address $invalidChapter:$invalidAyah",
                IllegalArgumentException::class.java) { QuranPartitions.parse(mutated, corpus) }
        }
    }

    @Test fun rangeSessionPreservesAssistance() {
        val session = PracticeSession(1,1,PracticeKind.RECALL,1,true,DifficultyTag.NONE,1001,2141)
        assertEquals(2141, session.changeStage(PracticeKind.MASK_LIGHT).rangeEnd)
        assertFalse(session.changeStage(PracticeKind.RECALL).effectiveHighScoreAllowed)
    }
}
