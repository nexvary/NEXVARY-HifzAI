package com.nexvary.hifzai.learning

import org.junit.Assert.*
import org.junit.Test

class LongRecallTest {
    private fun item(day: Long, grade: RecallGrade = RecallGrade.GOOD) =
        RecallObservation(day, grade, 0, false, DifficultyTag.WORDS, PracticeKind.RECALL)

    @Test fun firstMonthlyAnchorExactOffsetsAndMissingAreSeparate() {
        val summary = RecallFollowUp.from(mapOf(
            1001 to listOf(item(0),item(30,RecallGrade.HARD),item(30),item(60),item(90)),
            1002 to listOf(item(1),item(31),item(61).copy(kind=PracticeKind.BRIDGE)),
            1003 to listOf(item(80),item(91)),
            1004 to listOf(item(60,RecallGrade.AGAIN))), 90)
        assertEquals(listOf("1970-03","1970-01"),summary.cohorts.map { it.month.toString() })
        assertTrue(summary.cohorts.first().points.all { it.eligible == 0 && it.percent == null })
        assertEquals(listOf(RecallCheckpoint(30,2,2,1),RecallCheckpoint(60,2,1,1),
            RecallCheckpoint(90,1,1,1)),summary.cohorts.last().points)
        assertTrue(summary.dueToday.isEmpty())
    }

    @Test fun dueOnlyOnExactDayAndNoSavedHistoryExpansion() {
        val r = RecallFollowUp.from(mapOf(1001 to listOf(item(1)),1002 to listOf(item(0)) +
            List(30) { item(10, RecallGrade.AGAIN) }), 91)
        assertEquals(listOf(1001), r.dueToday)
        assertEquals(1, r.cohorts.single().size)
        assertEquals(1, r.cohorts.single().points.last().missing)
    }

    @Test fun stabilityRequiresEvidenceAndCountsChangedRecommendations() {
        val bad = item(2,RecallGrade.AGAIN)
        assertNull(LearningTrends.recentStability(List(3) { bad }, 2))
        assertNull(LearningTrends.recentStability(List(7) { item(2) }, 2))
        assertEquals(LearningTrends.Stability(4,4),LearningTrends.recentStability(List(4) { bad },2))
        assertEquals(LearningTrends.Stability(2,4),LearningTrends.recentStability(
            listOf(bad,bad,item(2),item(2),item(3)),2))
    }
}
