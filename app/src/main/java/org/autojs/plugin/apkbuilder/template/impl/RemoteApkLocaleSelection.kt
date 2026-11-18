package org.autojs.plugin.apkbuilder.template.impl

import java.io.IOException
import java.util.Locale

/** A language tag reduced to the parts Android resource matching uses: language, script and region. */
internal data class RemoteLocaleTag(
    val language: String,
    val script: String?,
    val region: String?,
) {
    /** The explicit script, or the script Android assumes for Chinese when none is given. */
    val effectiveScript: String?
        get() = script ?: RemoteApkLocaleSelection.likelyScript(language, region)

    val languageTag: String
        get() = listOfNotNull(language, script, region).joinToString("-")

    override fun toString(): String = languageTag
}

/**
 * Rules for the project.json `locales` field ("retained languages").
 *
 * Missing, null or empty means every language is retained and the template resources are left untouched.
 * Otherwise default (unqualified) resources are always retained, English is always added, and a
 * locale-qualified resource configuration is retained only when an application whose language is one of
 * the effective tags could resolve it.
 */
internal object RemoteApkLocaleSelection {

    const val ENGLISH = "en"

    private val ENGLISH_TAG = RemoteLocaleTag(ENGLISH, null, null)
    private val TRADITIONAL_CHINESE_REGIONS = setOf("HK", "MO", "TW")
    private val STRICT_TAG_PATTERN = Regex("([A-Za-z]{2,3})(?:-([A-Za-z]{4}))?(?:-([A-Za-z]{2}|[0-9]{3}))?")
    private val LANGUAGE_SUBTAG = Regex("[A-Za-z]{2,3}")
    private val SCRIPT_SUBTAG = Regex("[A-Za-z]{4}")
    private val REGION_SUBTAG = Regex("[A-Za-z]{2}|[0-9]{3}")

    /** Parses one `locales` value; only `language[-Script][-REGION]` is accepted (case-insensitive). */
    fun parseRequestedTag(value: String): RemoteLocaleTag {
        val match = STRICT_TAG_PATTERN.matchEntire(value)
            ?: throw IOException("Project locales contains an invalid language tag.")
        return normalized(match.groupValues[1], match.groupValues[2], match.groupValues[3])
    }

    /**
     * Parses a tag from a template file such as `res/xml/locales_config.xml`, ignoring variants and extensions.
     * Returns null when the tag has no language subtag.
     */
    fun parseTemplateTag(value: String?): RemoteLocaleTag? {
        val subtags = value?.trim()?.replace('_', '-')?.split('-')?.filter { it.isNotEmpty() } ?: return null
        val language = subtags.firstOrNull()?.takeIf { LANGUAGE_SUBTAG.matches(it) } ?: return null
        var index = 1
        val script = subtags.getOrNull(index)?.takeIf { SCRIPT_SUBTAG.matches(it) }?.also { index += 1 }
        val region = subtags.getOrNull(index)?.takeIf { REGION_SUBTAG.matches(it) }
        return normalized(language, script.orEmpty(), region.orEmpty())
    }

    /** Builds the tag of an `resources.arsc` configuration; null for configurations without a language. */
    fun fromResourceConfig(language: String?, script: String?, region: String?): RemoteLocaleTag? {
        val normalizedLanguage = language?.takeIf { LANGUAGE_SUBTAG.matches(it) } ?: return null
        return normalized(
            normalizedLanguage,
            script?.takeIf { SCRIPT_SUBTAG.matches(it) }.orEmpty(),
            region?.takeIf { REGION_SUBTAG.matches(it) }.orEmpty(),
        )
    }

    /** Requested tags plus English, without duplicates; English keeps devices with several languages on English. */
    fun effectiveTags(requested: List<RemoteLocaleTag>): List<RemoteLocaleTag> {
        val result = LinkedHashSet(requested)
        result += ENGLISH_TAG
        return result.toList()
    }

    /** Whether resources qualified with [config] can be used by an application running in [wanted]. */
    fun canServe(config: RemoteLocaleTag, wanted: RemoteLocaleTag): Boolean {
        if (config.language != wanted.language) return false
        val configScript = config.effectiveScript
        val wantedScript = wanted.effectiveScript
        if (configScript != null && wantedScript != null && configScript != wantedScript) return false
        return config.region == null || config.region == wanted.region
    }

    fun retainsConfig(config: RemoteLocaleTag, effective: List<RemoteLocaleTag>): Boolean {
        return effective.any { canServe(config, it) }
    }

    /** A system language list entry stays only when retained resources still translate it; English always stays. */
    fun retainsLocaleConfigEntry(entry: RemoteLocaleTag, retainedConfigs: Collection<RemoteLocaleTag>): Boolean {
        return entry.language == ENGLISH || retainedConfigs.any { canServe(it, entry) }
    }

    fun likelyScript(language: String, region: String?): String? {
        if (language != "zh") return null
        return if (region in TRADITIONAL_CHINESE_REGIONS) "Hant" else "Hans"
    }

    private fun normalized(language: String, script: String, region: String): RemoteLocaleTag {
        return RemoteLocaleTag(
            language = language.lowercase(Locale.ROOT),
            script = script.takeIf { it.isNotEmpty() }?.let {
                it.substring(0, 1).uppercase(Locale.ROOT) + it.substring(1).lowercase(Locale.ROOT)
            },
            region = region.takeIf { it.isNotEmpty() }?.uppercase(Locale.ROOT),
        )
    }
}
