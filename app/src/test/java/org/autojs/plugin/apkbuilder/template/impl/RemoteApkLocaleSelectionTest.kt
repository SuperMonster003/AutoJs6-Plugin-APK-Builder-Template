package org.autojs.plugin.apkbuilder.template.impl

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class RemoteApkLocaleSelectionTest {

    private fun tag(value: String) = RemoteApkLocaleSelection.parseRequestedTag(value)

    private fun config(language: String, region: String? = null, script: String? = null) =
        requireNotNull(RemoteApkLocaleSelection.fromResourceConfig(language, script, region))

    @Test
    fun missingOrEmptyLocalesKeepEveryLanguage() {
        assertNull(RemoteProjectConfigParser.normalizeLocales(null))
        assertNull(RemoteProjectConfigParser.normalizeLocales(emptyList()))
    }

    @Test
    fun requestedTagsAreNormalizedAndDeduplicated() {
        assertEquals(
            listOf("zh-Hant-HK", "zh-Hans", "en"),
            RemoteProjectConfigParser.normalizeLocales(listOf("ZH-hant-hk", "zh-Hans", "zh-HANS", "EN"))
                ?.map { it.languageTag },
        )
        assertEquals("es-419", tag("es-419").languageTag)
    }

    @Test
    fun malformedTagsAreRejected() {
        listOf("", "z", "zh_TW", "zh-rTW", "zh-Hant-TW-x-private", "english", "zh-", "-zh", "zh-Hant-TWN").forEach { value ->
            try {
                tag(value)
                fail("Expected rejection: $value")
            } catch (error: IOException) {
                assertTrue(error.message.orEmpty().contains("locales"))
            }
        }
    }

    @Test
    fun englishIsAlwaysAddedToTheEffectiveSelection() {
        assertEquals(listOf("ja", "en"), RemoteApkLocaleSelection.effectiveTags(listOf(tag("ja"))).map { it.languageTag })
        assertEquals(listOf("en"), RemoteApkLocaleSelection.effectiveTags(listOf(tag("en"))).map { it.languageTag })
        assertEquals(
            listOf("fr", "en", "ja"),
            RemoteApkLocaleSelection.effectiveTags(listOf(tag("fr"), tag("en"), tag("ja"))).map { it.languageTag },
        )
    }

    @Test
    fun chineseScriptsAndRegionsSelectOnlyTheirOwnResources() {
        val zh = config("zh")
        val zhHk = config("zh", "HK")
        val zhTw = config("zh", "TW")
        fun retained(vararg requested: String) = listOf(zh, zhHk, zhTw)
            .filter { RemoteApkLocaleSelection.retainsConfig(it, requested.map(::tag)) }
            .map { it.languageTag }

        assertEquals(listOf("zh"), retained("zh-Hans"))
        assertEquals(listOf("zh"), retained("zh"))
        assertEquals(listOf("zh"), retained("zh-CN"))
        assertEquals(listOf("zh-HK"), retained("zh-Hant-HK"))
        assertEquals(listOf("zh-TW"), retained("zh-Hant-TW"))
        assertEquals(listOf("zh-TW"), retained("zh-TW"))
        assertEquals(emptyList<String>(), retained("zh-Hant"))
        assertEquals(listOf("zh", "zh-HK", "zh-TW"), retained("zh-Hans", "zh-Hant-HK", "zh-Hant-TW"))
    }

    @Test
    fun regionlessResourcesServeRegionalTagsButNotTheReverse() {
        assertTrue(RemoteApkLocaleSelection.canServe(config("fr"), tag("fr-CA")))
        assertFalse(RemoteApkLocaleSelection.canServe(config("fr", "CA"), tag("fr")))
        assertFalse(RemoteApkLocaleSelection.canServe(config("en", "XA"), tag("en")))
        assertFalse(RemoteApkLocaleSelection.canServe(config("ja"), tag("ko")))
        assertTrue(RemoteApkLocaleSelection.canServe(config("sr", script = "Latn"), tag("sr")))
    }

    @Test
    fun localeConfigListsOnlyLanguagesThatStillHaveResources() {
        val retained = listOf(config("zh"), config("en"))
        fun listed(entry: String) = RemoteApkLocaleSelection.retainsLocaleConfigEntry(
            requireNotNull(RemoteApkLocaleSelection.parseTemplateTag(entry)),
            retained,
        )

        assertTrue(listed("zh"))
        assertTrue(listed("en"))
        assertFalse(listed("zh-Hant-HK"))
        assertFalse(listed("zh-Hant-TW"))
        assertFalse(listed("ja"))
        assertTrue(RemoteApkLocaleSelection.retainsLocaleConfigEntry(tag("en"), emptyList()))
    }

    @Test
    fun templateTagsIgnoreVariantsAndExtensions() {
        assertEquals("zh-Hant-TW", RemoteApkLocaleSelection.parseTemplateTag("zh-Hant-TW-u-nu-hanidec")?.languageTag)
        assertEquals("en-US", RemoteApkLocaleSelection.parseTemplateTag("en_US")?.languageTag)
        assertNull(RemoteApkLocaleSelection.parseTemplateTag("1234"))
        assertNull(RemoteApkLocaleSelection.parseTemplateTag(null))
    }
}
