package org.autojs.plugin.apkbuilder.template.impl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The structured content notices of a successful build (AutoJs6 inrt-slim D27). */
class RemoteBuildContentNoticesTest {

    @Test
    fun nothingToTellWhenNoLocaleIsIgnoredAndTheLibraryIsNotSelected() {
        val notices = RemoteBuildContentNotices.of(
            dexCompilerSelected = false,
            dexCompilerAddonAvailable = false,
            ignoredLocales = emptyList(),
        )
        assertEquals(emptyList<String>(), notices.ignoredLocales)
        assertFalse(notices.dexCompilerAddonMissing)
        assertEquals(emptyList<String>(), notices.warnings)
    }

    @Test
    fun addonIsMissingOnlyWhenSelectedWithoutAnAddon() {
        val missing = RemoteBuildContentNotices.of(dexCompilerSelected = true, dexCompilerAddonAvailable = false, ignoredLocales = emptyList())
        assertTrue(missing.dexCompilerAddonMissing)
        assertEquals(listOf(RemoteBuildContentNotices.DEX_COMPILER_ADDON_MISSING_WARNING), missing.warnings)

        val present = RemoteBuildContentNotices.of(dexCompilerSelected = true, dexCompilerAddonAvailable = true, ignoredLocales = emptyList())
        assertFalse(present.dexCompilerAddonMissing)
        assertEquals(emptyList<String>(), present.warnings)

        val notSelected = RemoteBuildContentNotices.of(dexCompilerSelected = false, dexCompilerAddonAvailable = true, ignoredLocales = emptyList())
        assertFalse(notSelected.dexCompilerAddonMissing)
        assertEquals(emptyList<String>(), notSelected.warnings)
    }

    @Test
    fun ignoredLocalesKeepTheirOrder() {
        val notices = RemoteBuildContentNotices.of(
            dexCompilerSelected = false,
            dexCompilerAddonAvailable = false,
            ignoredLocales = listOf("pt", "zh-Hant-MO"),
        )
        assertEquals(listOf("pt", "zh-Hant-MO"), notices.ignoredLocales)
        assertFalse(notices.dexCompilerAddonMissing)
        assertEquals(listOf("Project locales not provided by the template were ignored: pt, zh-Hant-MO"), notices.warnings)
    }

    @Test
    fun bothNoticesKeepTheEnglishWarningsInBuildOrder() {
        val tags = mutableListOf("pt")
        val notices = RemoteBuildContentNotices.of(dexCompilerSelected = true, dexCompilerAddonAvailable = false, ignoredLocales = tags)
        tags += "de"
        assertEquals(listOf("pt"), notices.ignoredLocales)
        assertEquals(
            listOf(
                "Runtime DEX Compilation is selected, but this Runtime Kit has no dex-compiler add-on; the template is packaged as it is.",
                "Project locales not provided by the template were ignored: pt",
            ),
            notices.warnings,
        )
    }
}
