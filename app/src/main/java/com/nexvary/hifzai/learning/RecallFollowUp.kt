package com.nexvary.hifzai.learning

/** One starting point per verse in the retained window, never an inferred lifetime start. */
data class RecallCheckpoint(val days: Int, val eligible: Int, val observed: Int, val independent: Int) {
    val missing get() = eligible - observed
    val percent get() = if (observed == 0) null else independent * 100 / observed
}
data class PracticeTarget(val id: Int, val difficultDays: Int, val observedDays: Int,
                          val lastDay: Long, val difficulty: DifficultyTag)
data class RecallFollowUp(val checkpoints: List<RecallCheckpoint>, val targets: List<PracticeTarget>,
                          val dueToday: List<Int>) {
    companion object {
        private fun RecallObservation.independent() = !exposed && hints == 0 &&
            (grade == RecallGrade.GOOD || grade == RecallGrade.EASY)

        fun from(history: Map<Int, List<RecallObservation>>, today: Long): RecallFollowUp {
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
                .thenBy { it.lastDay }.thenBy { it.id }), due.sorted())
        }
    }
}
