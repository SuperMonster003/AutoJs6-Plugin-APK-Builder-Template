package org.autojs.plugin.apkbuilder.template.impl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class RemoteBuildHeartbeatTest {

    private data class Step(val step: Int, val title: String)

    private class Recorder {
        val sent: MutableList<Pair<Step, RemoteBuildHeartbeat.Beat?>> = Collections.synchronizedList(arrayListOf())
        fun beats() = synchronized(sent) { sent.filter { it.second != null } }
    }

    private fun heartbeat(recorder: Recorder, clock: () -> Long, intervalMillis: Long = 5_000L) =
        RemoteBuildHeartbeat<Step>(
            stepOf = { it.step },
            send = { progress, beat -> recorder.sent += progress to beat },
            intervalMillis = intervalMillis,
            clock = clock,
        )

    @Test
    fun beatsRepeatTheLastStepAfterTheIntervalWithElapsedTimeAndBytesWritten() {
        var now = 0L
        val recorder = Recorder()
        val heartbeat = heartbeat(recorder, { now })
        val creating = Step(3, "Creating unsigned APK")
        heartbeat.report(creating)
        now = 4_999L
        heartbeat.tick()
        assertTrue("no beat before the interval", recorder.beats().isEmpty())

        val file = File.createTempFile("heartbeat", ".apk")
        try {
            file.writeBytes(ByteArray(1234))
            heartbeat.measure(file)
            now = 5_000L
            heartbeat.tick()
            val (progress, beat) = recorder.beats().single()
            // An older host shows the same progress again: the beat repeats the reported object as it is.
            assertSame(creating, progress)
            assertEquals(RemoteBuildHeartbeat.Beat(5_000L, 5_000L, 1234L), beat)
        } finally {
            file.delete()
        }

        // A new title in the same step keeps counting from the start of the step and forgets the measured file.
        now = 7_000L
        val signing = Step(3, "Processing")
        heartbeat.report(signing)
        now = 11_999L
        heartbeat.tick()
        assertEquals(1, recorder.beats().size)
        now = 12_000L
        heartbeat.tick()
        assertEquals(signing to RemoteBuildHeartbeat.Beat(12_000L, 5_000L, null), recorder.beats().last())

        // The next step starts its own clock.
        now = 13_000L
        heartbeat.report(Step(4, "Cleaning"))
        now = 18_000L
        heartbeat.tick()
        assertEquals(5_000L, recorder.beats().last().second?.elapsedMillis)
    }

    @Test
    fun noBeatAfterCloseWhileReportsAreStillSent() {
        var now = 0L
        val recorder = Recorder()
        val heartbeat = heartbeat(recorder, { now })
        heartbeat.report(Step(3, "Processing"))
        heartbeat.close()
        now = 60_000L
        heartbeat.tick()
        assertTrue(recorder.beats().isEmpty())
        heartbeat.report(Step(4, "Cleaning"))
        heartbeat.tick()
        assertTrue(recorder.beats().isEmpty())
        assertEquals(2, recorder.sent.size)
        heartbeat.start()
        assertNull("start after close must not schedule", recorder.beats().firstOrNull())
    }

    @Test
    fun scheduledBeatsStartWithTheSessionAndStopOnClose() {
        val recorder = Recorder()
        val twoBeats = CountDownLatch(2)
        val heartbeat = RemoteBuildHeartbeat<Step>(
            stepOf = { it.step },
            send = { progress, beat ->
                recorder.sent += progress to beat
                if (beat != null) twoBeats.countDown()
            },
            intervalMillis = 40L,
        )
        heartbeat.start(Step(1, "Preparing APK build workspace"))
        assertTrue("beats arrive while the step runs", twoBeats.await(10, TimeUnit.SECONDS))
        heartbeat.close()
        val count = recorder.beats().size
        Thread.sleep(300L)
        assertEquals("no beat after close", count, recorder.beats().size)
        assertTrue(recorder.beats().all { it.first == Step(1, "Preparing APK build workspace") })
    }
}
