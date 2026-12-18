package com.nexvary.hifzai.learning

enum class GoalUnit(val label: String) { VERSE("آيات"), PAGE("صفحات"), JUZ("أجزاء") }

/** Inclusive canonical addresses. Split a selected goal into contiguous, balanced daily portions. */
data class StudySchedule(val unit: GoalUnit, val firstId: Int, val lastId: Int,
    val starts: Long, val days: Int) {
    init {
        require(firstId > 0 && lastId >= firstId && starts in 0L..365241780441L && days in listOf(1, 7, 30))
    }
    fun portion(corpus: QuranCorpus, day: Int): List<VerifiedVerse> {
        require(day in 1..days)
        val first = corpus.verses.binarySearchBy(firstId) { it.id }
        val last = corpus.verses.binarySearchBy(lastId) { it.id }
        require(first >= 0 && last >= first)
        val size = last - first + 1
        val base = size / days
        val extra = size % days
        val offset = first + (day - 1) * base + minOf(day - 1, extra)
        return corpus.verses.subList(offset, offset + base + if (day <= extra) 1 else 0)
    }

    companion object {
        fun create(corpus: QuranCorpus, partitions: QuranPartitions, unit: GoalUnit,
                   start: Int, count: Int, starts: Long, days: Int): StudySchedule {
            require(count in 1..6236)
            if (unit == GoalUnit.VERSE) {
                val i = corpus.verses.binarySearchBy(start) { it.id }
                require(i >= 0 && i + count <= corpus.verses.size)
                return StudySchedule(unit, start, corpus.verses[i + count - 1].id, starts, days)
            }
            val groups = partitions.ofKind(if (unit == GoalUnit.PAGE) PartitionKind.PAGE else PartitionKind.JUZ)
            require(start in 1..groups.size && count <= groups.size - start + 1)
            return StudySchedule(unit, groups[start - 1].firstId, groups[start + count - 2].lastId, starts, days)
        }
    }
}
