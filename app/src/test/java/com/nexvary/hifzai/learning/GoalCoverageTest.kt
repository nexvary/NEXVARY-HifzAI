package com.nexvary.hifzai.learning

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class GoalCoverageTest {
    private val corpus by lazy { QuranCorpus.parse(File("src/main/assets/quran/uthmani-v1.1.txt").readText(),
        File("src/main/assets/quran/surah-metadata.txt").readText()) }
    private val goal = StudySchedule(GoalUnit.VERSE,1001,1007,5,1)
    private val success = RecallObservation(5,RecallGrade.GOOD,0,false,DifficultyTag.NONE,PracticeKind.RECALL)
    @Test fun catchUpIsOneContiguousGapAndLaterWorkCountsOnce() {
        val result = GoalCoverage.measure(goal,corpus,8,mapOf(
            1001 to listOf(success,success),1004 to listOf(success.copy(hints=1)),
            1005 to listOf(success.copy(kind=PracticeKind.BRIDGE)),1007 to listOf(success.copy(epochDay=8))))
        assertEquals(GoalCoverage(7,4,2,3,corpus.chapter(1).subList(1,3)),result)
    }
    @Test fun todayIsNotLateAndUnrelatedRecordsAreExcluded() {
        val history = mapOf(1001 to listOf(success.copy(epochDay=4),success.copy(epochDay=7),
            success.copy(kind=null)),1002 to listOf(success.copy(exposed=true)))
        assertEquals(GoalCoverage(7,1,0,0,emptyList()),GoalCoverage.measure(goal,corpus,5,history))
        val later = GoalCoverage.measure(goal.copy(days=7),corpus,8,emptyMap())
        assertEquals(3,later.overdue)
        assertEquals(listOf(1001),later.catchUp.map { it.id })
    }
    @Test fun crossChapterAndRollingLimit() {
        val log = listOf(success) + List(30) { success.copy(kind=PracticeKind.READ) }
        val result = GoalCoverage.measure(goal.copy(firstId=1007,lastId=2002),corpus,6,mapOf(1007 to log))
        assertEquals(listOf(1007,2001,2002),result.catchUp.map { it.id })
    }
}
