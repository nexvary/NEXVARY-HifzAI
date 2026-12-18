package com.nexvary.hifzai.learning

import org.junit.Assert.*
import org.junit.Test

class RecallFollowUpTest {
    private fun event(day: Long, grade: RecallGrade = RecallGrade.GOOD, hints: Int = 0) =
        RecallObservation(day, grade, hints, false, DifficultyTag.WORDS, PracticeKind.RECALL)

    @Test fun exactIntervalsUseFirstDailyRecallAndExcludeMissingFromDenominators() {
        val a = listOf(event(1), event(2, hints = 1), event(2), event(8), event(15).copy(exposed = true))
        val b = listOf(event(1), event(2), event(8).copy(kind = PracticeKind.BRIDGE), event(16))
        val result = RecallFollowUp.from(mapOf(1001 to a, 1002 to b), 15)
        assertEquals(listOf(RecallCheckpoint(1,2,2,1), RecallCheckpoint(7,2,1,1),
            RecallCheckpoint(14,2,1,0)), result.checkpoints)
        assertEquals(listOf(1002), result.dueToday)
        assertEquals(50, result.checkpoints.first().percent)
        assertEquals(1, result.checkpoints.last().missing)
    }
    @Test fun noDataIsNotZeroAndNoFutureGradesLeak() {
        val result = RecallFollowUp.from(mapOf(1001 to listOf(event(9), event(10).copy(kind = null), event(11))), 10)
        assertTrue(result.checkpoints.all { it.percent == null })
        assertEquals(listOf(1001), result.dueToday)
        assertEquals(0, result.checkpoints.last().eligible)
    }
    @Test fun oneBadDayIsNotRepetitionAndTwoRecentSuccessesRetireTargets() {
        val bad = event(1, RecallGrade.HARD)
        val days = listOf(bad, bad, bad.copy(epochDay = 2))
        val r = RecallFollowUp.from(mapOf(1 to listOf(bad,bad), 2 to days,
            3 to days + event(3) + event(4), 4 to days + event(4, hints = 1)), 5)
        assertEquals(listOf(4,2), r.targets.map { it.id })
        assertEquals(2, r.targets.last().difficultDays)
    }
    @Test fun noAnchorOutsideRetentionLimit() {
        val items = listOf(event(0)) + List(30) { event(1, RecallGrade.AGAIN) }
        assertTrue(RecallFollowUp.from(mapOf(1 to items), 14).checkpoints.all { it.eligible == 0 })
    }
}
