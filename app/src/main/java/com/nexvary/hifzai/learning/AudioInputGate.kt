package com.nexvary.hifzai.learning

/** Resource/silence guard, NOT a validated voice-activity or recitation classifier. */
object AudioInputGate {
    const val SAMPLE_RATE = 16000
    const val MAX_SAMPLES = 30 * SAMPLE_RATE
    fun usable(samples: FloatArray, count: Int = samples.size): Boolean {
        if (count !in 8000..MAX_SAMPLES || count > samples.size) return false
        var energy = 0.0
        for (i in 0 until count) {
            val sample = samples[i]
            if (!sample.isFinite() || sample !in -1f..1f) return false
            energy += sample.toDouble()*sample
        }
        return kotlin.math.sqrt(energy/count) >= 0.005
    }
}

/** Aggregate energy only, never a speech, fluency or tajweed judgement. */
internal data class SignalWindow(val startMs: Int, val endMs: Int, val quietGaps: Int)

internal fun signalWindow(samples: FloatArray, count: Int): SignalWindow? {
    require(count in 0..minOf(samples.size, AudioInputGate.MAX_SAMPLES))
    val frame = AudioInputGate.SAMPLE_RATE / 50
    var first = -1
    var last = -1
    var gaps = 0
    // Use complete 20 ms frames only. Ignore quiet edges and any unused buffer tail.
    for (index in 0 until count / frame) {
        var energy = 0.0
        for (i in index * frame until (index + 1) * frame) {
            val value = samples[i].toDouble()
            if (value !in -1.0..1.0) return null
            energy += value * value
        }
        if (energy >= frame * 0.005 * 0.005) {
            if (first < 0) first = index
            if (last >= 0 && index - last - 1 >= 100) gaps++
            last = index
        }
    }
    return if (first < 0) null else SignalWindow(first * 20, (last + 1) * 20, gaps)
}
