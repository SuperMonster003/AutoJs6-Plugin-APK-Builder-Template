package org.autojs.plugin.apkbuilder.template.impl

import com.reandroid.arsc.chunk.PackageBlock
import com.reandroid.arsc.chunk.TableBlock
import com.reandroid.arsc.chunk.TypeBlock
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import com.reandroid.arsc.value.Entry
import com.reandroid.arsc.value.ValueType
import java.io.File
import java.io.IOException

/**
 * Removes the languages a project did not retain from an extracted template (P3 "retained languages").
 *
 * Default resources are never touched. Locale-qualified configurations are removed from `resources.arsc`
 * and the table string pool is compacted; files that only those configurations referenced are deleted;
 * `xml/locales_config` keeps only the languages that still have resources, so the system application
 * language list matches the APK. Runs before the package name rewrite, which reads the trimmed table.
 */
internal object RemoteApkLocaleTrimmer {

    internal const val RESOURCES_ARSC = "resources.arsc"
    internal const val LOCALE_CONFIG_TYPE = "xml"
    internal const val LOCALE_CONFIG_NAME = "locales_config"
    private const val LOCALE_ELEMENT = "locale"
    private const val ANDROID_NAME_ATTRIBUTE_ID = 0x01010003
    private const val RESOURCE_FILE_PREFIX = "res/"

    data class Result(
        val effectiveTags: List<String>,
        val unknownTags: List<String>,
        val retainedLocales: List<String>,
        val removedLocales: List<String>,
        val arscBytesBefore: Long,
        val arscBytesAfter: Long,
        val deletedFiles: List<String>,
        val localeConfigEntries: List<String>?,
    )

    internal data class TableTrim(
        val retainedLocales: Set<RemoteLocaleTag>,
        val removedLocales: Set<RemoteLocaleTag>,
        val removedTypeBlocks: Int,
        val orphanFiles: Set<String>,
    )

    fun trim(
        buildDir: File,
        requestedTags: List<RemoteLocaleTag>,
        ensureActive: () -> Unit = {},
    ): Result {
        val arscFile = File(buildDir, RESOURCES_ARSC)
        if (!arscFile.isFile) {
            throw IOException("Template resources.arsc is missing.")
        }
        val bytesBefore = arscFile.length()
        val table = TableBlock.load(arscFile)
        val effective = RemoteApkLocaleSelection.effectiveTags(requestedTags)
        val available = collectLocales(table)
        val unknown = requestedTags.filter { requested ->
            requested.language != RemoteApkLocaleSelection.ENGLISH &&
                available.none { RemoteApkLocaleSelection.canServe(it, requested) }
        }
        ensureActive()
        val tableTrim = trimTable(table) { RemoteApkLocaleSelection.retainsConfig(it, effective) }
        ensureActive()

        val deletedFiles = ArrayList<String>()
        if (tableTrim.removedTypeBlocks > 0) {
            writeAtomically(arscFile) { target -> table.writeBytes(target) }
            tableTrim.orphanFiles.sorted().forEach { path ->
                ensureActive()
                if (deleteResourceFile(buildDir, path)) {
                    deletedFiles += path
                }
            }
        }
        val localeConfigEntries = filterLocaleConfig(buildDir, table, tableTrim.retainedLocales)
        return Result(
            effectiveTags = effective.map { it.languageTag },
            unknownTags = unknown.map { it.languageTag },
            retainedLocales = tableTrim.retainedLocales.map { it.languageTag }.sorted(),
            removedLocales = tableTrim.removedLocales.map { it.languageTag }.sorted(),
            arscBytesBefore = bytesBefore,
            arscBytesAfter = arscFile.length(),
            deletedFiles = deletedFiles,
            localeConfigEntries = localeConfigEntries,
        )
    }

    /** Removes every locale-qualified configuration for which [retain] is false and compacts the string pools. */
    internal fun trimTable(table: TableBlock, retain: (RemoteLocaleTag) -> Boolean): TableTrim {
        val retained = LinkedHashSet<RemoteLocaleTag>()
        val removed = LinkedHashSet<RemoteLocaleTag>()
        val removedFiles = HashSet<String>()
        var removedTypeBlocks = 0
        table.forEach { packageBlock ->
            packageBlock.listSpecTypePairs().forEach { specTypePair ->
                specTypePair.typeBlockArray.removeIf { typeBlock ->
                    val locale = localeOf(typeBlock) ?: return@removeIf false
                    if (retain(locale)) {
                        retained += locale
                        return@removeIf false
                    }
                    removed += locale
                    removedTypeBlocks += 1
                    release(typeBlock, removedFiles)
                    true
                }
            }
        }
        if (removedTypeBlocks == 0) {
            return TableTrim(retained, removed, 0, emptySet())
        }
        // Without nulling every entry first, ARSCLib keeps the string references and the pool never shrinks.
        table.refreshFull()
        val stillReferenced = HashSet<String>()
        table.forEach { packageBlock -> collectResourceFiles(packageBlock, stillReferenced) }
        return TableTrim(retained, removed - retained, removedTypeBlocks, removedFiles - stillReferenced)
    }

    internal fun collectLocales(table: TableBlock): Set<RemoteLocaleTag> {
        val result = LinkedHashSet<RemoteLocaleTag>()
        table.forEach { packageBlock ->
            packageBlock.listSpecTypePairs().forEach { specTypePair ->
                specTypePair.typeBlocks.forEach { typeBlock -> localeOf(typeBlock)?.let(result::add) }
            }
        }
        return result
    }

    private fun localeOf(typeBlock: TypeBlock): RemoteLocaleTag? {
        val config = typeBlock.resConfig ?: return null
        return RemoteApkLocaleSelection.fromResourceConfig(config.language, config.localeScript, config.region)
    }

    private fun release(typeBlock: TypeBlock, removedFiles: MutableSet<String>) {
        val entries = ArrayList<Entry>()
        typeBlock.entryArray.iterator(true).forEach { entries += it }
        entries.forEach { entry ->
            resourceFileOf(entry)?.let(removedFiles::add)
            entry.setNull(true)
        }
        typeBlock.destroy()
    }

    private fun collectResourceFiles(packageBlock: PackageBlock, target: MutableSet<String>) {
        packageBlock.listSpecTypePairs().forEach { specTypePair ->
            specTypePair.typeBlocks.forEach { typeBlock ->
                typeBlock.entryArray.iterator(true).forEach { entry ->
                    resourceFileOf(entry)?.let(target::add)
                }
            }
        }
    }

    private fun resourceFileOf(entry: Entry): String? {
        if (entry.isNull || entry.isComplex) return null
        val value = entry.resValue ?: return null
        if (value.valueType != ValueType.STRING) return null
        return value.valueAsString?.takeIf { it.startsWith(RESOURCE_FILE_PREFIX) }
    }

    private fun deleteResourceFile(buildDir: File, path: String): Boolean {
        val normalized = runCatching { RemoteZipExtractor.normalizeRelativePath(path, "resource file path") }
            .getOrNull()
            ?.takeIf { it.startsWith(RESOURCE_FILE_PREFIX) }
            ?: return false
        val root = buildDir.canonicalFile
        val file = File(root, normalized).canonicalFile
        if (!file.path.startsWith(root.path + File.separator) || !file.isFile) {
            return false
        }
        if (!file.delete()) {
            throw IOException("Failed to delete resource file of a removed language: $normalized")
        }
        return true
    }

    /** Returns the remaining entries, or null when the template has no `xml/locales_config` file. */
    private fun filterLocaleConfig(
        buildDir: File,
        table: TableBlock,
        retainedLocales: Set<RemoteLocaleTag>,
    ): List<String>? {
        val path = table.firstNotNullOfOrNull { packageBlock ->
            packageBlock.getEntry("", LOCALE_CONFIG_TYPE, LOCALE_CONFIG_NAME)?.let(::resourceFileOf)
        } ?: return null
        val normalized = RemoteZipExtractor.normalizeRelativePath(path, "locale config path")
        val file = File(buildDir, normalized)
        if (!file.isFile) return null

        val document = ResXmlDocument()
        try {
            document.readBytes(file)
        } catch (error: IOException) {
            throw IOException("Template locale config cannot be read.", error)
        }
        val root = document.documentElement ?: return null
        val kept = ArrayList<String>()
        val removedAny = root.removeElementsIf { element ->
            if (element.name != LOCALE_ELEMENT) return@removeElementsIf false
            val attribute = element.searchAttributeByResourceId(ANDROID_NAME_ATTRIBUTE_ID)
            val value = attribute?.valueAsString ?: attribute?.valueString
            val tag = RemoteApkLocaleSelection.parseTemplateTag(value)
            val keep = tag == null || RemoteApkLocaleSelection.retainsLocaleConfigEntry(tag, retainedLocales)
            if (keep) {
                value?.let(kept::add)
            }
            !keep
        }
        if (removedAny) {
            document.refreshFull()
            writeAtomically(file) { target -> document.writeBytes(target) }
        }
        return kept
    }

    private fun writeAtomically(file: File, write: (File) -> Unit) {
        val temporary = File(file.parentFile, "${file.name}.locales.tmp")
        if (temporary.exists() && !temporary.delete()) {
            throw IOException("Failed to clear temporary file: ${temporary.path}")
        }
        write(temporary)
        if (!file.delete() || !temporary.renameTo(file)) {
            temporary.delete()
            throw IOException("Failed to replace ${file.name} after removing languages.")
        }
    }
}
