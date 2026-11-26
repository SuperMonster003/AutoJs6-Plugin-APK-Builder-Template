package org.autojs.plugin.apkbuilder.template.impl

import android.content.Context
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import org.autojs.plugin.apkbuilder.template.ApkBuildProgress
import org.autojs.plugin.apkbuilder.template.ApkBuildProgressExtraKeys
import org.autojs.plugin.apkbuilder.template.ApkBuildRequest
import org.autojs.plugin.apkbuilder.template.ApkBuildRequestExtraKeys
import org.autojs.plugin.apkbuilder.template.ApkBuildResult
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateInfo
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateCompatibilityPolicy
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateProtocol
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateResult
import org.autojs.plugin.apkbuilder.template.IApkBuildCallback
import org.autojs.plugin.apkbuilder.template.IApkBuildSession
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean

class RemoteApkBuildSession(
    context: Context,
    private val request: ApkBuildRequest,
    private val callback: IApkBuildCallback?,
    private val executor: Executor,
    private val remoteBuildEnabled: Boolean = BuildConfig.ENABLE_APK_BUILD,
    private val usableSpaceProvider: (File) -> Long = { directory -> directory.usableSpace },
    private val heartbeatIntervalMillis: Long = RemoteBuildHeartbeat.DEFAULT_INTERVAL_MILLIS,
) : IApkBuildSession.Stub() {

    private val appContext = context.applicationContext
    private val started = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)
    private val requestInputsClosed = AtomicBoolean(false)
    private val sensitiveRequestDataCleared = AtomicBoolean(false)
    private val workspaceLifecycleLock = Any()
    private val worker = RemoteBuildWorkerInterrupter()
    private val heartbeat = RemoteBuildHeartbeat<ApkBuildProgress>(
        stepOf = { it.step },
        send = { progress, beat -> sendProgress(if (beat == null) progress else progress.withBeat(beat)) },
        intervalMillis = heartbeatIntervalMillis,
    )

    @Volatile
    private var workerFinished = false

    @Volatile
    private var workspace: RemoteApkBuildWorkspace? = null

    @Volatile
    private var progress = ApkBuildProgress()

    override fun start() {
        if (!started.compareAndSet(false, true)) {
            return
        }
        executor.execute { worker.runOn(::runSession) }
    }

    override fun cancel() {
        cancelled.set(true)
        // Stops a signing that is already running (feedback-680 P25.3, T11); the flag alone is seen only between steps.
        worker.interrupt()
    }

    override fun close() {
        closed.set(true)
        cancelled.set(true)
        worker.interrupt()
        heartbeat.close()
        closeRequestInputFds()
        clearSensitiveRequestData()
        synchronized(workspaceLifecycleLock) {
            if (workerFinished) {
                closeWorkspaceLocked()
            }
        }
    }

    override fun getProgress(): ApkBuildProgress = progress

    private fun runSession() {
        var keepWorkspaceForResult = false
        val requestWarnings = arrayListOf<String>()
        val startedProgress = updateProgress(ApkBuildProgress.STEP_PREPARE, "Preparing APK build workspace", null)
        notifyStarted(startedProgress)
        // Repeats the current step while it runs, so a long step is not taken for a stalled build (feedback-680 P25.2).
        heartbeat.start(startedProgress)
        runCatching {
            ensureActive()
            ensureRemoteBuildEnabled()
            RemoteApkBuildRequestPolicy.validate(request)
            val sourceKind = request.extras
                ?.getString(ApkBuildRequestExtraKeys.SOURCE_KIND)
                ?: throw IllegalStateException("Validated project source kind is missing.")
            var projectConfig = RemoteProjectConfigParser.parse(request.projectConfigJson, sourceKind)
            val templateInfo = ApkBuilderTemplateMetadata.templateInfo(appContext)
            requestWarnings += validateHostRequest(templateInfo)
            val storageEstimate = RemoteBuildStoragePolicy.estimate(
                request = request,
                templateArchiveBytes = templateInfo.templateSizeBytes +
                    (ApkBuilderTemplateMetadata.dexCompilerAddon(appContext)
                        ?.takeIf { RemoteDexCompilerAddon.isSelected(projectConfig.libs) }
                        ?.totalBytes ?: 0L),
            )
            RemoteBuildStoragePolicy.requireAvailable(
                availableBytes = usableSpaceProvider(appContext.cacheDir),
                estimate = storageEstimate,
            )
            reportProgress(ApkBuildProgress(ApkBuildProgress.STEP_PREPARE, "Reading APK build request", request.outputFileName))

            val preparedWorkspace = RemoteApkBuildWorkspace.prepare(appContext, request, cancelled)
            synchronized(workspaceLifecycleLock) {
                workspace = preparedWorkspace
            }
            projectConfig = RemoteEmbeddedNodePackagingPolicy.prepareProjectSource(projectConfig, preparedWorkspace.sourcePath)
            reportProgress(ApkBuildProgress(ApkBuildProgress.STEP_PREPARE, "APK build request validated", preparedWorkspace.sourcePath.path))

            ensureActive()
            val output = RemoteApkLightweightBuilder(
                context = appContext,
                request = request,
                workspace = preparedWorkspace,
                projectConfig = projectConfig,
                cancelSignal = cancelled,
                progress = ::reportProgress,
                writingFile = heartbeat::measure,
            ).build()
            heartbeat.close()
            val outputFd = ParcelFileDescriptor.open(output.apkFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val warnings = (requestWarnings + output.warnings).filter { it.isNotBlank() }.distinct()
            val result = ApkBuildResult(
                status = ApkBuildResult.STATUS_OK,
                outputApkFd = outputFd,
                outputFileName = output.outputFileName,
                outputSizeBytes = output.apkFile.length(),
                outputSha256 = output.sha256,
                updatedProjectConfigJson = output.updatedProjectConfigJson,
                compatibilityLevel = if (warnings.isEmpty()) {
                    ApkBuilderTemplateResult.LEVEL_OK
                } else {
                    ApkBuilderTemplateResult.LEVEL_WARN
                },
                warnings = ArrayList(warnings),
                extras = Bundle().apply {
                    putAll(preparedWorkspace.toExtras())
                    putAll(output.extras)
                },
            )
            keepWorkspaceForResult = notifyCompleted(result)
            closeOutputFd(outputFd)
        }.onFailure { error ->
            heartbeat.close()
            val unsupported = error.findUnsupportedCause()
            val status = RemoteBuildTerminalStatus.of(cancelRequested = cancelled.get(), unsupported = unsupported != null)
            val result = ApkBuildResult(
                status = status,
                compatibilityLevel = if (unsupported != null) {
                    ApkBuilderTemplateResult.LEVEL_WARN
                } else {
                    ApkBuilderTemplateResult.LEVEL_BLOCK
                },
                warnings = ArrayList(
                    (requestWarnings + listOfNotNull(unsupported?.message))
                        .filter { it.isNotBlank() }
                        .distinct(),
                ),
                errors = if (unsupported == null && !cancelled.get()) {
                    arrayListOf(error.message ?: error.toString())
                } else {
                    arrayListOf()
                },
            )
            if (cancelled.get()) {
                notifyCancelled(result)
            } else {
                notifyFailed(result)
            }
        }.also {
            heartbeat.close()
            closeRequestInputFds()
            clearSensitiveRequestData()
            finishWorkspaceLifecycle(keepWorkspaceForResult)
            if (!closed.get()) {
                progress = updateProgress(ApkBuildProgress.STEP_FINISH, "APK build session finished", null)
            }
        }
    }

    private fun finishWorkspaceLifecycle(keepWorkspaceForResult: Boolean) {
        synchronized(workspaceLifecycleLock) {
            workerFinished = true
            if (!keepWorkspaceForResult || closed.get()) {
                notifyProgress(updateProgress(ApkBuildProgress.STEP_CLEAN, "Cleaning APK build workspace", null))
                closeWorkspaceLocked()
            }
        }
    }

    private fun closeWorkspaceLocked() {
        workspace?.close()
        workspace = null
    }

    private fun notifyStarted(progress: ApkBuildProgress) {
        notifyCallback("started") { callback?.onStarted(progress) }
    }

    private fun notifyProgress(progress: ApkBuildProgress) {
        notifyCallback("progress") { callback?.onProgress(progress) }
    }

    private fun reportProgress(progress: ApkBuildProgress) {
        heartbeat.report(progress)
    }

    private fun sendProgress(progress: ApkBuildProgress) {
        this.progress = progress
        notifyProgress(progress)
    }

    private fun ApkBuildProgress.withBeat(beat: RemoteBuildHeartbeat.Beat): ApkBuildProgress = copy(
        extras = Bundle().apply {
            extras?.let { putAll(it) }
            putBoolean(ApkBuildProgressExtraKeys.HEARTBEAT, true)
            putLong(ApkBuildProgressExtraKeys.ELAPSED_MILLIS, beat.elapsedMillis)
            putLong(ApkBuildProgressExtraKeys.HEARTBEAT_INTERVAL_MILLIS, beat.intervalMillis)
            beat.bytesWritten?.let { putLong(ApkBuildProgressExtraKeys.BYTES_WRITTEN, it) }
        },
    )

    private fun notifyCompleted(result: ApkBuildResult): Boolean {
        return notifyTerminalCallback("completed") { callback!!.onCompleted(result) }
    }

    private fun notifyFailed(result: ApkBuildResult): Boolean {
        return notifyTerminalCallback("failed") { callback!!.onFailed(result) }
    }

    private fun notifyCancelled(result: ApkBuildResult): Boolean {
        return notifyTerminalCallback("cancelled") { callback!!.onCancelled(result) }
    }

    private fun notifyTerminalCallback(event: String, block: () -> Unit): Boolean {
        if (callback == null) {
            Log.w(TAG, "Remote build $event callback is missing.")
            return false
        }
        return notifyCallback(event, block)
    }

    private fun notifyCallback(event: String, block: () -> Unit): Boolean {
        return runCatching {
            block()
            true
        }.getOrElse { error ->
            Log.w(TAG, "Failed to send remote build $event callback.", error)
            false
        }
    }

    private fun closeOutputFd(outputFd: ParcelFileDescriptor) {
        runCatching {
            outputFd.close()
        }.onFailure {
            Log.w(TAG, "Failed to close remote build output fd.", it)
        }
    }

    private fun closeRequestInputFds() {
        if (!requestInputsClosed.compareAndSet(false, true)) {
            return
        }
        listOf(
            request.projectArchiveFd,
            request.nativeLibrariesArchiveFd,
            request.keyStoreFd,
        ).forEach { inputFd ->
            inputFd ?: return@forEach
            runCatching {
                inputFd.close()
            }.onFailure {
                Log.w(TAG, "Failed to close remote build input fd.", it)
            }
        }
        request.projectArchiveFd = null
        request.nativeLibrariesArchiveFd = null
        request.keyStoreFd = null
    }

    private fun clearSensitiveRequestData() {
        if (!sensitiveRequestDataCleared.compareAndSet(false, true)) {
            return
        }
        try {
            request.extras?.let { extras ->
                try {
                    extras
                        .getByteArray(ApkBuildRequestExtraKeys.TYPESCRIPT_STAGING_ENCRYPTION_KEY)
                        ?.fill(0)
                } catch (_: RuntimeException) {
                    Log.w(TAG, "Remote build staging key could not be read during sensitive-data cleanup.")
                }
                listOf(
                    ApkBuildRequestExtraKeys.TYPESCRIPT_STAGING_ENCRYPTION_KEY,
                    ApkBuildRequestExtraKeys.TYPESCRIPT_STAGING_ENCRYPTION_VERSION,
                    ApkBuildRequestExtraKeys.TYPESCRIPT_STAGING_ENCRYPTED_PATHS,
                ).forEach { key ->
                    runCatching { extras.remove(key) }
                }
            }
        } finally {
            request.keyStorePassword = null
            request.keyAliasPassword = null
        }
    }

    private fun Throwable.findUnsupportedCause(): RemoteApkBuildUnsupportedException? {
        var current: Throwable? = this
        while (current != null) {
            if (current is RemoteApkBuildUnsupportedException) {
                return current
            }
            current = current.cause
        }
        return null
    }

    private fun validateHostRequest(info: ApkBuilderTemplateInfo): List<String> {
        val warnings = arrayListOf<String>()
        if (request.requiredProtocolVersion > ApkBuilderTemplateProtocol.APK_BUILD_VERSION) {
            throw IllegalStateException(
                "Host requires newer APK build protocol: host=${request.requiredProtocolVersion}, plugin=${ApkBuilderTemplateProtocol.APK_BUILD_VERSION}"
            )
        }
        val compatibilityDecision = request.hostVersionCode
            .takeIf { it > 0L }
            ?.let { hostVersionCode ->
                ApkBuilderTemplateCompatibilityPolicy.evaluate(info, hostVersionCode)
            }
        if (compatibilityDecision?.level == ApkBuilderTemplateCompatibilityPolicy.Level.BLOCKED) {
            throw IllegalStateException(compatibilityDecision.blockedCompatibilityMessage())
        }
        if (request.hostPackageName.isNotBlank() && request.hostPackageName != info.hostPackageName) {
            warnings += handleRiskyHostMismatch("Host package mismatch: plugin targets ${info.hostPackageName}, host=${request.hostPackageName}")
        }
        if (request.hostVersionName.isNotBlank() && request.hostVersionName != info.hostVersionName) {
            val message = "Host versionName mismatch: plugin=${info.hostVersionName}, host=${request.hostVersionName}"
            warnings += if (compatibilityDecision?.level == ApkBuilderTemplateCompatibilityPolicy.Level.PATCH_COMPATIBLE) {
                message
            } else {
                handleRiskyHostMismatch(message)
            }
        }
        if (compatibilityDecision?.level == ApkBuilderTemplateCompatibilityPolicy.Level.PATCH_COMPATIBLE) {
            warnings += compatibilityDecision.patchCompatibilityMessage()
        }
        return warnings
    }

    private fun ensureRemoteBuildEnabled() {
        if (!remoteBuildEnabled) {
            throw RemoteApkBuildUnsupportedException(
                "APK build is disabled in this plugin build."
            )
        }
    }

    private fun ApkBuilderTemplateCompatibilityPolicy.Decision.patchCompatibilityMessage(): String {
        return "Host versionCode differs within the declared patch-compatible range: " +
                "builtFor=${declaration.builtForHostVersionCode}, host=$actualHostVersionCode, " +
                "range=${declaration.minHostVersionCode}..${declaration.maxHostVersionCode}"
    }

    private fun ApkBuilderTemplateCompatibilityPolicy.Decision.blockedCompatibilityMessage(): String {
        return "Host versionCode is outside the declared compatibility contract: " +
                "builtFor=${declaration.builtForHostVersionCode}, host=$actualHostVersionCode, " +
                "range=${declaration.minHostVersionCode}..${declaration.maxHostVersionCode}, " +
                "allowPatchVersionMismatch=${declaration.allowPatchVersionMismatch}, reason=$reason"
    }

    private fun handleRiskyHostMismatch(message: String): String {
        if (!request.allowRiskyBuild) {
            throw IllegalStateException(message)
        }
        return message
    }

    private fun ensureActive() {
        if (closed.get() || cancelled.get()) {
            throw InterruptedException("Remote APK build session was cancelled.")
        }
    }

    private fun updateProgress(step: Int, title: String, detail: String?): ApkBuildProgress {
        return ApkBuildProgress(
            step = step,
            title = title,
            detail = detail,
        ).also { progress = it }
    }

    companion object {
        private const val TAG = "RemoteApkBuildSession"
    }
}
