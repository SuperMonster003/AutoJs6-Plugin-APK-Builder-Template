package org.autojs.plugin.apkbuilder.template.impl

import org.autojs.plugin.apkbuilder.template.ApkBuildResult
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.ClosedByInterruptException
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.util.concurrent.CancellationException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.LockSupport

class RemoteApkSigningStepTest {

    private lateinit var root: File
    private lateinit var buildDir: File
    private lateinit var outputApk: File
    private lateinit var executor: ExecutorService

    @Before
    fun setUp() {
        root = kotlin.io.path.createTempDirectory("apk-signing-step").toFile()
        buildDir = File(root, "apk-workspace").apply { mkdirs() }
        File(buildDir, "AndroidManifest.xml").writeBytes(ByteArray(64) { it.toByte() })
        File(buildDir, "assets/project/main.js").apply { requireNotNull(parentFile).mkdirs(); writeText("toast('hi')") }
        File(buildDir, "lib/arm64-v8a/libx.so").apply { requireNotNull(parentFile).mkdirs(); writeBytes(ByteArray(4096)) }
        outputApk = File(root, "app.apk")
        // One pooled thread, like the build executor of the plugin service.
        executor = Executors.newSingleThreadExecutor()
    }

    @After
    fun tearDown() {
        executor.shutdownNow()
        executor.awaitTermination(10, TimeUnit.SECONDS)
        root.deleteRecursively()
    }

    /** One build session: its own cancel flag and interrupter, on the shared executor thread. */
    private inner class Session {
        val cancelled = AtomicBoolean(false)
        val worker = RemoteBuildWorkerInterrupter()
        val titles = arrayListOf<String>()
        val measured = arrayListOf<File?>()

        fun run(sign: (File, File) -> Boolean) = executor.submit<Throwable?> {
            runCatching {
                worker.runOn {
                    RemoteApkSigningStep(
                        cancelSignal = cancelled,
                        report = { title, _ -> titles += title },
                        writingFile = { measured += it },
                    ).run(buildDir, outputApk, "V1 + V2", sign)
                }
            }.exceptionOrNull()
        }

        /** What the session reports to the host for this outcome. */
        fun status(error: Throwable?) = if (error == null) {
            ApkBuildResult.STATUS_OK
        } else {
            RemoteBuildTerminalStatus.of(cancelRequested = cancelled.get(), unsupported = false)
        }

        fun cancel() {
            cancelled.set(true)
            worker.interrupt()
        }
    }

    /**
     * Like `com.mcal.apksigner.ApkSigner.signRelease`: apksig writes through a file channel, and any exception,
     * `ClosedByInterruptException` included, ends in `false`.
     */
    private fun slowSigner(started: CountDownLatch, rethrow: Boolean = false): (File, File) -> Boolean = { _, output ->
        try {
            FileChannel.open(output.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
                repeat(20_000) { index ->
                    channel.write(ByteBuffer.wrap(ByteArray(4096)))
                    if (index == 0) started.countDown()
                    LockSupport.parkNanos(1_000_000L)
                }
            }
            true
        } catch (error: IOException) {
            if (rethrow) throw error
            false
        }
    }

    @Test
    fun cancelDuringSigningEndsCancelledAndCleansTemporaryFiles() {
        for (rethrow in listOf(false, true)) {
            val session = Session()
            val started = CountDownLatch(1)
            val result = session.run(slowSigner(started, rethrow))
            assertTrue("signing started", started.await(30, TimeUnit.SECONDS))
            assertTrue("the partial output exists while signing", outputApk.isFile)
            session.cancel()

            val error = result.get(30, TimeUnit.SECONDS)
            assertTrue("rethrow=$rethrow: $error", error is CancellationException)
            if (rethrow) {
                assertTrue(error?.cause is ClosedByInterruptException)
            }
            assertEquals(ApkBuildResult.STATUS_CANCELLED, session.status(error))
            assertFalse("partial signed APK removed", outputApk.exists())
            assertFalse("unsigned APK removed", RemoteApkSigningStep.unsignedApkOf(outputApk).exists())
            assertFalse("no sign completion reported", "Sign completed" in session.titles)
            assertNull("the measured file is cleared", session.measured.last())
        }
    }

    @Test
    fun rebuildRightAfterCancelSucceedsOnTheSameThread() {
        val cancelledSession = Session()
        val started = CountDownLatch(1)
        val cancelledResult = cancelledSession.run(slowSigner(started))
        assertTrue(started.await(30, TimeUnit.SECONDS))
        cancelledSession.cancel()
        assertTrue(cancelledResult.get(30, TimeUnit.SECONDS) is CancellationException)

        val next = Session()
        var interruptedAtStart = true
        val result = next.run { unsigned, output ->
            interruptedAtStart = Thread.currentThread().isInterrupted
            // A channel copy fails at once on a thread left interrupted by the cancelled session.
            FileChannel.open(unsigned.toPath(), StandardOpenOption.READ).use { input ->
                FileChannel.open(output.toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { out ->
                    input.transferTo(0, input.size(), out)
                }
            }
            true
        }
        assertNull(result.get(30, TimeUnit.SECONDS))
        assertFalse("the pooled thread is not left interrupted", interruptedAtStart)
        assertEquals(ApkBuildResult.STATUS_OK, next.status(null))
        assertTrue(outputApk.isFile)
        assertFalse(RemoteApkSigningStep.unsignedApkOf(outputApk).exists())
        assertEquals(
            listOf("Creating unsigned APK", "Unsigned APK created", "Processing", "Sign completed"),
            next.titles,
        )
    }

    @Test
    fun cancelRequestedBeforeTheBlockStartsInterruptsIt() {
        val session = Session()
        session.cancel()
        val error = session.run { _, _ -> error("signing must not start") }.get(30, TimeUnit.SECONDS)
        assertTrue(error is CancellationException)
        assertEquals(ApkBuildResult.STATUS_CANCELLED, session.status(error))
    }

    @Test
    fun signingFailureWithoutCancelStaysAFailureAndRemovesThePartialOutput() {
        val session = Session()
        val error = session.run { _, output ->
            output.writeBytes(ByteArray(100))
            false
        }.get(30, TimeUnit.SECONDS)
        assertTrue(error is IOException)
        assertTrue(error?.message.orEmpty().contains("V1 + V2"))
        assertEquals(ApkBuildResult.STATUS_FAILED, session.status(error))
        assertFalse(outputApk.exists())
        assertFalse(RemoteApkSigningStep.unsignedApkOf(outputApk).exists())
    }

    @Test
    fun unsignedApkIsMeasuredWhileItIsWritten() {
        val session = Session()
        var unsignedSizeSeenBySigner = -1L
        val error = session.run { unsigned, output ->
            unsignedSizeSeenBySigner = unsigned.length()
            unsigned.copyTo(output)
            true
        }.get(30, TimeUnit.SECONDS)
        assertNull(error)
        assertTrue(unsignedSizeSeenBySigner > 0L)
        assertEquals(RemoteApkSigningStep.unsignedApkOf(outputApk), session.measured.first())
        assertArrayEquals(arrayOf<File?>(null), session.measured.drop(1).toTypedArray())
    }
}
