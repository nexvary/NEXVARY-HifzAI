package com.nexvary.hifzai.learning

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** Captures bounded windows of PCM in RAM, transcribes locally, never persists or grades it. */
internal class LocalTranscription(context: Context, private val changed: (State) -> Unit) {
    sealed class State {
        data object Idle : State()
        data object Preparing : State()
        data object Recording : State()
        data class Following(val update: LiveUpdate) : State()
        data class Processing(val part: Int = 1, val total: Int = 1) : State()
        data class Unable(val reason: String) : State()
        data class Draft(val text: String, val processingMillis: Long, val signal: SignalWindow?) : State()
    }
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private val generation = AtomicInteger(0)
    @Volatile private var stopCapture = false
    @Volatile private var recorder: AudioRecord? = null
    private var request: WhisperRequest? = null
    @Volatile private var closed = false

    private fun emit(id: Int, value: State) { main.post {
        if (!closed && generation.get()==id) changed(value)
    } }
    @Synchronized fun start(longCapture: Boolean = false, follow: (() -> ChapterLocator)? = null) {
        if (closed) return
        // Cancel stops the previous capture. The serial worker releases its recorder
        // before starting a replacement, even when the user retries immediately.
        cancel()
        if (app.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            changed(State.Unable("يلزم إذن الميكروفون لهذا التسميع المحلي")); return
        }
        val manager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
        if (manager.isLowRamDevice || memory.availMem < 512L*1024*1024) {
            changed(State.Unable("الذاكرة المتاحة لا تكفي لتشغيل النموذج بأمان الآن")); return
        }
        val id = generation.incrementAndGet()
        stopCapture = false
        changed(State.Preparing)
        worker.execute {
            if (generation.get() != id) return@execute
            var samples: FloatArray? = null
            var active: AudioRecord? = null
            try {
                val locator = follow?.invoke()
                if (generation.get() != id) return@execute
                val minimum = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                check(minimum > 0)
                val input = AudioRecord.Builder().setAudioSource(MediaRecorder.AudioSource.MIC)
                    .setAudioFormat(AudioFormat.Builder().setSampleRate(16000)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                    .setBufferSizeInBytes(maxOf(minimum,4096)).build()
                active = input
                check(input.state == AudioRecord.STATE_INITIALIZED)
                recorder = input
                if (generation.get()!=id) return@execute
                if (stopCapture) { emit(id,State.Unable("التسجيل قصير جدًا للتفريغ")); return@execute }
                input.startRecording()
                check(input.recordingState == AudioRecord.RECORDSTATE_RECORDING)
                if (locator != null) {
                    emit(id, State.Following(LiveUpdate()))
                    var second = false
                    var reuseUntil = 0L
                    val summary = followCapture(locator,
                        read = { chunk, n -> input.read(chunk, 0, n, AudioRecord.READ_BLOCKING) },
                        stopInput = { input.stop() },
                        stopping = { stopCapture || generation.get() != id },
                        cancelled = { generation.get() != id },
                        decode = decode@{ pcm ->
                            val job = synchronized(this) {
                                if (generation.get() != id || closed) return@decode null
                                if (second && SystemClock.elapsedRealtime() >= reuseUntil) {
                                    request?.cancel()
                                    request = null
                                    second = false
                                }
                                request ?: WhisperRequest(app).also { request = it }
                            }
                            val started = SystemClock.elapsedRealtime()
                            val bytes = job.run(pcm, pcm.size, more = !second)
                            reuseUntil = started + WhisperWorkerService.LIMIT_MS - 5000
                            val text = try { bytes?.toString(Charsets.UTF_8)?.trim() }
                                finally { bytes?.fill(0) }
                            second = !second && !text.isNullOrBlank() && text.length <= 2000
                            if (!second) {
                                job.cancel()
                                synchronized(this) { if (request === job) request = null }
                            }
                            text?.takeIf { it.isNotEmpty() && it.length <= 2000 }
                        },
                        update = { emit(id, State.Following(it)) })
                    emit(id, if (summary == null) State.Unable("انقطع تسجيل الميكروفون. توقفت المتابعة.")
                        else State.Following(summary))
                    return@execute
                }
                val buffer = FloatArray(if (longCapture) LONG_CAPTURE else AudioInputGate.MAX_SAMPLES)
                samples = buffer
                emit(id, State.Recording)
                val count = readLocalPcm(buffer, shouldStop = { stopCapture || generation.get() != id }) { chunk, length ->
                    input.read(chunk, 0, length, AudioRecord.READ_BLOCKING)
                }
                runCatching { input.stop() }; input.release(); active = null; recorder = null
                if (generation.get()!=id) return@execute
                val signal = count?.let { signalWindow(buffer, it) }
                val reason = when (captureEnd(count, buffer.size, stopCapture, signal)) {
                    CaptureEnd.LIMIT -> "بلغ التسجيل الحد الزمني وقد تكون التلاوة مبتورة. لن تُعرض فروق. جرّب مقطعًا أقصر."
                    CaptureEnd.INTERRUPTED -> "انقطع تسجيل الميكروفون. أعد المحاولة."
                    CaptureEnd.SHORT -> "التسجيل غير مكتمل. سجّل نصف ثانية على الأقل."
                    CaptureEnd.QUIET -> "لم يظهر نشاط صوتي كافٍ. تحقق من الميكروفون."
                    CaptureEnd.USER -> null
                }
                if (reason != null) { emit(id, State.Unable(reason)); return@execute }
                val ends = captureEnds(buffer, checkNotNull(count))
                if (ends == null) {
                    emit(id, State.Unable("تعذّر فصل التسجيل بأمان. جرّب وقفة أوضح قرب المنتصف في مكان هادئ."))
                    return@execute
                }
                val processingStarted = SystemClock.elapsedRealtime()
                var from = 0
                val parts = mutableListOf<String>()
                val job = synchronized(this) {
                    if (generation.get() != id || closed) return@execute
                    WhisperRequest(app).also { request = it }
                }
                for ((index, end) in ends.withIndex()) {
                    emit(id, State.Processing(index + 1, ends.size))
                    val started = SystemClock.elapsedRealtime()
                    val bytes = try { job.run(buffer, end - from, offset = from, more = index < ends.lastIndex) }
                        finally {
                            buffer.fill(0f, from, end)
                        }
                    val draft = try { bytes?.toString(Charsets.UTF_8)?.trim() } finally { bytes?.fill(0) }
                    if (generation.get() != id) return@execute
                    if (SystemClock.elapsedRealtime() - started >= WhisperWorkerService.LIMIT_MS) {
                        emit(id, State.Unable("انتهت مهلة التفريغ. جرّب تسجيلًا أقصر.")); return@execute
                    }
                    if (draft == null) {
                        emit(id, State.Unable("تعذّر تشغيل التعرّف للمقطع ${index + 1}. جرّب تسجيلًا أقصر."))
                        return@execute
                    }
                    if (draft.isBlank() || draft.length > 2000) {
                        emit(id, State.Unable("لم ينجح التفريغ بثقة كافية للمقطع ${index + 1}. لن نقارن تسجيلًا ناقصًا."))
                        return@execute
                    }
                    parts.add(draft)
                    from = end
                }
                emit(id, State.Draft(parts.joinToString(" "), SystemClock.elapsedRealtime() - processingStarted, signal))
            } catch (_: Throwable) {
                // Native loading/resource failures are not a successful assessment.
                emit(id,State.Unable("غير قادر على التأكد؛ تعذر تشغيل التفريغ المحلي على هذا الجهاز"))
            } finally {
                synchronized(this) {
                    request?.cancel()
                    request = null
                }
                runCatching { active?.stop() }; active?.release(); recorder = null; samples?.fill(0f)
            }
        }
    }
    fun finishCapture() { stopCapture = true; runCatching { recorder?.stop() } }
    @Synchronized fun cancel() {
        generation.incrementAndGet(); stopCapture = true
        runCatching { recorder?.stop() }
        request?.cancel()
    }
    @Synchronized fun close() { cancel(); closed = true; worker.shutdown() }
}
