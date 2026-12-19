package com.nexvary.hifzai.learning

import java.time.LocalDate

/** Calendar dates are stored as local days, not midnight offsets. */
internal fun reviewDate(card: ReviewCard): String? {
    if (card.repetitions <= 0 && card.lapses <= 0) return null
    if (card.dueEpochDay !in 1..LocalDate.of(9999, 12, 31).toEpochDay()) return null
    return LocalDate.ofEpochDay(card.dueEpochDay).toString()
}

/** Only unresolved lapses, with the oldest due items first. Never cross range boundaries. */
internal fun recoveryPositions(verses: List<VerifiedVerse>, cards: Map<Int, ReviewCard>): List<Int> =
    verses.indices.filter { at ->
        val card = cards[verses[at].id]
        card != null && card.lapses > 0 && card.repetitions == 0
    }.sortedWith(compareBy({ cards.getValue(verses[it].id).dueEpochDay }, { it }))

internal fun pageContinuation(current: VerifiedVerse, lastOnPage: Boolean, next: VerifiedVerse?) =
    next?.takeIf { lastOnPage && it.chapter == current.chapter && it.verse == current.verse + 1 }

internal fun attemptSummary(event: RecallObservation): String {
    val mode = when {
        event.exposed && event.hints > 0 -> "كشف وتلميح"
        event.exposed -> "كشف الإجابة"
        event.hints > 0 -> "تلميح"
        else -> "دون مساعدة"
    }
    val grade = when (event.grade) {
        RecallGrade.AGAIN -> "نسيت"
        RecallGrade.HARD -> "صعب"
        RecallGrade.GOOD -> "جيد"
        RecallGrade.EASY -> "سهل"
    }
    val bridge = if (event.kind == PracticeKind.BRIDGE) "ربط • " else ""
    return "$bridge$grade • $mode"
}
