package com.nexvary.hifzai.learning

/** Coverage within a goal window, including work done ahead of schedule. */
data class GoalCoverage(val size: Int, val attempted: Int, val independent: Int,
    val overdue: Int, val catchUp: List<VerifiedVerse>) {
    companion object {
        fun measure(goal: StudySchedule, corpus: QuranCorpus, today: Long,
                    history: Map<Int, List<RecallObservation>>): GoalCoverage {
            val end = today
            var size = 0
            var attempted = 0
            var independent = 0
            var overdue = 0
            val next = mutableListOf<VerifiedVerse>()
            for (day in 1..goal.days) {
                val portion = goal.portion(corpus, day)
                size += portion.size
                var collecting = next.isEmpty()
                for (verse in portion) {
                    val rows = history[verse.id].orEmpty().takeLast(30).filter {
                        it.epochDay in goal.starts..end && (it.kind == PracticeKind.RECALL || it.kind == PracticeKind.BRIDGE)
                    }
                    if (rows.isNotEmpty()) {
                        attempted++
                        if (rows.any { it.kind == PracticeKind.RECALL && !it.exposed && it.hints == 0 &&
                            (it.grade == RecallGrade.GOOD || it.grade == RecallGrade.EASY) }) independent++
                        if (next.isNotEmpty()) collecting = false
                    } else if (goal.starts + day - 1 < today) {
                        overdue++
                        if (collecting) next += verse
                    }
                }
            }
            return GoalCoverage(size, attempted, independent, overdue, next)
        }
    }
}
