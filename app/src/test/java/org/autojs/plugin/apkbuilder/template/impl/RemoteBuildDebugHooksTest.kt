package org.autojs.plugin.apkbuilder.template.impl

import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteBuildDebugHooksTest {

    @Test
    fun parsesTheSignDelayAndCapsItAtFifteenMinutes() {
        assertEquals(0L, RemoteBuildDebugHooks.parseDelayMillis(null))
        assertEquals(0L, RemoteBuildDebugHooks.parseDelayMillis("\n"))
        assertEquals(0L, RemoteBuildDebugHooks.parseDelayMillis("abc"))
        assertEquals(0L, RemoteBuildDebugHooks.parseDelayMillis("-5"))
        assertEquals(120_000L, RemoteBuildDebugHooks.parseDelayMillis("120000\n"))
        assertEquals(15 * 60_000L, RemoteBuildDebugHooks.parseDelayMillis("99999999"))
    }
}
