package com.nexvary.hifzai.learning

import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal data class ReaderPosition(val chapter: Int, val verse: Int, val word: Int)

/** Post-decode lookup only. Neither reference nor location is passed into Whisper. */
internal class ChapterLocator(verses: List<VerifiedVerse>, source: (VerifiedVerse) -> String) {
    private val tokens = mutableListOf<String>()
    private val positions = mutableListOf<ReaderPosition>()
    private val punctuation = Regex("[\\p{P}\\p{S}]")

    init {
        for (verse in verses) {
            val text = QuranSearchIndex.normalize(source(verse)).trim()
            text.split(' ').filter { it.isNotEmpty() }.forEachIndexed { i, word ->
                tokens.add(word)
                positions.add(ReaderPosition(verse.chapter, verse.verse, i + 1))
            }
        }
    }

    fun locate(draft: String): ReaderPosition? {
        if (draft.length !in 1..2000) return null
        val words = QuranSearchIndex.normalize(draft.replace(punctuation, " ")).trim().split(' ')
        // Require a unique exact suffix. More context may disambiguate a repeated refrain.
        for (size in 4..minOf(12, words.size)) {
            var match = -1
            var repeated = false
            for (end in size - 1 until tokens.size) {
                if (tokens[end] != words.last()) continue
                if ((1 until size).any { tokens[end - it] != words[words.lastIndex - it] }) continue
                if (match >= 0) { repeated = true; break }
                match = end
            }
            if (match < 0) return null
            if (!repeated) return positions[match]
        }
        return null
    }
}

internal data class LivePart(val pcm: FloatArray, val endSample: Long, val forced: Boolean)

/** One producer, one consumer. The callback takes ownership of each PCM array. */
internal fun streamPcm(
    stopping: () -> Boolean,
    read: (ShortArray, Int) -> Int,
    offer: (LivePart) -> Unit
): Boolean {
    val rate = AudioInputGate.SAMPLE_RATE
    val frame = ShortArray(rate / 50)
    val block = FloatArray(rate * 16)
    var used = 0
    var total = 0L
    var quiet = 0
    fun flush(forced: Boolean) {
        if (used > 0) offer(LivePart(block.copyOf(used), total, forced))
        block.fill(0f, 0, used)
        used = 0
        quiet = 0
    }
    try {
        while (!stopping()) {
            val requested = minOf(frame.size, block.size - used)
            val n = read(frame, requested)
            if (n !in 1..requested) {
                if (!stopping()) return false
                break
            }
            var energy = 0.0
            for (i in 0 until n) {
                val value = frame[i] / 32768f
                block[used++] = value
                energy += value * value
            }
            total += n
            quiet = if (energy < n * 0.002 * 0.002) quiet + n else 0
            val pause = quiet >= rate * 2 / 5
            if (used == block.size || (used >= rate * 8 && pause)) flush(!pause)
        }
        flush(false)
        return true
    } finally {
        frame.fill(0)
        block.fill(0f)
    }
}

/** At most one pending window. Slow decoders cannot accumulate microphone history. */
internal class LiveMailbox {
    private val queue = ArrayBlockingQueue<LivePart>(1)
    private val dropped = AtomicLong()
    private val done = AtomicBoolean()
    val gaps get() = dropped.get()
    fun offer(part: LivePart) {
        if (!queue.offer(part)) {
            queue.poll()?.let { it.pcm.fill(0f); dropped.incrementAndGet() }
            check(queue.offer(part))
        }
    }
    fun finish() { done.set(true) }
    fun next(): LivePart? {
        while (!done.get() || queue.isNotEmpty()) queue.poll(100, TimeUnit.MILLISECONDS)?.let { return it }
        return null
    }
    fun wipe() { queue.poll()?.pcm?.fill(0f) }
}
