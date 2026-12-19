package com.nexvary.hifzai.learning

import kotlin.random.Random

/** Sample without replacement. Store only the positions of this short, ungraded drill. */
internal fun drillPositions(size: Int, random: Random = Random.Default): List<Int> {
    require(size > 0)
    val result = mutableListOf<Int>()
    repeat(minOf(size, 5)) {
        var position = random.nextInt(size - it)
        for (used in result.sorted()) if (position >= used) position++
        result.add(position)
    }
    return result
}

/** Both ends inclusive. A blank end means a single verse. */
internal fun draftRange(start: String, end: String, find: (Int, Int) -> VerifiedVerse?): List<VerifiedVerse>? {
    val first = QuranSearchIndex.address(start) ?: return null
    val last = if (end.isBlank()) first else QuranSearchIndex.address(end) ?: return null
    if (last.first != first.first || last.second - first.second !in 0..2) return null
    return (first.second..last.second).map { find(first.first, it) ?: return null }
}

/** Only an exact opening slice. Never disclose a complete one-word answer. */
internal fun completionCue(text: String): String? {
    val source = text.trim()
    val boundary = source.indexOfFirst { it.isWhitespace() }
    if (boundary <= 0 || QuranSearchIndex.normalize(source.substring(boundary)).isBlank()) return null
    return source.substring(0, boundary)
}
