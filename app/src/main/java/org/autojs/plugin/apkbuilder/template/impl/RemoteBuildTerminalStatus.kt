package org.autojs.plugin.apkbuilder.template.impl

import org.autojs.plugin.apkbuilder.template.ApkBuildResult

/**
 * The status of a build that ended with an error. Once the host cancelled or closed the session, every failure counts
 * as cancelled, including the `ClosedByInterruptException` that apksig throws when the cancel interrupts a running
 * signing (docs/feedback-680/ROADMAP.md P25.3, T11).
 */
internal object RemoteBuildTerminalStatus {

    fun of(cancelRequested: Boolean, unsupported: Boolean): Int = when {
        cancelRequested -> ApkBuildResult.STATUS_CANCELLED
        unsupported -> ApkBuildResult.STATUS_UNSUPPORTED
        else -> ApkBuildResult.STATUS_FAILED
    }
}
