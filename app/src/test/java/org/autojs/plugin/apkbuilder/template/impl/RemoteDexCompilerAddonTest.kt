package org.autojs.plugin.apkbuilder.template.impl

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.MessageDigest

/** The dex-compiler add-on of the Runtime Kit (AutoJs6 inrt-slim P2.4). */
class RemoteDexCompilerAddonTest {

    @Test
    fun libraryIsSelectedByLabelOrAliasIgnoringCaseAndSpaces() {
        assertTrue(RemoteDexCompilerAddon.isSelected(listOf("OpenCV", "Runtime DEX Compilation")))
        assertTrue(RemoteDexCompilerAddon.isSelected(listOf("  runtime dex compilation ")))
        RemoteDexCompilerAddon.LIBRARY_ALIASES.forEach { alias ->
            assertTrue(alias, RemoteDexCompilerAddon.isSelected(listOf(alias.uppercase())))
        }
        assertFalse(RemoteDexCompilerAddon.isSelected(emptyList()))
        assertFalse(RemoteDexCompilerAddon.isSelected(listOf("R8", "D8", "OpenCV", "Runtime DEX")))
    }

    @Test
    fun declarationsAreValidated() {
        val dex = listOf(entry("classes.dex", DEX_1), entry("classes2.dex", DEX_2))
        val addon = RemoteDexCompilerAddon.of("addons/dex-compiler", dex, listOf(entry(DATABASE, RESOURCE)))
        assertEquals((DEX_1.size + DEX_2.size + RESOURCE.size).toLong(), addon.totalBytes)

        fun rejects(directory: String = "addons/dex-compiler", dexFiles: List<RemoteDexCompilerAddon.Entry> = dex,
                    resources: List<RemoteDexCompilerAddon.Entry> = emptyList()) {
            assertThrows(IOException::class.java) { RemoteDexCompilerAddon.of(directory, dexFiles, resources) }
        }
        rejects(directory = "dex-compiler")
        rejects(directory = "addons/../template")
        rejects(dexFiles = emptyList())
        rejects(dexFiles = listOf(entry("classes2.dex", DEX_1)))
        rejects(dexFiles = listOf(entry("classes.dex", DEX_1), entry("classes3.dex", DEX_2)))
        rejects(dexFiles = listOf(RemoteDexCompilerAddon.Entry("classes.dex", 4, "ABC")))
        rejects(dexFiles = listOf(RemoteDexCompilerAddon.Entry("classes.dex", 0, sha256(DEX_1))))
        listOf("AndroidManifest.xml", "resources.arsc", "classes5.dex", "lib/arm64-v8a/a.so", "res/a.xml",
            "assets/project/main.js", "META-INF/MANIFEST.MF", "kotlin/kotlin.kotlin_builtins", "../escape", "/abs").forEach {
            rejects(resources = listOf(entry(it, RESOURCE)))
        }
        rejects(resources = listOf(entry(DATABASE, RESOURCE), entry(DATABASE, RESOURCE)))
        RemoteDexCompilerAddon.of("addons/dex-compiler", dex, listOf(entry("META-INF/services/a.B", RESOURCE)))
    }

    @Test
    fun mergeAppendsDexFilesWithContiguousNumbersAndAddsResources() = withBuildDir(templateDexCount = 3) { buildDir ->
        val files = mapOf("classes.dex" to DEX_1, "classes2.dex" to DEX_2, DATABASE to RESOURCE)
        val addon = RemoteDexCompilerAddon.of(
            "addons/dex-compiler",
            listOf(entry("classes.dex", DEX_1), entry("classes2.dex", DEX_2)),
            listOf(entry(DATABASE, RESOURCE)),
        )
        val result = addon.merge(buildDir, { ByteArrayInputStream(files.getValue(it)) }, {})

        assertEquals(listOf("classes4.dex", "classes5.dex"), result.appendedDexFiles)
        assertArrayEquals(DEX_1, File(buildDir, "classes4.dex").readBytes())
        assertArrayEquals(DEX_2, File(buildDir, "classes5.dex").readBytes())
        assertArrayEquals(RESOURCE, File(buildDir, DATABASE).readBytes())
        assertEquals(5, RemoteDexCompilerAddon.templateDexCount(buildDir))
    }

    @Test
    fun mismatchedFilesAndClashingResourcesFailTheBuild() = withBuildDir(templateDexCount = 1) { buildDir ->
        val tampered = RemoteDexCompilerAddon.of("addons/dex-compiler", listOf(entry("classes.dex", DEX_1)), emptyList())
        assertThrows(IOException::class.java) {
            tampered.merge(buildDir, { ByteArrayInputStream(DEX_2) }, {})
        }
        assertFalse(File(buildDir, "classes2.dex").exists())
        val longer = RemoteDexCompilerAddon.of("addons/dex-compiler", listOf(entry("classes.dex", DEX_1)), emptyList())
        assertThrows(IOException::class.java) {
            longer.merge(buildDir, { ByteArrayInputStream(DEX_1 + DEX_1) }, {})
        }

        File(buildDir, "resources").mkdirs()
        File(buildDir, DATABASE).writeBytes(RESOURCE)
        val clashing = RemoteDexCompilerAddon.of(
            "addons/dex-compiler",
            listOf(entry("classes.dex", DEX_1)),
            listOf(entry(DATABASE, RESOURCE)),
        )
        val files = mapOf("classes.dex" to DEX_1, DATABASE to RESOURCE)
        assertThrows(IOException::class.java) {
            clashing.merge(buildDir, { ByteArrayInputStream(files.getValue(it)) }, {})
        }
    }

    @Test
    fun templateDexFilesMustBeNumberedWithoutGaps() = withBuildDir(templateDexCount = 2) { buildDir ->
        assertEquals(2, RemoteDexCompilerAddon.templateDexCount(buildDir))
        File(buildDir, "classes4.dex").writeBytes(DEX_1)
        assertThrows(IOException::class.java) { RemoteDexCompilerAddon.templateDexCount(buildDir) }
        File(buildDir, "classes4.dex").delete()
        File(buildDir, "classes.dex").delete()
        assertThrows(IOException::class.java) { RemoteDexCompilerAddon.templateDexCount(buildDir) }
    }

    private fun withBuildDir(templateDexCount: Int, block: (File) -> Unit) {
        val buildDir = Files.createTempDirectory("dex-compiler-addon").toFile()
        try {
            (1..templateDexCount).forEach { index ->
                File(buildDir, RemoteDexCompilerAddon.dexFileName(index)).writeBytes(byteArrayOf(index.toByte()))
            }
            File(buildDir, "AndroidManifest.xml").writeBytes(byteArrayOf(0))
            block(buildDir)
        } finally {
            buildDir.deleteRecursively()
        }
    }

    private fun entry(path: String, bytes: ByteArray) =
        RemoteDexCompilerAddon.Entry(path, bytes.size.toLong(), sha256(bytes))

    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private companion object {
        const val DATABASE = "resources/new_api_database.ser"
        val DEX_1 = "dex\n035\u0000first".toByteArray()
        val DEX_2 = "dex\n035\u0000second one".toByteArray()
        val RESOURCE = ByteArray(300) { it.toByte() }
    }
}
