package com.nexvary.hifzai.learning

/** A failed blocking read invalidates the capture unless the caller requested a stop. */
internal fun readLocalPcm(
    output: FloatArray,
    shouldStop: () -> Boolean,
    read: (ShortArray, Int) -> Int,
): Int? {
    val chunk = ShortArray(2048)
    var count = 0
    try {
        while (count < output.size && !shouldStop()) {
            val requested = minOf(chunk.size, output.size - count)
            val received = read(chunk, requested)
            if (received !in 1..requested) return if (shouldStop()) count else null
            repeat(received) { index -> output[count++] = chunk[index] / 32768f }
        }
        return count
    } finally {
        chunk.fill(0)
    }
}

internal const val LONG_CAPTURE = 55 * AudioInputGate.SAMPLE_RATE

/** Exclusive endpoints. Never join overlapping hypotheses or force a cut through speech. */
internal fun captureEnds(pcm: FloatArray, count: Int): List<Int>? {
    require(count in 0..minOf(pcm.size, LONG_CAPTURE))
    val limit = AudioInputGate.MAX_SAMPLES
    if (count <= limit) return listOf(count)
    val frame = AudioInputGate.SAMPLE_RATE / 50
    val earliest = maxOf(count - limit, 10 * AudioInputGate.SAMPLE_RATE)
    var quiet = 0
    var best = -1
    for (i in 0 until count / frame) {
        var power = 0.0
        for (j in i * frame until (i + 1) * frame) {
            val sample = pcm[j].toDouble()
            if (sample !in -1.0..1.0) return null
            power += sample * sample
        }
        quiet = if (power < frame * 0.002 * 0.002) quiet + 1 else 0
        if (quiet < 20) continue
        val cut = (i + 1 - 10) * frame
        if (cut in earliest..limit && (best < 0 ||
                kotlin.math.abs(cut - count / 2) < kotlin.math.abs(best - count / 2))) best = cut
    }
    return if (best < 0) null else listOf(best, count)
}

internal enum class CaptureEnd { USER, LIMIT, INTERRUPTED, SHORT, QUIET }

internal fun captureEnd(count: Int?, capacity: Int, stopped: Boolean, signal: SignalWindow?): CaptureEnd = when {
    count == null -> CaptureEnd.INTERRUPTED
    count >= capacity -> CaptureEnd.LIMIT
    !stopped -> CaptureEnd.INTERRUPTED
    count < 8000 -> CaptureEnd.SHORT
    signal == null -> CaptureEnd.QUIET
    else -> CaptureEnd.USER
}
