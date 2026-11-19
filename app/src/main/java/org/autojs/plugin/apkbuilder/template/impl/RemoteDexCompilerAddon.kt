package org.autojs.plugin.apkbuilder.template.impl

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/**
 * The "dex-compiler" add-on of the Runtime Kit (AutoJs6 inrt-slim D3, S3, P2.4).
 *
 * Templates paired with AutoJs6 6.8.1 and later leave R8 out. The host builds R8 (D8) on its own for the same minSdk
 * and desugared library as the template and ships it in the Runtime Kit under [directory]: dex files plus the Java
 * resources D8 reads at run time (`resources/new_api_database.ser` and others). When a project selects the library
 * "Runtime DEX Compilation" ([isSelected]), the builder appends the dex files after the template's, keeping the
 * `classesN.dex` numbering contiguous, and adds the resources at their APK paths; every file is checked against the
 * size and SHA-256 declared in `runtime-kit.json`. Older Runtime Kits declare no add-on (their template carries R8),
 * and nothing changes for them.
 *
 * zh-CN: Runtime Kit 的 "dex-compiler" 附加件. 与 AutoJs6 6.8.1 起配对的模板不带 R8; 宿主按模板的 minSdk 与脱糖库单独编译 R8 (D8),
 * 随 Runtime Kit 放在 [directory] 下: dex 文件, 以及 D8 运行时读取的 Java 资源. 项目选中 "Runtime DEX Compilation" 时, 构建器把 dex
 * 接在模板的 dex 之后 (classesN.dex 序号保持连续), 把资源放到各自的 APK 路径, 每个文件都按 runtime-kit.json 声明的大小与 SHA-256 核对.
 * 旧的 Runtime Kit 没有附加件 (模板自带 R8), 行为不变.
 */
internal class RemoteDexCompilerAddon private constructor(
    /** Directory of the add-on inside the Runtime Kit, for example `addons/dex-compiler`. */
    val directory: String,
    /** Dex files in loading order (`classes.dex`, `classes2.dex`, ...), paths relative to [directory]. */
    val dexFiles: List<Entry>,
    /** Java resources; each path is both relative to [directory] and the path inside the APK. */
    val resources: List<Entry>,
) {

    data class Entry(val path: String, val sizeBytes: Long, val sha256: String)

    data class MergeResult(val appendedDexFiles: List<String>, val resources: List<String>)

    val totalBytes: Long
        get() = (dexFiles + resources).sumOf { it.sizeBytes }

    /**
     * Appends the add-on to an extracted template in [buildDir]. [open] reads an add-on file by its path relative to
     * [directory]. A file whose size or SHA-256 differs from the declaration fails the build, as does a resource path
     * the template already uses.
     */
    fun merge(buildDir: File, open: (String) -> InputStream, ensureActive: () -> Unit): MergeResult {
        val templateDexCount = templateDexCount(buildDir)
        val appended = dexFiles.mapIndexed { index, entry ->
            ensureActive()
            dexFileName(templateDexCount + index + 1).also { name ->
                copyVerified(entry, open, File(buildDir, name))
            }
        }
        resources.forEach { entry ->
            ensureActive()
            val target = File(buildDir, entry.path)
            if (target.exists()) {
                throw IOException("The template already contains ${entry.path} of the $ID add-on.")
            }
            target.parentFile?.let { parent ->
                if (!parent.isDirectory && !parent.mkdirs()) {
                    throw IOException("Failed to create directory for ${entry.path}.")
                }
            }
            copyVerified(entry, open, target)
        }
        return MergeResult(appended, resources.map { it.path })
    }

    private fun copyVerified(entry: Entry, open: (String) -> InputStream, target: File) {
        val digest = MessageDigest.getInstance("SHA-256")
        var total = 0L
        try {
            open(entry.path).use { input ->
                FileOutputStream(target, false).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > entry.sizeBytes) {
                            throw IOException("The $ID add-on file ${entry.path} is larger than declared.")
                        }
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                    }
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (total != entry.sizeBytes || actual != entry.sha256) {
                throw IOException("The $ID add-on file ${entry.path} does not match runtime-kit.json.")
            }
        } catch (error: Throwable) {
            target.delete()
            throw error
        }
    }

    companion object {
        const val ID = "dex-compiler"

        /** The project.json `libs` label the host writes; aliases cover hand-written project files. */
        const val LIBRARY_LABEL = "Runtime DEX Compilation"
        val LIBRARY_ALIASES = listOf(
            "runtime-dex-compilation",
            "runtime_dex_compilation",
            "runtimedexcompilation",
            "dex-compiler",
            "dex_compiler",
            "dexcompiler",
        )

        internal const val MAX_FILES = 64
        internal const val MAX_FILE_BYTES = 64L * 1024L * 1024L
        private const val BUFFER_SIZE = 256 * 1024
        private val DEX_FILE_NAME = Regex("classes([1-9][0-9]*)?\\.dex")
        private val SHA256 = Regex("[0-9a-f]{64}")

        /** Same rule as the host (`RemoteApkBuildRequestPreparer.isSelected`): trimmed, case-insensitive label or alias. */
        fun isSelected(libs: List<String>): Boolean = libs.any { value ->
            val trimmed = value.trim()
            trimmed.equals(LIBRARY_LABEL, ignoreCase = true) ||
                LIBRARY_ALIASES.any { it.equals(trimmed, ignoreCase = true) }
        }

        /** Validates a declaration read from `runtime-kit.json`; throws [IOException] when it is unusable. */
        fun of(directory: String, dexFiles: List<Entry>, resources: List<Entry>): RemoteDexCompilerAddon {
            requireNormalized(directory, "add-on directory")
            if (!directory.startsWith("addons/")) {
                throw IOException("The $ID add-on directory must be under addons/.")
            }
            if (dexFiles.isEmpty()) {
                throw IOException("The $ID add-on declares no dex files.")
            }
            if (dexFiles.size + resources.size > MAX_FILES) {
                throw IOException("The $ID add-on declares too many files.")
            }
            dexFiles.forEachIndexed { index, entry ->
                if (entry.path != dexFileName(index + 1)) {
                    throw IOException("The $ID add-on dex files must be classes.dex, classes2.dex, ... in order.")
                }
                validateEntry(entry)
            }
            val seen = HashSet<String>()
            resources.forEach { entry ->
                requireNormalized(entry.path, "add-on resource path")
                if (isReservedApkPath(entry.path)) {
                    throw IOException("The $ID add-on resource ${entry.path} uses a reserved APK path.")
                }
                if (!seen.add(entry.path.lowercase())) {
                    throw IOException("The $ID add-on declares ${entry.path} twice.")
                }
                validateEntry(entry)
            }
            return RemoteDexCompilerAddon(directory, dexFiles.toList(), resources.toList())
        }

        /** Number of `classesN.dex` files at the root of [buildDir]; they must be numbered 1..N without gaps. */
        fun templateDexCount(buildDir: File): Int {
            val indices = buildDir.listFiles().orEmpty()
                .filter { it.isFile }
                .mapNotNull { file -> DEX_FILE_NAME.matchEntire(file.name)?.let { dexFileIndex(it) } }
                .sorted()
            if (indices.isEmpty() || indices != (1..indices.size).toList()) {
                throw IOException("The template dex files are not numbered contiguously: $indices")
            }
            return indices.size
        }

        fun dexFileName(index: Int): String = if (index == 1) "classes.dex" else "classes$index.dex"

        private fun dexFileIndex(match: MatchResult): Int? {
            val digits = match.groupValues[1]
            return when {
                digits.isEmpty() -> 1
                digits == "1" -> null // classes1.dex is not loaded by Android.
                else -> digits.toIntOrNull()
            }
        }

        private fun validateEntry(entry: Entry) {
            if (entry.sizeBytes !in 1L..MAX_FILE_BYTES) {
                throw IOException("The $ID add-on file ${entry.path} has an invalid size.")
            }
            if (!SHA256.matches(entry.sha256)) {
                throw IOException("The $ID add-on file ${entry.path} has an invalid SHA-256.")
            }
        }

        private fun requireNormalized(path: String, label: String) {
            if (path.isBlank() || RemoteZipExtractor.normalizeRelativePath(path, label) != path) {
                throw IOException("The $ID $label is not a normalized relative path.")
            }
        }

        /** Paths the template owns: the manifest, the resource table, dex files, native libraries, resources and assets. */
        private fun isReservedApkPath(path: String): Boolean {
            val lower = path.lowercase()
            val firstSegment = lower.substringBefore('/')
            return lower == "androidmanifest.xml" ||
                lower == "resources.arsc" ||
                DEX_FILE_NAME.matches(lower) ||
                firstSegment in setOf("lib", "res", "assets", "kotlin") ||
                (firstSegment == "meta-inf" && !lower.startsWith("meta-inf/services/"))
        }
    }
}
