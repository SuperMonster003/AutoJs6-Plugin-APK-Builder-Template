package org.autojs.plugin.apkbuilder.template.impl

import com.reandroid.arsc.chunk.TableBlock
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Properties
import java.util.concurrent.TimeUnit
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import zhao.arsceditor.ResDecoder.ARSCDecoder

class RemoteApkLocaleTrimmerTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun syntheticTemplateKeepsDefaultEnglishAndSelectedLanguage() {
        val buildDir = temporaryFolder.newFolder("synthetic")
        writeSyntheticTemplate(buildDir)
        val before = File(buildDir, "resources.arsc").length()

        val result = RemoteApkLocaleTrimmer.trim(buildDir, listOf(tag("zh-Hans"), tag("pt")))

        assertEquals(listOf("zh-Hans", "pt", "en"), result.effectiveTags)
        assertEquals(listOf("pt"), result.unknownTags)
        assertEquals(listOf("en", "zh"), result.retainedLocales)
        assertEquals(listOf("ja", "zh-TW"), result.removedLocales)
        assertEquals(listOf("res/help-ja.md", "res/help-zh-TW.md"), result.deletedFiles)
        assertEquals(listOf("zh", "en"), result.localeConfigEntries)
        assertEquals(before, result.arscBytesBefore)
        assertTrue(result.arscBytesAfter < before)
        assertTrue(File(buildDir, "res/help.md").isFile)
        assertTrue(File(buildDir, "res/help-zh.md").isFile)
        assertTrue(File(buildDir, "res/shared.md").isFile)

        val table = TableBlock.load(File(buildDir, "resources.arsc"))
        val strings = table.tableStringPool.strings.asSequence().toSet()
        assertTrue("Hello" in strings)
        assertTrue("Hello (en)" in strings)
        assertTrue("Hello (zh)" in strings)
        assertFalse("Hello (ja)" in strings)
        assertFalse("Hello (zh-TW)" in strings)
        assertEquals(setOf("en", "zh"), RemoteApkLocaleTrimmer.collectLocales(table).map { it.languageTag }.toSet())
        assertEquals(listOf("zh", "en"), readLocaleConfig(File(buildDir, "res/locales.xml")))
    }

    @Test
    fun syntheticTemplateSelectionThatMatchesEverythingLeavesFilesUntouched() {
        val buildDir = temporaryFolder.newFolder("all")
        writeSyntheticTemplate(buildDir)
        val arsc = File(buildDir, "resources.arsc")
        val localeConfig = File(buildDir, "res/locales.xml")
        val arscBytes = arsc.readBytes()
        val localeConfigBytes = localeConfig.readBytes()

        val result = RemoteApkLocaleTrimmer.trim(buildDir, listOf(tag("ja"), tag("zh"), tag("zh-TW")))

        assertEquals(emptyList<String>(), result.removedLocales)
        assertEquals(emptyList<String>(), result.deletedFiles)
        assertTrue(arscBytes.contentEquals(arsc.readBytes()))
        assertTrue(localeConfigBytes.contentEquals(localeConfig.readBytes()))
    }

    @Test
    fun englishOnlySelectionStillListsEnglishInTheSystemLanguageList() {
        val buildDir = temporaryFolder.newFolder("english")
        writeSyntheticTemplate(buildDir)

        val result = RemoteApkLocaleTrimmer.trim(buildDir, listOf(tag("en")))

        assertEquals(listOf("en"), result.retainedLocales)
        assertEquals(listOf("en"), result.localeConfigEntries)
        assertEquals(emptyList<String>(), result.unknownTags)
    }

    /**
     * P3.1 sample: the Runtime Kit template. Prints the measured bytes; checks the result with ARSCLib, the
     * package name rewrite and, when the Android SDK is available, `aapt2 dump`.
     */
    @Test
    fun runtimeKitTemplateTrimsToChineseAndEnglish() {
        val templateApk = templateApkOrNull()
        assumeTrue("Runtime Kit template.apk is not available", templateApk != null)
        val buildDir = temporaryFolder.newFolder("template")
        val extracted = extractTemplate(requireNotNull(templateApk), buildDir)
        val originalArsc = File(buildDir, "resources.arsc").readBytes()

        val result = RemoteApkLocaleTrimmer.trim(buildDir, listOf(tag("zh-Hans")))

        assertEquals(listOf("en", "zh"), result.retainedLocales)
        assertTrue(result.removedLocales.containsAll(listOf("ja", "zh-HK", "zh-TW")))
        assertEquals(listOf("zh", "en"), result.localeConfigEntries)
        assertTrue(result.arscBytesAfter < result.arscBytesBefore)
        println("template resources.arsc: all=${result.arscBytesBefore} {default,zh,en}=${result.arscBytesAfter}")
        println("template language files deleted: ${result.deletedFiles.size}")
        // Templates before the host's inrt-slim P4.4 (6.8.1) had one language-only resource file per language; P4.4
        // moved them to the host flavor, so the list may be empty (file deletion is covered by the synthetic template
        // above). zh-CN: 宿主 P4.4 之后模板没有只属于某种语言的资源文件, 列表可以为空.
        result.deletedFiles.forEach { assertFalse(File(buildDir, it).exists()) }

        listOf("default+zh" to setOf("zh"), "default" to emptySet()).forEach { (label, keep) ->
            val table = TableBlock.load(ByteArrayInputStream(originalArsc))
            RemoteApkLocaleTrimmer.trimTable(table) { it.languageTag in keep }
            val output = ByteArrayOutputStream()
            table.writeBytes(output)
            assertTrue(output.size() < originalArsc.size)
            println("template resources.arsc: {$label}=${output.size()}")
        }

        val renamed = File(buildDir, "renamed.arsc")
        BufferedInputStream(FileInputStream(File(buildDir, "resources.arsc"))).use { input ->
            BufferedOutputStream(FileOutputStream(renamed)).use { output ->
                ARSCDecoder(input, null, false).CloneArsc(output, "org.example.locales", true)
            }
        }
        val renamedTable = TableBlock.load(renamed)
        assertEquals("org.example.locales", renamedTable.pickOne().name)
        assertEquals(setOf("en", "zh"), RemoteApkLocaleTrimmer.collectLocales(renamedTable).map { it.languageTag }.toSet())

        val aapt2 = aapt2OrNull() ?: return
        // Same order as the builder: the renamed table replaces resources.arsc before packaging.
        renamed.copyTo(File(buildDir, "resources.arsc"), overwrite = true)
        val apk = File(buildDir, "trimmed.apk")
        repack(templateApk, buildDir, extracted, apk)
        val configurations = run(aapt2.path, "dump", "configurations", apk.path)
        val locales = configurations.lines().map(String::trim).filter { Regex("[a-z]{2,3}(-r[A-Z]{2})?").matches(it) }
        assertEquals(setOf("en", "zh"), locales.toSet())
        val resources = run(aapt2.path, "dump", "resources", apk.path)
        assertTrue(resources.contains("resource 0x7f"))
        assertTrue(resources.contains("name=org.example.locales"))
        val localeConfigPath = TableBlock.load(File(buildDir, "resources.arsc")).pickOne()
            .getEntry("", "xml", "locales_config")?.resValue?.valueAsString
        if (localeConfigPath != null) {
            val tree = run(aapt2.path, "dump", "xmltree", "--file", localeConfigPath, apk.path)
            assertEquals(2, Regex("E: locale \\(").findAll(tree).count())
        }
        println("template aapt2 dump checks passed: build-tools ${aapt2.parentFile?.name}")
    }

    private fun tag(value: String) = RemoteApkLocaleSelection.parseRequestedTag(value)

    private fun writeSyntheticTemplate(buildDir: File) {
        val table = TableBlock()
        val packageBlock = table.newPackage(0x7f, "org.autojs.autojs6.inrt")
        listOf("" to "Hello", "en" to "Hello (en)", "zh" to "Hello (zh)", "zh-rTW" to "Hello (zh-TW)", "ja" to "Hello (ja)")
            .forEach { (qualifiers, text) -> packageBlock.getOrCreate(qualifiers, "string", "greeting").setValueAsString(text) }
        packageBlock.getOrCreate("ja", "string", "only_ja").setValueAsString("Japanese only")
        packageBlock.getOrCreate("", "string", "only_ja").setValueAsString("Default only")
        listOf("" to "res/help.md", "zh" to "res/help-zh.md", "zh-rTW" to "res/help-zh-TW.md", "ja" to "res/help-ja.md")
            .forEach { (qualifiers, path) ->
                packageBlock.getOrCreate(qualifiers, "raw", "help").setValueAsString(path)
                File(buildDir, path).apply { parentFile?.mkdirs() }.writeText(path)
            }
        packageBlock.getOrCreate("", "raw", "shared").setValueAsString("res/shared.md")
        packageBlock.getOrCreate("ja", "raw", "shared").setValueAsString("res/shared.md")
        File(buildDir, "res/shared.md").writeText("shared")
        packageBlock.getOrCreate("", "xml", "locales_config").setValueAsString("res/locales.xml")
        table.refreshFull()
        table.writeBytes(File(buildDir, "resources.arsc"))

        val document = ResXmlDocument()
        val root = document.getOrCreateElement("locale-config")
        listOf("zh", "zh-Hant-TW", "en", "ja").forEach { locale ->
            root.newElement("locale").getOrCreateAndroidAttribute("name", 0x01010003).setValueAsString(locale)
        }
        document.refreshFull()
        document.writeBytes(File(buildDir, "res/locales.xml"))
    }

    private fun readLocaleConfig(file: File): List<String> {
        val document = ResXmlDocument()
        document.readBytes(file)
        return document.documentElement.listElements("locale").mapNotNull { element ->
            element.searchAttributeByResourceId(0x01010003)?.let { it.valueAsString ?: it.valueString }
        }
    }

    private fun templateApkOrNull(): File? {
        val configured = System.getProperty("autojs.apkBuilder.test.templateApk")?.let(::File)
        return listOfNotNull(configured, File("../runtime-kit/template.apk"), File("runtime-kit/template.apk"))
            .firstOrNull { it.isFile }
    }

    /**
     * Extracts only what the trimmer touches: the table, the manifest, the locale config and every file referenced
     * by a locale-qualified configuration. The template uses shortened, case-sensitive file names (`res/Br.xml`,
     * `res/br.xml`), which collide on case-insensitive file systems; the plugin itself extracts into the
     * case-sensitive application cache on the device.
     */
    private fun extractTemplate(templateApk: File, buildDir: File): Set<String> {
        ZipFile(templateApk).use { zip ->
            val table = zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) }
            val names = linkedSetOf("resources.arsc", "AndroidManifest.xml")
            table.forEach { packageBlock ->
                packageBlock.getEntry("", "xml", "locales_config")?.resValue?.valueAsString?.let(names::add)
                packageBlock.listSpecTypePairs().forEach { specTypePair ->
                    specTypePair.typeBlocks.forEach { typeBlock ->
                        if (typeBlock.resConfig?.language != null) {
                            typeBlock.entryArray.iterator(true).forEach { entry ->
                                entry.resValue?.valueAsString?.takeIf { it.startsWith("res/") }?.let(names::add)
                            }
                        }
                    }
                }
            }
            assertEquals(names.size, names.map { it.lowercase() }.toSet().size)
            names.forEach { name ->
                val entry = requireNotNull(zip.getEntry(name)) { "Template entry is missing: $name" }
                val target = File(buildDir, name)
                target.parentFile?.mkdirs()
                zip.getInputStream(entry).use { input -> target.outputStream().use(input::copyTo) }
            }
            return names
        }
    }

    /** Writes a resources-only APK: extracted entries from [buildDir] (deleted ones are skipped), the rest unchanged. */
    private fun repack(templateApk: File, buildDir: File, extracted: Set<String>, apk: File) {
        ZipFile(templateApk).use { zip ->
            ZipOutputStream(FileOutputStream(apk)).use { output ->
                zip.entries().asSequence()
                    .filter { it.name == "resources.arsc" || it.name == "AndroidManifest.xml" || it.name.startsWith("res/") }
                    .forEach { source ->
                        val bytes = if (source.name in extracted) {
                            File(buildDir, source.name).takeIf { it.isFile }?.readBytes() ?: return@forEach
                        } else {
                            zip.getInputStream(source).use { it.readBytes() }
                        }
                        val entry = ZipEntry(source.name)
                        if (source.name == "resources.arsc") {
                            entry.method = ZipEntry.STORED
                            entry.size = bytes.size.toLong()
                            entry.compressedSize = bytes.size.toLong()
                            entry.crc = CRC32().apply { update(bytes) }.value
                        }
                        output.putNextEntry(entry)
                        output.write(bytes)
                        output.closeEntry()
                    }
            }
        }
    }

    private fun aapt2OrNull(): File? {
        val sdkDirs = listOfNotNull(
            System.getenv("ANDROID_HOME"),
            System.getenv("ANDROID_SDK_ROOT"),
            localPropertiesSdkDir(),
        ).map(::File).filter { it.isDirectory }
        return sdkDirs.asSequence()
            .flatMap { File(it, "build-tools").listFiles().orEmpty().sortedByDescending { dir -> dir.name }.asSequence() }
            .flatMap { sequenceOf(File(it, "aapt2.exe"), File(it, "aapt2")) }
            .firstOrNull { it.isFile && it.canExecute() }
    }

    private fun localPropertiesSdkDir(): String? {
        val file = listOf(File("../local.properties"), File("local.properties")).firstOrNull { it.isFile } ?: return null
        return Properties().apply { file.inputStream().use(::load) }.getProperty("sdk.dir")
    }

    private fun run(vararg command: String): String {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader(Charsets.UTF_8).readText()
        assertTrue("aapt2 timed out", process.waitFor(2, TimeUnit.MINUTES))
        assertEquals("aapt2 ${command.drop(1).take(2)} failed", 0, process.exitValue())
        return output
    }
}
