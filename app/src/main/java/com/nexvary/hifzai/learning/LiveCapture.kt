package com.nexvary.hifzai.learning

import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

internal data class LiveUpdate(
    val seconds: Long = 0,
    val position: ReaderPosition? = null,
    val gaps: Long = 0,
    val elapsedMs: Long = 0,
    val notice: String = "بانتظار أول مقطع",
    val finished: Boolean = false
)

/** Runs on the engine's serial executor. Only the reader thread touches incoming PCM. */
internal fun followCapture(
    locator: ChapterLocator,
    read: (ShortArray, Int) -> Int, stopInput: () -> Unit,
    stopping: () -> Boolean, cancelled: () -> Boolean,
    decode: (FloatArray) -> String?, update: (LiveUpdate) -> Unit
): LiveUpdate? {
    val box = LiveMailbox()
    val interrupted = AtomicBoolean()
    val abort = AtomicBoolean()
    val reader = thread(name = "RecitationInput") {
        try {
            if (!streamPcm({ stopping() || abort.get() }, read, box::offer)) interrupted.set(true)
        } catch (_: Throwable) {
            interrupted.set(true)
        } finally {
            runCatching { stopInput() }
            box.finish()
        }
    }
    var latest = LiveUpdate(notice = "لم يكتمل مقطع صوتي")
    var lastMatch: LiveUpdate? = null
    try {
        while (!cancelled()) {
            val part = box.next() ?: break
            try {
                if (cancelled() || interrupted.get()) break
                val started = System.nanoTime()
                val usable = AudioInputGate.usable(part.pcm)
                val draft = if (usable) decode(part.pcm) else null
                if (cancelled() || interrupted.get()) break
                val position = draft?.let(locator::locate)
                val notice = when {
                    !usable -> "صوت منخفض أو مقطع قصير"
                    draft == null -> "تعذّر التفريغ أو انخفضت الثقة"
                    position == null -> "لا توجد عبارة ختامية مميّزة في السورة"
                    part.forced -> "حدّ المقطع غير مؤكد"
                    else -> "تطابق تقريبي في نهاية المقطع"
                }
                latest = LiveUpdate(part.endSample / AudioInputGate.SAMPLE_RATE, position,
                    box.gaps, (System.nanoTime() - started) / 1_000_000, notice)
                if (position != null) lastMatch = latest
                if (!stopping()) update(latest)
            } finally { part.pcm.fill(0f) }
        }
        return if (interrupted.get()) null else (lastMatch ?: latest).copy(finished = true, gaps = box.gaps)
    } finally {
        abort.set(true)
        runCatching { stopInput() }
        try { reader.join() } finally { box.wipe() }
    }
}
