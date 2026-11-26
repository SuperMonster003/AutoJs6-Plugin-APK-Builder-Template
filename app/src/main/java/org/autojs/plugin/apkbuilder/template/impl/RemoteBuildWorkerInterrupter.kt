package org.autojs.plugin.apkbuilder.template.impl

/**
 * Interrupts the thread that runs a build session when the host cancels it (docs/feedback-680/ROADMAP.md P25.3, T11).
 * The cancel flag alone is only seen between entries and steps; apksig reads and writes through interruptible file
 * channels, so an interrupt is what stops a signing that is already running.
 *
 * The worker is registered and cleared under one lock, and the interrupt status is cleared once the block returns, so
 * a late cancel never reaches the next task of the pooled thread.
 */
internal class RemoteBuildWorkerInterrupter {

    private val lock = Any()
    private var worker: Thread? = null
    private var interruptRequested = false

    fun <T> runOn(block: () -> T): T {
        val thread = Thread.currentThread()
        synchronized(lock) {
            worker = thread
            if (interruptRequested) {
                thread.interrupt()
            }
        }
        try {
            return block()
        } finally {
            synchronized(lock) {
                worker = null
            }
            Thread.interrupted()
        }
    }

    /** Interrupts the running block, or the next one if none is running yet. */
    fun interrupt() {
        synchronized(lock) {
            interruptRequested = true
            worker?.interrupt()
        }
    }
}
