package org.autojs.plugin.apkbuilder.template.impl

import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Repeats the current build step to the host while it runs, so that a long step (writing and signing a large APK on a
 * slow or throttled device) is not taken for a stalled build (docs/feedback-680/ROADMAP.md P25.2, T11).
 *
 * Every progress of the session goes through [report]. When no progress was sent for [intervalMillis], the last one
 * is sent again with a [Beat]: the time spent in its step and, while the step writes a file named by [measure], the
 * bytes written so far. The heartbeat ticks on its own daemon thread, so it keeps going while the build thread sits
 * inside apksig, and it stops for good on [close]: no beat is sent after close, and a beat never repeats a step older
 * than the last reported one, because reports, beats and close share one lock.
 */
internal class RemoteBuildHeartbeat<P : Any>(
    private val stepOf: (P) -> Int,
    private val send: (P, Beat?) -> Unit,
    val intervalMillis: Long = DEFAULT_INTERVAL_MILLIS,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
) : AutoCloseable {

    data class Beat(
        val elapsedMillis: Long,
        val intervalMillis: Long,
        val bytesWritten: Long?,
    )

    private val lock = Any()
    private var current: P? = null
    private var measuredFile: File? = null
    private var stepStartedAt = 0L
    private var lastSentAt = 0L
    private var closed = false
    private var scheduler: ScheduledExecutorService? = null

    init {
        require(intervalMillis > 0L) { "Heartbeat interval must be positive." }
    }

    /**
     * Starts ticking on a daemon thread, with [initial] as the step already sent to the host (the started callback).
     */
    fun start(initial: P? = null) {
        synchronized(lock) {
            if (closed || scheduler != null) {
                return
            }
            initial?.let { remember(it, clock()) }
            val tickMillis = intervalMillis.coerceAtMost(MAX_TICK_MILLIS)
            scheduler = Executors.newSingleThreadScheduledExecutor { runnable ->
                Thread(runnable, THREAD_NAME).apply { isDaemon = true }
            }.also { executor ->
                executor.scheduleWithFixedDelay(::tickSafely, tickMillis, tickMillis, TimeUnit.MILLISECONDS)
            }
        }
    }

    /** Sends [progress] now and makes it the step that later beats repeat. After [close] it is only sent. */
    fun report(progress: P) {
        synchronized(lock) {
            if (!closed) {
                remember(progress, clock())
            }
            send(progress, null)
        }
    }

    /** Names the file the current step writes, so that beats carry its size; the next [report] clears it. */
    fun measure(file: File?) {
        synchronized(lock) {
            measuredFile = file
        }
    }

    /** Sends a beat when the last progress is at least [intervalMillis] old; called by the ticking thread. */
    fun tick() {
        synchronized(lock) {
            val progress = current ?: return
            if (closed) {
                return
            }
            val now = clock()
            if (now - lastSentAt < intervalMillis) {
                return
            }
            lastSentAt = now
            val bytesWritten = measuredFile?.takeIf { it.isFile }?.length()
            send(progress, Beat(now - stepStartedAt, intervalMillis, bytesWritten))
        }
    }

    override fun close() {
        val executor = synchronized(lock) {
            closed = true
            current = null
            measuredFile = null
            scheduler.also { scheduler = null }
        }
        executor?.shutdownNow()
    }

    private fun remember(progress: P, now: Long) {
        val previous = current
        if (previous == null || stepOf(previous) != stepOf(progress)) {
            stepStartedAt = now
        }
        current = progress
        measuredFile = null
        lastSentAt = now
    }

    private fun tickSafely() {
        try {
            tick()
        } catch (_: RuntimeException) {
            // A failed send (a dead host binder) must not end the schedule; the session reports the build result.
        }
    }

    companion object {
        const val DEFAULT_INTERVAL_MILLIS = 5_000L
        private const val MAX_TICK_MILLIS = 1_000L
        private const val THREAD_NAME = "apk-build-heartbeat"
    }
}
