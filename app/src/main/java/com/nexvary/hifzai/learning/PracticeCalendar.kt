package com.nexvary.hifzai.learning

data class PracticeDay(val day: Long, val attempts: Int, val independent: Int, val hints: Int,
                       val reveals: Int, val due: Int)

/** Retained self-reports and currently scheduled dates. No invented historical dues. */
object PracticeCalendar {
    fun days(history: List<RecallObservation>, cards: Collection<ReviewCard>, today: Long): List<PracticeDay> {
        val recent = history.filter { it.epochDay in today - 29..today }.groupBy { it.epochDay }
        val due = cards.asSequence().filter { it.repetitions > 0 || it.lapses > 0 }
            .groupingBy { maxOf(today, it.dueEpochDay) }.eachCount()
        return (-29L..29L).map { offset ->
            val day = today + offset
            val events = recent[day].orEmpty()
            PracticeDay(day, events.size, events.count { !it.exposed && it.hints == 0 &&
                (it.grade == RecallGrade.GOOD || it.grade == RecallGrade.EASY) },
                events.count { it.hints > 0 }, events.count { it.exposed }, due[day] ?: 0)
        }
    }

    /** Nominal capacity, not a promise of new material or repeat scheduling. */
    fun capacity(goal: LearningGoal, days: Int): Pair<Int, Int> {
        require(days in 1..31)
        return (if (goal.mode == StudyMode.REVIEW_ONLY) 0 else goal.newVerses * days) to
            (if (goal.mode == StudyMode.NEW_ONLY) 0 else goal.reviews * days)
    }
}
