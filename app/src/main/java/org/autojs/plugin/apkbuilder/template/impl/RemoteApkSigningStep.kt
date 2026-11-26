package org.autojs.plugin.apkbuilder.template.impl

import java.io.File
import java.io.IOException
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Writes the unsigned APK and signs it, the "Sign" step of the build dialog (docs/feedback-680/ROADMAP.md P25.3, T11).
 *
 * Cancelling sets [cancelSignal] and interrupts the build thread ([RemoteBuildWorkerInterrupter]): the writer stops at
 * the next entry, and apksig, which reads and writes through interruptible file channels, fails with
 * `ClosedByInterruptException`, which `com.mcal.apksigner` turns into `false`. Either way the step throws a
 * [CancellationException], and the partial unsigned and signed files are deleted, so the workspace holds no half
 * written APK and the next build starts clean.
 */
internal class RemoteApkSigningStep(
    private val cancelSignal: AtomicBoolean,
    private val report: (title: String, detail: String?) -> Unit,
    private val writingFile: (File?) -> Unit,
) {

    /**
     * [sign] signs the unsigned APK into the output and returns whether it succeeded, the contract of
     * `com.mcal.apksigner.ApkSigner.signRelease`.
     */
    fun run(
        buildDir: File,
        outputApk: File,
        schemeDescription: String,
        sign: (unsignedApk: File, outputApk: File) -> Boolean,
    ) {
        val unsignedApk = unsignedApkOf(outputApk)
        unsignedApk.delete()
        outputApk.delete()
        try {
            report("Creating unsigned APK", unsignedApk.path)
            writingFile(unsignedApk)
            RemoteUnsignedApkWriter.write(buildDir, unsignedApk, ::ensureActive)
            report("Unsigned APK created", unsignedApk.path)
            report("Processing", "Re-signing APK")
            ensureActive()
            val signed = try {
                sign(unsignedApk, outputApk)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (error is InterruptedException || cancelRequested()) throw cancellation(error)
                throw error
            }
            if (!signed) {
                if (cancelRequested()) throw cancellation(null)
                throw IOException("Failed to sign remote APK with scheme: $schemeDescription")
            }
            ensureActive()
            report("Sign completed", outputApk.path)
        } catch (error: Throwable) {
            outputApk.delete()
            throw error
        } finally {
            writingFile(null)
            unsignedApk.delete()
        }
    }

    private fun cancelRequested(): Boolean = cancelSignal.get() || Thread.currentThread().isInterrupted

    private fun ensureActive() {
        if (cancelRequested()) {
            throw cancellation(null)
        }
    }

    private fun cancellation(cause: Throwable?): CancellationException =
        CancellationException("Remote APK signing was cancelled.").apply {
            cause?.let { initCause(it) }
        }

    companion object {
        fun unsignedApkOf(outputApk: File): File = File(outputApk.parentFile, "${outputApk.name}.unsigned.apk")
    }
}
