package com.nexvary.hifzai.learning

/** One starting point per verse in the retained window, never an inferred lifetime start. */
data class RecallCheckpoint(val days: Int, val eligible: Int, val observed: Int, val independent: Int) {
    val missing get() = eligible - observed
    val percent get() = if (observed == 0) null else independent * 100 / observed
}
data class PracticeTarget(val id: Int, val difficultDays: Int, val observedDays: Int,
                          val lastDay: Long, val difficulty: DifficultyTag)
data class RecallCohort(val month: java.time.YearMonth, val size: Int, val points: List<RecallCheckpoint>)

private class CohortCounter(val month: java.time.YearMonth) {
    private val days = listOf(30, 60, 90)
    private val points = days.map { RecallCheckpoint(it, 0, 0, 0) }.toMutableList()
    private var count = 0
    fun add(age: Long, outcome: (Int) -> Boolean?) {
        count++
        days.forEachIndexed { index, gap ->
            if (age >= gap) {
                val point = points[index]
                val value = outcome(gap)
                points[index] = point.copy(eligible = point.eligible + 1,
                    observed = point.observed + if (value != null) 1 else 0,
                    independent = point.independent + if (value == true) 1 else 0)
            }
        }
    }
    fun result() = RecallCohort(month, count, points.toList())
}

data class RecallFollowUp(val checkpoints: List<RecallCheckpoint>, val targets: List<PracticeTarget>,
                          val dueToday: List<Int>, val cohorts: List<RecallCohort> = emptyList()) {
    companion object {
        private fun RecallObservation.independent() = !exposed && hints == 0 &&
            (grade == RecallGrade.GOOD || grade == RecallGrade.EASY)

        fun from(history: Map<Int, List<RecallObservation>>, today: Long): RecallFollowUp {
            val groups = sortedMapOf<java.time.YearMonth, CohortCounter>()
            val intervals = listOf(1, 7, 14)
            val eligible = IntArray(3)
            val observed = IntArray(3)
            val success = IntArray(3)
            val due = mutableListOf<Int>()
            val targets = mutableListOf<PracticeTarget>()
            for ((id, items) in history) {
                val first = sortedMapOf<Long, RecallObservation>()
                for (event in items.takeLast(30)) {
                    if (event.epochDay !in 0..today || event.kind != PracticeKind.RECALL) continue
                    first.putIfAbsent(event.epochDay, event)
                }
                val recent = first.values.toList().takeLast(5)
                val difficult = recent.filterNot { it.independent() }
                if (difficult.size >= 2 && recent.takeLast(2).any { !it.independent() }) {
                    targets += PracticeTarget(id, difficult.size, recent.size, recent.last().epochDay,
                        difficult.last().difficulty)
                }
                val anchor = first.values.firstOrNull { it.independent() }?.epochDay ?: continue
                if (anchor > java.time.LocalDate.MAX.toEpochDay()) continue
                val month = java.time.YearMonth.from(java.time.LocalDate.ofEpochDay(anchor))
                groups.getOrPut(month) { CohortCounter(month) }.add(today - anchor) { gap ->
                    val result = first[anchor + gap]
                    if (result == null && today - anchor == gap.toLong()) due += id
                    result?.independent()
                }
                intervals.forEachIndexed { i, gap ->
                    if (today - anchor >= gap) {
                        eligible[i]++
                        val result = first[anchor + gap]
                        if (result != null) {
                            observed[i]++
                            if (result.independent()) success[i]++
                        } else if (today - anchor == gap.toLong()) due += id
                    }
                }
            }
            return RecallFollowUp(intervals.mapIndexed { i, gap ->
                RecallCheckpoint(gap, eligible[i], observed[i], success[i])
            }, targets.sortedWith(compareByDescending<PracticeTarget> { it.difficultDays }
                .thenBy { it.lastDay }.thenBy { it.id }), due.sorted(), groups.values.reversed().map { it.result() })
        }
    }
}
