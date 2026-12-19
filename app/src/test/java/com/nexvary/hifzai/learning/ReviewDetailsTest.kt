package com.nexvary.hifzai.learning

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ReviewDetailsTest {
    @Test fun recoveryIsOrderedAndExcludesRecoveredNewAndOutsideVerses() {
        val range = (1..5).map { VerifiedVerse(1, it, "fixture") }
        val cards = listOf(ReviewCard(1001, lapses = 1, dueEpochDay = 42),
            ReviewCard(1002, lapses = 2, repetitions = 1, dueEpochDay = 34),
            ReviewCard(1003, lapses = 1, dueEpochDay = 34),
            ReviewCard(1004), ReviewCard(1006, lapses = 1)).associateBy { it.verseId }
        assertEquals(listOf(2, 0), recoveryPositions(range, cards))
    }

    @Test fun calendarDatesRespectLeapDaysAndRejectMissingOrDamagedRecords() {
        val day = LocalDate.of(2024, 2, 28).toEpochDay()
        val fresh = ReviewCard(1001)
        assertNull(reviewDate(fresh))
        assertNull(reviewDate(fresh.copy(repetitions = 1, dueEpochDay = Long.MAX_VALUE)))
        assertEquals("2024-02-29", reviewDate(HifzScheduler.grade(fresh, RecallGrade.GOOD, day)))
        assertEquals("2024-02-28", reviewDate(HifzScheduler.grade(fresh, RecallGrade.AGAIN, day)))
    }

    @Test fun pageLinkRequiresAdjacentVerseWithinSameChapter() {
        val v = VerifiedVerse(2, 5, "fixture")
        val next = v.copy(verse = 6)
        assertEquals(next, pageContinuation(v, true, next))
        assertNull(pageContinuation(v, false, next))
        assertNull(pageContinuation(v, true, next.copy(chapter = 3)))
        assertNull(pageContinuation(v, true, next.copy(verse = 7)))
        assertNull(pageContinuation(v, true, null))
    }

    @Test fun assistanceAndBridgeAreVisibleWithoutChangingTheObservation() {
        val attempt = RecallObservation(42, RecallGrade.HARD, 1, true, DifficultyTag.NONE, PracticeKind.BRIDGE)
        assertEquals("ربط • صعب • كشف وتلميح", attemptSummary(attempt))
        assertEquals("ربط • صعب • تلميح", attemptSummary(attempt.copy(exposed = false)))
        assertEquals("ربط • صعب • كشف الإجابة", attemptSummary(attempt.copy(hints = 0)))
        assertEquals("جيد • دون مساعدة", attemptSummary(attempt.copy(grade = RecallGrade.GOOD,
            hints = 0, exposed = false, kind = PracticeKind.RECALL)))
    }
}
