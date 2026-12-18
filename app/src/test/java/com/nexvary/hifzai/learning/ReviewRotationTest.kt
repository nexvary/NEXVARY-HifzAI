package com.nexvary.hifzai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewRotationTest {
    @Test fun edgeHintsKeepWholeTokens() {
        assertEquals("نَصّ ●●● ●●●", VerseMask.edgeHint("نَصّ وسط آخر", 1))
        assertEquals("نَصّ ●●● آخر", VerseMask.edgeHint("نَصّ وسط آخر", 2))
        assertEquals("مفرد", VerseMask.edgeHint("مفرد", 2))
    }
    private val verses = (1..10).map { VerifiedVerse(2, it, "test") }
    private val cards = verses.associate { v ->
        v.id to if (v.verse <= 5) ReviewCard(v.id, lapses = 1)
                else ReviewCard(v.id, repetitions = 1)
    }

    @Test fun replanningEveryGradePreservesBothQueues() {
        val goal = LearningGoal(0, 6)
        var work = DailyWork(10)
        val expected = listOf(2001, 2006, 2002, 2007, 2003, 2008)
        expected.forEachIndexed { index, id ->
            assertEquals(expected.drop(index), goal.plan(verses, cards, 10, work).dueVerseIds)
            work = work.record(id, false)
        }
        assertEquals(emptyList<Int>(), goal.plan(verses, cards, 10, work).dueVerseIds)
    }

    @Test fun oneSlotRotatesAndIdleCapacityIsReused() {
        val goal = LearningGoal(0, 1)
        assertEquals(listOf(2001), goal.plan(verses, cards, 10).dueVerseIds)
        assertEquals(listOf(2006), goal.plan(verses, cards, 11).dueVerseIds)
        assertEquals(5, LearningGoal(0, 5).plan(verses.take(5), cards, 10).dueVerseIds.size)
    }
}
