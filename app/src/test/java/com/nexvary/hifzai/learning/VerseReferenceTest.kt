package com.nexvary.hifzai.learning

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class VerseReferenceTest {
    private val corpus by lazy { QuranCorpus.parse(File("src/main/assets/quran/uthmani-v1.1.txt").readText(),
        File("src/main/assets/quran/surah-metadata.txt").readText()) }
    private val item = Explanation(1001,"fixture","synthetic","edition","reference","test only","sample")
    private val review = ExplanationReview(item.digest(),"ab".repeat(32),"cd".repeat(32),10,false)

    @Test fun emptyBundledIndexAndAllBoundaries() {
        val partitions = QuranPartitions.parse(File("src/main/assets/quran/metadata-v1.0.xml").readText(), corpus)
        corpus.verses.forEach { verse ->
            assertNull(ExplanationIndex.bundled.find(verse, corpus, 0))
            val groups = partitions.partitions.filter { verse.id in it.firstId..it.lastId }
            assertEquals(2, groups.size)
            assertEquals(2, groups.map { it.kind }.distinct().size)
        }
    }

    @Test fun attributionAndEvidenceBoundToAddressAndExactBytes() {
        fun approved(value: Explanation, evidence: ExplanationReview = review, day: Long = 10) =
            ExplanationIndex(listOf(value),listOf(evidence)).find(corpus.find(1,value.verseId%1000)!!,corpus,day)
        assertEquals(item,approved(item))
        for (change in listOf(item.copy(verseId=1002),item.copy(body="changed"),item.copy(author="new"),
            item.copy(license="other"),item.copy(title="bad\u202e"))) assertNull(approved(change))
        assertNull(approved(item,review.copy(withdrawn=true)))
        assertNull(approved(item,review.copy(editorialEvidence=review.rightsEvidence)))
        assertNull(approved(item,day=11))
        assertNull(ExplanationIndex(listOf(item,item),listOf(review)).find(corpus.find(1,1)!!,corpus,1))
    }
}
