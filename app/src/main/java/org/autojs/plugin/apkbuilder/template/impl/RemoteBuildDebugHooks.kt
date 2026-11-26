package org.autojs.plugin.apkbuilder.template.impl

import android.util.Log
import java.util.concurrent.TimeUnit

/**
 * Device test hooks of debug builds (feedback-680 P25.2 / P25.3). `adb shell setprop debug.autojs6.apkbuilder.sign_delay_ms
 * 120000` makes the signing step wait that long before apksig runs, so that a device test can check that a signing
 * longer than the 90 s stall notice keeps sending heartbeats, and that a cancel during signing ends the build at once.
 * Release builds ignore the property. zh-CN: debug 构建的设备测试钩子 (P25.2 / P25.3). 设置上面的系统属性后, 签名步骤
 * 在 apksig 开始前等待相应时长, 用来在真机上核对超过 90 s 的签名仍在发送心跳, 以及签名中取消能立即结束. release 构建忽略该属性.
 */
internal object RemoteBuildDebugHooks {

    private const val TAG = "RemoteBuildDebugHooks"
    private const val SIGN_DELAY_PROPERTY = "debug.autojs6.apkbuilder.sign_delay_ms"
    private val MAX_SIGN_DELAY_MILLIS = TimeUnit.MINUTES.toMillis(15)

    /** Waits before signing when the debug property asks for it; an interrupt (cancel) ends the wait at once. */
    @Throws(InterruptedException::class)
    fun delayBeforeSigning() {
        if (!BuildConfig.DEBUG) {
            return
        }
        val delayMillis = readSignDelayMillis()
        if (delayMillis <= 0L) {
            return
        }
        Log.i(TAG, "Delaying signing by $delayMillis ms ($SIGN_DELAY_PROPERTY)")
        Thread.sleep(delayMillis)
    }

    internal fun parseDelayMillis(value: String?): Long =
        value?.trim()?.toLongOrNull()?.coerceIn(0L, MAX_SIGN_DELAY_MILLIS) ?: 0L

    private fun readSignDelayMillis(): Long {
        val process = runCatching {
            ProcessBuilder("/system/bin/getprop", SIGN_DELAY_PROPERTY).redirectErrorStream(true).start()
        }.getOrNull() ?: return 0L
        return try {
            val output = process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor(5, TimeUnit.SECONDS)
            parseDelayMillis(output)
        } catch (e: Exception) {
            if (e is InterruptedException) {
                Thread.currentThread().interrupt()
            }
            0L
        } finally {
            process.destroy()
        }
    }
}
