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
