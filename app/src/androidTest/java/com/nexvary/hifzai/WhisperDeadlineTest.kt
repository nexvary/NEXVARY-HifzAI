package com.nexvary.hifzai

import android.content.*
import android.os.*
import androidx.test.platform.app.InstrumentationRegistry
import com.nexvary.hifzai.learning.WhisperWorkerService
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class WhisperDeadlineTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext
    private fun stall(cancel: Boolean) {
        val bound = CountDownLatch(1)
        val dead = CountDownLatch(1)
        lateinit var remote: IBinder
        val link = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                remote = service
                bound.countDown()
            }
            override fun onServiceDisconnected(name: ComponentName) = Unit
        }
        assertTrue(app.bindService(Intent(app, WhisperWorkerService::class.java), link, Context.BIND_AUTO_CREATE))
        var attached = true
        try {
            assertTrue(bound.await(20, TimeUnit.SECONDS))
            remote.linkToDeath({ dead.countDown() }, 0)
            val data = Parcel.obtain()
            val reply = Parcel.obtain()
            try {
                data.writeInt(16000)
                data.writeLong(if (cancel) 60000 else 1000)
                assertTrue(remote.transact(WhisperWorkerService.BEGIN, data, reply, 0))
                reply.readException()
            } finally { data.recycle(); reply.recycle() }
            // Never send PCM. A stalled sender must not leave a worker resident.
            val start = SystemClock.elapsedRealtime()
            if (cancel) { app.unbindService(link); attached = false }
            assertTrue(dead.await(8, TimeUnit.SECONDS))
            val elapsed = SystemClock.elapsedRealtime() - start
            println("Whisper stalled worker cancel=$cancel elapsedMs=$elapsed")
            assertFalse(remote.isBinderAlive)
        } finally { if (attached) app.unbindService(link) }
    }
    @Test fun timeoutReclaimsWorker() = stall(false)
    @Test fun cancellationReclaimsWorkerBeforeDeadline() = stall(true)
}
