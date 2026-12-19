package com.nexvary.hifzai.learning

import org.junit.Assert.*
import org.junit.Test

class SignalWindowTest {
    @Test fun ignoresQuietEdgesAndUncapturedTail() {
        val pcm = FloatArray(320 * 400)
        for (frame in listOf(110, 211, 311, 399)) pcm.fill(0.1f, frame * 320, (frame + 1) * 320)
        assertEquals(SignalWindow(2200, 6240, 1), signalWindow(pcm, 399 * 320))
    }

    @Test fun silenceAndIncompleteFramesGiveNoTiming() {
        assertNull(signalWindow(FloatArray(8000), 8000))
        assertNull(signalWindow(FloatArray(319) { 0.5f }, 319))
        assertNull(signalWindow(FloatArray(320) { Float.NaN }, 320))
    }
}
