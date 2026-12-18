package com.nexvary.hifzai.learning

import org.junit.Assert.*
import org.junit.Test

class PracticeCalendarTest {
    @Test fun boundariesAndOverdueDoNotInventHistory() {
        val base = RecallObservation(100, RecallGrade.GOOD, 0, false, DifficultyTag.NONE)
        val days = PracticeCalendar.days(listOf(base, base.copy(hints = 1), base.copy(exposed = true),
            base.copy(epochDay = 71), base.copy(epochDay = 70), base.copy(epochDay = 101)),
            listOf(ReviewCard(1), ReviewCard(2, lapses = 1, dueEpochDay = 99),
                ReviewCard(3, repetitions = 1, dueEpochDay = 129),
                ReviewCard(4, repetitions = 1, dueEpochDay = 130)), 100)
        assertEquals(59, days.size)
        assertEquals(PracticeDay(100, 3, 1, 1, 1, 1), days[29])
        assertEquals(4, days.sumOf { it.attempts })
        assertEquals(2, days.sumOf { it.due })
        assertEquals(1, days.last().due)
    }

    @Test fun capacityFollowsSelectedMode() {
        assertEquals(0 to 105, PracticeCalendar.capacity(LearningGoal(mode = StudyMode.REVIEW_ONLY), 7))
        assertEquals(60 to 0, PracticeCalendar.capacity(LearningGoal(mode = StudyMode.NEW_ONLY), 30))
    }
}
