package com.nexvary.hifzai.learning

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class RangeDrillTest {
    @Test fun positionsAreDistinctBoundedAndCoverSmallRanges() {
        val random = Random(11)
        for (size in listOf(1, 2, 5, 6, 6236)) repeat(100) {
            val positions = drillPositions(size, random)
            assertEquals(minOf(size, 5), positions.distinct().size)
            assertTrue(positions.all { it in 0 until size })
        }
    }

    private fun find(chapter: Int, verse: Int) =
        VerifiedVerse(chapter, verse, "fixture").takeIf { chapter == 2 && verse <= 4 }

    @Test fun addressesResolveOnlyContiguousShortRanges() {
        assertEquals(listOf(1, 2, 3), draftRange("٢:١", "2:3", ::find)?.map { it.verse })
        assertEquals(4, draftRange("2:4", "", ::find)?.single()?.verse)
        for (end in listOf("2:1", "2:5", "3:2", "bad"))
            assertNull(draftRange("2:2", end, ::find))
        assertNull(draftRange("2:4", "2:5", ::find))
        assertNull(draftRange("2:1", "2:4", ::find))
        assertNull(draftRange("2:1", "2:3") { c, v -> find(c, v).takeUnless { v == 2 } })
    }

    @Test fun oversizedDraftAbstainsBeforePunctuationCleanup() {
        assertNull(LexicalAligner.inspectDraft("test", "test" + "!".repeat(20000)))
    }
}
