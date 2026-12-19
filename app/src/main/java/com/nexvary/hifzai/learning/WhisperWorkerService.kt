package com.nexvary.hifzai.learning

import android.app.Service
import android.content.*
import android.os.*
import android.os.Process
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** Private, disposable worker. A stalled native kernel must never trap the reader process. */
internal class WhisperWorkerService : Service() {
    private val main = Handler(Looper.getMainLooper())
    private val busy = AtomicBoolean()
    private val stop = Runnable { terminateWorker() }
    private var samples: FloatArray? = null
    private var offset = 0
    private var session = 0L
    private var awaitingSecond = false
    private var keepForSecond = false
    @Volatile private var owner = 0

    private fun terminateWorker() {
        // Never terminate the hosting reader, even if a manifest merge changed the process.
        if (owner != 0 && owner != Process.myPid() && busy.get()) Process.killProcess(Process.myPid())
    }

    private val endpoint = object : Binder() {
        @Synchronized override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            if (code !in BEGIN..RUN) return super.onTransact(code, data, reply, flags)
            check(getCallingUid() == Process.myUid() && getCallingPid() != Process.myPid())
            val out = requireNotNull(reply)
            when (code) {
                BEGIN -> {
                    val count = data.readInt()
                    val timeout = data.readLong()
                    require(count in 8000..AudioInputGate.MAX_SAMPLES && timeout in 1..LIMIT_MS)
                    keepForSecond = data.readInt() == 1
                    if (awaitingSecond) {
                        check(!keepForSecond && owner == getCallingPid() && busy.get())
                        awaitingSecond = false
                        main.removeCallbacks(stop)
                    } else check(busy.compareAndSet(false, true))
                    owner = getCallingPid()
                    main.postDelayed(stop, timeout)
                    samples = FloatArray(count)
                    offset = 0
                }
                CHUNK -> {
                    check(owner == getCallingPid() && busy.get())
                    val target = checkNotNull(samples)
                    val n = data.readInt()
                    require(n in 1..BLOCK && n <= target.size - offset)
                    repeat(n) { target[offset++] = data.readFloat() }
                }
                RUN -> {
                    check(owner == getCallingPid() && busy.get())
                    val pcm = checkNotNull(samples)
                    try {
                        require(offset == pcm.size && AudioInputGate.usable(pcm))
                        val before = SystemClock.elapsedRealtime()
                        val model = LocalWhisperModel.verifiedFile(applicationContext)
                        val verified = SystemClock.elapsedRealtime()
                        if (session == 0L) session = NativeWhisper.createSession()
                        check(session != 0L)
                        val bytes = NativeWhisper.transcribe(session, model.absolutePath, pcm)
                        try {
                            out.writeNoException()
                            out.writeByteArray(bytes)
                            out.writeLong(verified - before)
                            out.writeLong(SystemClock.elapsedRealtime() - verified)
                            // Process high-water mark, including model loading and JVM.
                            // Missing procfs counters must never invalidate a transcription.
                            val peak = runCatching {
                                java.io.File("/proc/self/status").useLines { lines ->
                                    lines.firstOrNull { it.startsWith("VmHWM:") }
                                        ?.substringAfter(':')?.trim()?.substringBefore(' ')?.toLongOrNull()
                                }
                            }.getOrNull()
                            out.writeLong(peak ?: -1L)
                            awaitingSecond = keepForSecond && bytes != null && bytes.isNotEmpty()
                        } finally { bytes?.fill(0) }
                    } finally {
                        pcm.fill(0f)
                        samples = null
                        // Keep the watchdog armed between parts. Unbind kills an unfinished session.
                        if (!awaitingSecond) {
                            if (session != 0L) {
                                NativeWhisper.release(session)
                                session = 0L
                            }
                            main.removeCallbacks(stop)
                            busy.set(false)
                        }
                    }
                    return true
                }
            }
            out.writeNoException()
            return true
        }
    }
    override fun onBind(intent: Intent): IBinder = endpoint
    override fun onUnbind(intent: Intent): Boolean {
        terminateWorker()
        return false
    }
    override fun onDestroy() {
        terminateWorker()
        super.onDestroy()
    }

    companion object {
        const val BEGIN = IBinder.FIRST_CALL_TRANSACTION
        const val CHUNK = BEGIN + 1
        const val RUN = BEGIN + 2
        const val BLOCK = 8192
        const val LIMIT_MS = 60_000L
    }
}

/** One capture, optionally two sequential parts. Called by a serial background worker. Binding and cancellation are bounded. */
internal class WhisperRequest(private val app: Context) : ServiceConnection {
    data class Timing(val verificationMs: Long, val inferenceMs: Long, val processPeakKiB: Long)
    var timing: Timing? = null
        private set
    private val connected = CountDownLatch(1)
    @Volatile private var endpoint: IBinder? = null
    @Volatile private var cancelled = false
    private var bound = false
    override fun onServiceConnected(name: ComponentName, service: IBinder) {
        endpoint = service
        connected.countDown()
    }
    override fun onServiceDisconnected(name: ComponentName) { connected.countDown() }
    override fun onBindingDied(name: ComponentName) { connected.countDown() }

    @Synchronized fun cancel() {
        cancelled = true
        connected.countDown()
        if (bound) {
            bound = false
            app.unbindService(this)
        }
    }

    private fun send(code: Int, write: (Parcel) -> Unit = {}): ByteArray? {
        check(!cancelled)
        val request = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            write(request)
            check(checkNotNull(endpoint).transact(code, request, reply, 0))
            reply.readException()
            if (code != WhisperWorkerService.RUN) return null
            val bytes = reply.createByteArray()
            timing = Timing(reply.readLong(), reply.readLong(), reply.readLong())
            return bytes
        } finally {
            request.recycle()
            reply.recycle()
        }
    }

    fun run(samples: FloatArray, count: Int, timeout: Long = WhisperWorkerService.LIMIT_MS, offset: Int = 0, more: Boolean = false): ByteArray? {
        require(offset in 0..samples.size && count in 8000..minOf(samples.size - offset, AudioInputGate.MAX_SAMPLES))
        require(timeout in 1..WhisperWorkerService.LIMIT_MS)
        val start = SystemClock.elapsedRealtime()
        try {
            synchronized(this) {
                check(!cancelled)
                if (!bound) {
                    bound = app.bindService(Intent(app, WhisperWorkerService::class.java), this, Context.BIND_AUTO_CREATE)
                    check(bound)
                }
            }
            if (!connected.await(minOf(timeout, 5000L), TimeUnit.MILLISECONDS)) return null
            val remaining = timeout - (SystemClock.elapsedRealtime() - start)
            if (remaining <= 0L) return null
            send(WhisperWorkerService.BEGIN) { it.writeInt(count); it.writeLong(remaining); it.writeInt(if (more) 1 else 0) }
            for (i in 0 until count step WhisperWorkerService.BLOCK) {
                val n = minOf(WhisperWorkerService.BLOCK, count - i)
                send(WhisperWorkerService.CHUNK) { parcel ->
                    parcel.writeInt(n)
                    repeat(n) { parcel.writeFloat(samples[offset + i + it]) }
                }
            }
            val result = send(WhisperWorkerService.RUN)
            if (cancelled || SystemClock.elapsedRealtime() - start >= timeout) {
                result?.fill(0)
                return null
            }
            return result
        } catch (_: Exception) {
            return null
        } finally { if (!more) cancel() }
    }
}
