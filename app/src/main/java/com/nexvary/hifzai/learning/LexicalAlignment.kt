package com.nexvary.hifzai.learning

enum class WordEditKind { MATCH, OMITTED, INSERTED, SUBSTITUTED }
data class WordEdit(val kind: WordEditKind, val referenceIndex: Int?, val heardIndex: Int?)
data class LexicalAlignment(
    val edits: List<WordEdit>,
    val referenceWords: Int,
    val possibleRepetitions: List<Int> = emptyList(),
) {
    val omissions get() = edits.count { it.kind == WordEditKind.OMITTED }
    val insertions get() = edits.count { it.kind == WordEditKind.INSERTED }
    val substitutions get() = edits.count { it.kind == WordEditKind.SUBSTITUTED }
    val distance get() = omissions + insertions + substitutions
}

/** Derived experimental word positions only; never changes, grades or renders Quran text. */
object LexicalAligner {
    private val punctuation = Regex("[\\p{P}\\p{S}]")

    fun align(reference: String, heard: String): LexicalAlignment {
        require(reference.length <= 20_000 && heard.length <= 20_000)
        val a = words(reference); val b = words(heard)
        require(a.size <= 512 && b.size <= 512)
        // Unit edit costs and the 512-token bound keep every cell in 0..512.
        val distance = Array(a.size + 1) { ShortArray(b.size + 1) }
        for (i in 0..a.size) distance[i][0] = i.toShort()
        for (j in 0..b.size) distance[0][j] = j.toShort()
        for (i in 1..a.size) {
            val previous = distance[i - 1]
            val row = distance[i]
            val word = a[i - 1]
            for (j in 1..b.size) {
                row[j] = if (word == b[j - 1]) previous[j - 1]
                    else (1 + minOf(previous[j].toInt(), row[j - 1].toInt(), previous[j - 1].toInt())).toShort()
            }
        }
        val result = mutableListOf<WordEdit>()
        var i = a.size; var j = b.size
        while (i > 0 || j > 0) {
            when {
                i > 0 && j > 0 && a[i-1] == b[j-1] && distance[i][j].toInt() == distance[i-1][j-1].toInt() -> {
                    result += WordEdit(WordEditKind.MATCH, --i, --j)
                }
                i > 0 && j > 0 && distance[i][j].toInt() == distance[i-1][j-1] + 1 -> {
                    result += WordEdit(WordEditKind.SUBSTITUTED, --i, --j)
                }
                i > 0 && distance[i][j].toInt() == distance[i-1][j] + 1 -> {
                    result += WordEdit(WordEditKind.OMITTED, --i, null)
                }
                else -> result.add(WordEdit(WordEditKind.INSERTED, null, --j))
            }
        }
        val edits = result.reversed()
        val possibleRepetitions = edits.mapNotNull { edit ->
            if (edit.kind != WordEditKind.INSERTED) return@mapNotNull null
            val at = checkNotNull(edit.heardIndex)
            at.takeIf { b.getOrNull(at - 1) == b[at] || b.getOrNull(at + 1) == b[at] }
        }
        return LexicalAlignment(edits, a.size, possibleRepetitions)
    }

    internal fun inspectDraft(reference: String, draft: String): LexicalAlignment? {
        if (draft.length > 20_000) return null
        val result = try {
            align(reference, draft.replace(punctuation, " "))
        } catch (_: IllegalArgumentException) {
            return null
        }
        // Conservative display heuristic only, never a calibrated confidence score.
        val matches = result.edits.count { it.kind == WordEditKind.MATCH }
        val longer = maxOf(result.referenceWords, result.referenceWords + result.insertions - result.omissions)
        if (matches == 0 || matches * 2 < longer) return null
        // A prefix or suffix is not evidence of a learner omission. Require both anchors.
        val anchored = result.edits.filter { it.referenceIndex != null }
        if (anchored.first().kind != WordEditKind.MATCH || anchored.last().kind != WordEditKind.MATCH) return null
        // A repeated closing phrase can align a clipped prefix to the wrong occurrence.
        if (result.omissions > 0) {
            val ref = words(reference)
            val heard = words(draft.replace(punctuation, " "))
            if (heard.size < ref.size && ref.take(heard.size) == heard) return null
            val tail = ref.takeLast(2)
            if (ref.dropLast(1).windowed(tail.size).contains(tail)) return null
            for (edit in anchored) if (edit.kind == WordEditKind.OMITTED) {
                val at = checkNotNull(edit.referenceIndex)
                if (ref[at] == ref.getOrNull(at - 1) || ref[at] == ref.getOrNull(at + 1)) return null
            }
        }
        return result
    }

    private fun words(text: String) = QuranSearchIndex.normalize(text).trim()
        .split(' ').filter { it.isNotEmpty() }
}
