package org.autojs.plugin.apkbuilder.template.impl

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.reandroid.arsc.chunk.TableBlock
import com.mcal.apksigner.ApkSigner
import org.autojs.plugin.apkbuilder.template.ApkBuildProgress
import org.autojs.plugin.apkbuilder.template.ApkBuildRequest
import org.autojs.plugin.apkbuilder.template.ApkBuildRequestExtraKeys
import zhao.arsceditor.ResDecoder.ARSCDecoder
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import org.json.JSONObject

internal class RemoteApkLightweightBuilder(
    context: Context,
    private val request: ApkBuildRequest,
    private val workspace: RemoteApkBuildWorkspace,
    private val projectConfig: RemoteProjectConfig,
    private val cancelSignal: AtomicBoolean,
    private val progress: (ApkBuildProgress) -> Unit,
) {

    private val appContext = context.applicationContext

    data class Output(
        val apkFile: File,
        val outputFileName: String,
        val sha256: String,
        val updatedProjectConfigJson: String,
        val warnings: ArrayList<String>,
        val extras: Bundle,
    )

    fun build(): Output {
        val buildDir = File(workspace.root, "apk-workspace")
        val outputApk = File(workspace.root, sanitizeOutputFileName(request.outputFileName))

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_PREPARE, "Extracting template APK", buildDir.path))
        unzipTemplate(buildDir)

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Copying remote build inputs", null))
        copyRemoteBuildInputs(buildDir, projectConfig)

        val dexCompilerSelected = RemoteDexCompilerAddon.isSelected(projectConfig.libs)
        val dexCompilerAddon = if (dexCompilerSelected) ApkBuilderTemplateMetadata.dexCompilerAddon(appContext) else null
        if (dexCompilerAddon != null) {
            ensureActive()
            mergeDexCompilerAddon(buildDir, dexCompilerAddon)
        }

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Configuring AndroidManifest.xml", projectConfig.packageName))
        configureManifest(buildDir, projectConfig)

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Pruning native libraries", null))
        pruneNativeLibrariesByAbiPolicy(buildDir, projectConfig.abis)

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Copying project files", workspace.sourcePath.path))
        val updatedProjectConfigJson = updateProjectBuildInfo(projectConfig)
        copyProjectAssets(buildDir, projectConfig, updatedProjectConfigJson)

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Replacing app icon", null))
        replaceAppIconIfProvided(buildDir)

        val ignoredLocales = projectConfig.locales?.let { locales ->
            ensureActive()
            progress(
                ApkBuildProgress(
                    ApkBuildProgress.STEP_BUILD,
                    "Removing languages that are not retained",
                    locales.joinToString(", "),
                )
            )
            trimResourceLocales(buildDir, locales)
        }.orEmpty()

        ensureActive()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Rewriting resources.arsc", projectConfig.packageName))
        rewriteResourcesArsc(buildDir, projectConfig.packageName)

        repackageAndSign(buildDir, outputApk, projectConfig)

        ensureActive()
        val outputSha256 = sha256(outputApk)
        val contentNotices = RemoteBuildContentNotices.of(
            dexCompilerSelected = dexCompilerSelected,
            dexCompilerAddonAvailable = dexCompilerAddon != null,
            ignoredLocales = ignoredLocales,
        )
        return Output(
            apkFile = outputApk,
            outputFileName = outputApk.name,
            sha256 = outputSha256,
            updatedProjectConfigJson = updatedProjectConfigJson,
            warnings = arrayListOf(
                "Remote APK build currently uses a lightweight plugin-side builder.",
            ).apply {
                addAll(contentNotices.warnings)
            },
            extras = Bundle().apply {
                putString("builder", "lightweight")
                putString("workspace", workspace.root.path)
                putString("projectSource", workspace.sourcePath.path)
                contentNotices.writeTo(this)
            },
        )
    }

    private fun unzipTemplate(targetDir: File) {
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        if (!targetDir.mkdirs()) {
            throw IOException("Failed to create APK build directory: ${targetDir.path}")
        }
        ZipInputStream(appContext.assets.open(TEMPLATE_APK_ASSET).buffered(BUFFER_SIZE)).use { zip ->
            val canonicalRoot = targetDir.canonicalFile
            while (true) {
                val entry = zip.nextEntry ?: break
                extractZipEntry(zip, entry, canonicalRoot)
                zip.closeEntry()
            }
        }
    }

    private fun copyRemoteBuildInputs(buildDir: File, projectConfig: RemoteProjectConfig) {
        val requiredLibs = resolveRequiredHostNativeLibraries(projectConfig)
        val abis = projectConfig.abis.orEmpty().distinct()
        val archiveFile = workspace.nativeLibrariesArchiveFile

        if (archiveFile != null) {
            unzipBuildInputsArchive(archiveFile, buildDir)
        }

        if (requiredLibs.isEmpty() || abis.isEmpty()) {
            return
        }

        if (archiveFile == null) {
            throw RemoteApkBuildUnsupportedException(
                "Remote APK build requires native libraries, but the host did not provide a build input archive."
            )
        }

        val missing = buildList {
            abis.forEach { abi ->
                requiredLibs.forEach { soName ->
                    if (!File(buildDir, "lib/$abi/$soName").isFile) {
                        add("$abi/$soName")
                    }
                }
            }
        }
        if (missing.isNotEmpty()) {
            throw RemoteApkBuildUnsupportedException(
                "Remote APK build cannot find required host native libraries: ${missing.joinToString(", ")}"
            )
        }
    }

    /**
     * "Runtime DEX Compilation" (AutoJs6 inrt-slim D3, P2.4): appends the dex-compiler add-on of the Runtime Kit. A kit
     * without the add-on (older kits, whose template carries R8) leaves the template as it is; the result then reports
     * it in the extras field [org.autojs.plugin.apkbuilder.template.ApkBuildResultExtraKeys.DEX_COMPILER_ADDON_MISSING],
     * which AutoJs6 reads to show its own translation, and in an English warning ([RemoteBuildContentNotices]).
     */
    private fun mergeDexCompilerAddon(buildDir: File, addon: RemoteDexCompilerAddon) {
        progress(ApkBuildProgress(ApkBuildProgress.STEP_BUILD, "Adding the runtime DEX compiler", addon.directory))
        val result = addon.merge(
            buildDir = buildDir,
            open = { path -> appContext.assets.open(ApkBuilderTemplateMetadata.addonAssetPath(addon, path)) },
            ensureActive = ::ensureActive,
        )
        Log.d(TAG, "Runtime DEX compiler added: ${result.appendedDexFiles}, resources ${result.resources}.")
    }

    private fun resolveRequiredHostNativeLibraries(projectConfig: RemoteProjectConfig): List<String> {
        val selectedLibs = projectConfig.libs.toSet()
        return (DEFAULT_NATIVE_LIBRARIES + selectedLibs.flatMap { BUILTIN_NATIVE_LIBRARIES_BY_LABEL[it].orEmpty() })
            .distinct()
    }

    private fun unzipBuildInputsArchive(zipFile: File, buildDir: File) {
        RemoteZipExtractor.extract(
            zipFile = zipFile,
            targetDir = buildDir,
            limits = RemoteZipExtractor.BUILD_INPUT_ARCHIVE_LIMITS,
            expectedUncompressedBytes = RemoteBuildStoragePolicy.declaredNativeUncompressedBytes(
                request.extras,
            ),
            checkActive = ::ensureActive,
            validateEntry = RemoteZipExtractor::validateBuildInputEntry,
        )
    }

    private fun extractZipEntry(zip: ZipInputStream, entry: ZipEntry, root: File) {
        ensureActive()
        val name = entry.name.replace('\\', '/')
        if (name.isBlank() || name.startsWith('/') || name.split('/').any { it == ".." }) {
            throw IOException("Unsafe template APK entry: ${entry.name}")
        }
        val out = File(root, name).canonicalFile
        if (!out.path.startsWith(root.path + File.separator) && out.path != root.path) {
            throw IOException("Template APK entry escapes build directory: ${entry.name}")
        }
        if (entry.isDirectory) {
            if (!out.exists() && !out.mkdirs()) {
                throw IOException("Failed to create APK directory: ${out.path}")
            }
            return
        }
        out.parentFile?.let { parent ->
            if (!parent.exists() && !parent.mkdirs()) {
                throw IOException("Failed to create APK parent directory: ${parent.path}")
            }
        }
        FileOutputStream(out, false).use { output ->
            zip.copyTo(output, BUFFER_SIZE)
            output.flush()
        }
    }

    private fun configureManifest(buildDir: File, projectConfig: RemoteProjectConfig) {
        val manifestFile = File(buildDir, "AndroidManifest.xml")
        val editor = RemoteApkManifestEditor(FileInputStream(manifestFile))
            .setAppName(projectConfig.name)
            .setPackageName(projectConfig.packageName)
            .setVersionName(projectConfig.versionName)
            .setVersionCode(projectConfig.versionCode)
            .setPermissions(projectConfig.permissions)
            .setServiceDeclarations(
                projectConfig.accessibilityService,
                projectConfig.notificationListenerService,
            )

        if (!projectConfig.splashVisible) {
            resolveSplashThemeReplacement(buildDir)?.let { (splashThemeId, noSplashThemeId) ->
                editor.setSplashThemeReplacement(splashThemeId, noSplashThemeId)
            }
        }
        editor.commit().writeTo(FileOutputStream(manifestFile, false))
    }

    private fun resolveSplashThemeReplacement(buildDir: File): Pair<Int, Int>? {
        return runCatching {
            val tableBlock = TableBlock.load(File(buildDir, "resources.arsc"))
            val packageBlock = tableBlock.getOrCreatePackage(0x7f, BuildConfig.TEMPLATE_PACKAGE_NAME).also {
                tableBlock.currentPackage = it
            }
            val splashThemeId = packageBlock.getEntry("", "style", "AppTheme.Splash")?.resourceId ?: 0
            val noSplashThemeId = packageBlock.getEntry("", "style", "AppTheme.SevereTransparent")?.resourceId ?: 0
            if (splashThemeId != 0 && noSplashThemeId != 0) {
                splashThemeId to noSplashThemeId
            } else {
                null
            }
        }.onFailure {
            Log.w(TAG, "Failed to resolve remote splash theme replacement.", it)
        }.getOrNull()
    }

    private fun updateProjectBuildInfo(projectConfig: RemoteProjectConfig): String {
        val build = projectConfig.json.optJSONObject(KEY_BUILD) ?: JSONObject().also {
            projectConfig.json.put(KEY_BUILD, it)
        }
        val nextNumber = when (workspace.sourceKind) {
            ApkBuildRequestExtraKeys.SOURCE_KIND_DIRECTORY ->
                (build.optLong(KEY_BUILD_NUMBER, 0L).takeIf { it > 0L }
                    ?: projectConfig.versionCode.toLong()) + 1L
            ApkBuildRequestExtraKeys.SOURCE_KIND_FILE -> projectConfig.versionCode.toLong()
            else -> throw IOException("Unsupported project source kind while updating build metadata.")
        }
        val buildTime = System.currentTimeMillis()
        build.put(KEY_BUILD_ID, generateBuildId(nextNumber, buildTime))
        build.put(KEY_BUILD_NUMBER, nextNumber)
        build.put(KEY_BUILD_TIME, buildTime)
        projectConfig.json.put(KEY_MAIN, projectConfig.mainScript)
        return projectConfig.json.toString(2)
    }

    private fun copyProjectAssets(
        buildDir: File,
        projectConfig: RemoteProjectConfig,
        projectConfigJson: String,
    ) {
        val projectAssetsDir = File(buildDir, "assets/project")
        if (projectAssetsDir.exists()) {
            projectAssetsDir.deleteRecursively()
        }
        if (!projectAssetsDir.mkdirs()) {
            throw IOException("Failed to create project assets directory: ${projectAssetsDir.path}")
        }
        val scriptEncryptor = createScriptEncryptor(projectConfig)
        val stagingDecryptor = RemoteTypeScriptStagingDecryptor.from(request)
        try {
            when (workspace.sourceKind) {
                ApkBuildRequestExtraKeys.SOURCE_KIND_DIRECTORY -> copyDirectoryContents(
                    sourceDir = workspace.sourcePath,
                    targetDir = projectAssetsDir,
                    scriptEncryptor = scriptEncryptor,
                    stagingDecryptor = stagingDecryptor,
                    relativeRoot = "",
                )
                ApkBuildRequestExtraKeys.SOURCE_KIND_FILE -> copyProjectFile(
                    source = workspace.sourcePath,
                    target = File(projectAssetsDir, DEFAULT_MAIN_SCRIPT),
                    relativePath = DEFAULT_MAIN_SCRIPT,
                    scriptEncryptor = scriptEncryptor,
                    stagingDecryptor = stagingDecryptor,
                )
                else -> throw IOException(
                    "Unsupported project source kind: ${workspace.sourceKind}",
                )
            }
            stagingDecryptor?.requireAllConsumed()
        } finally {
            stagingDecryptor?.close()
        }

        File(projectAssetsDir, CONFIG_FILE_NAME).writeText(projectConfigJson, Charsets.UTF_8)
    }

    private fun createScriptEncryptor(projectConfig: RemoteProjectConfig): RemoteScriptEncryptor {
        val buildId = projectConfig.json
            .optJSONObject(KEY_BUILD)
            ?.optString(KEY_BUILD_ID)
            ?.takeIf { it.isNotBlank() }
            ?: throw IOException("Project build id is missing.")
        val key = md5(projectConfig.packageName + projectConfig.versionName + projectConfig.mainScript)
        val initVector = md5(buildId + projectConfig.name).take(16)
        return RemoteScriptEncryptor(key, initVector)
    }

    private fun pruneNativeLibrariesByAbiPolicy(buildDir: File, abis: List<String>?) {
        if (abis.isNullOrEmpty()) {
            return
        }
        val libRoot = File(buildDir, "lib")
        if (!libRoot.isDirectory) {
            return
        }
        val allowedAbis = abis.toSet()
        libRoot.listFiles()?.forEach { abiDir ->
            ensureActive()
            if (!abiDir.isDirectory || abiDir.name in allowedAbis) {
                return@forEach
            }
            if (!abiDir.deleteRecursively()) {
                throw IOException("Failed to delete unused ABI directory: ${abiDir.path}")
            }
        }
    }

    private fun replaceAppIconIfProvided(buildDir: File) {
        val iconFile = request.extras
            ?.getString(ApkBuildRequestExtraKeys.ICON_PATH)
            ?.takeIf { it.isNotBlank() }
            ?.let(::resolveProjectArchiveEntry)
            ?.takeIf { it.isFile }
            ?: return

        val resourcesArsc = File(buildDir, "resources.arsc")
        val tableBlock = TableBlock.load(resourcesArsc)
        val packageBlock = tableBlock.getOrCreatePackage(0x7f, BuildConfig.TEMPLATE_PACKAGE_NAME).also {
            tableBlock.currentPackage = it
        }
        val iconPath = packageBlock
            .getOrCreate("", ICON_RES_DIR, ICON_NAME)
            .resValue
            .decodeValue()
        val targetIconFile = File(buildDir, iconPath).also { file ->
            file.parentFile?.let { parent ->
                if (!parent.exists() && !parent.mkdirs()) {
                    throw IOException("Failed to create icon parent directory: ${parent.path}")
                }
            }
        }
        val bitmap = RemoteApkIconPolicy.decode(iconFile)
        try {
            FileOutputStream(targetIconFile, false).use { output ->
                if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output)) {
                    throw IOException("Failed to write remote app icon.")
                }
                output.flush()
            }
        } finally {
            bitmap.recycle()
        }
        Log.d(TAG, "Remote APK icon replaced.")
    }

    private fun resolveProjectArchiveEntry(relativePath: String): File {
        val normalized = RemoteZipExtractor.normalizeRelativePath(relativePath, "project archive path")
        val canonicalRoot = workspace.projectRoot.canonicalFile
        val resolved = File(canonicalRoot, normalized).canonicalFile
        if (!resolved.path.startsWith(canonicalRoot.path + File.separator) && resolved.path != canonicalRoot.path) {
            throw IOException("Project archive path escapes workspace.")
        }
        return resolved
    }

    private fun copyDirectoryContents(
        sourceDir: File,
        targetDir: File,
        scriptEncryptor: RemoteScriptEncryptor,
        stagingDecryptor: RemoteTypeScriptStagingDecryptor?,
        relativeRoot: String,
    ) {
        sourceDir.listFiles()?.forEach { child ->
            val target = File(targetDir, child.name)
            val relativePath = if (relativeRoot.isEmpty()) {
                child.name
            } else {
                "$relativeRoot/${child.name}"
            }
            if (child.isDirectory) {
                if (!target.mkdirs() && !target.isDirectory) {
                    throw IOException("Failed to create project assets directory: ${target.path}")
                }
                copyDirectoryContents(
                    child,
                    target,
                    scriptEncryptor,
                    stagingDecryptor,
                    relativePath,
                )
            } else if (child.isFile) {
                copyProjectFile(
                    child,
                    target,
                    relativePath,
                    scriptEncryptor,
                    stagingDecryptor,
                )
            }
        }
    }

    private fun copyProjectFile(
        source: File,
        target: File,
        relativePath: String,
        scriptEncryptor: RemoteScriptEncryptor,
        stagingDecryptor: RemoteTypeScriptStagingDecryptor?,
    ) {
        ensureActive()
        val stagedCleartext = stagingDecryptor?.decryptIfRequired(source, relativePath)
        if (stagedCleartext != null) {
            try {
                if (!scriptEncryptor.isJavaScriptFileName(target.name)) {
                    throw IOException(
                        "Encrypted TypeScript staging entry is not JavaScript: $relativePath",
                    )
                }
                scriptEncryptor.encryptBytes(source.name, stagedCleartext, target)
            } finally {
                stagedCleartext.fill(0)
            }
            return
        }
        if (scriptEncryptor.isJavaScriptFileName(target.name)) {
            scriptEncryptor.encryptFile(source, target)
        } else {
            copyFile(source, target)
        }
    }

    private fun copyFile(source: File, target: File) {
        ensureActive()
        target.parentFile?.let { parent ->
            if (!parent.exists() && !parent.mkdirs()) {
                throw IOException("Failed to create parent directory: ${parent.path}")
            }
        }
        FileInputStream(source).use { input ->
            FileOutputStream(target, false).use { output ->
                input.copyTo(output, BUFFER_SIZE)
                output.flush()
            }
        }
    }

    /**
     * Runs before the package name rewrite so ARSCLib still sees the template package. Returns the project locales
     * that the template does not provide; the result reports them in the extras field
     * [org.autojs.plugin.apkbuilder.template.ApkBuildResultExtraKeys.IGNORED_LOCALES], which AutoJs6 reads to show its
     * own translation, and in an English warning ([RemoteBuildContentNotices]).
     */
    private fun trimResourceLocales(
        buildDir: File,
        locales: List<RemoteLocaleTag>,
    ): List<String> {
        val result = RemoteApkLocaleTrimmer.trim(buildDir, locales, ::ensureActive)
        Log.d(
            TAG,
            "Retained languages ${result.retainedLocales}, removed ${result.removedLocales}; " +
                "resources.arsc ${result.arscBytesBefore} -> ${result.arscBytesAfter} bytes; " +
                "${result.deletedFiles.size} language files deleted.",
        )
        return result.unknownTags
    }

    private fun rewriteResourcesArsc(buildDir: File, packageName: String) {
        val oldArsc = File(buildDir, "resources.arsc")
        val newArsc = File(buildDir, "resources.arsc.new")
        BufferedInputStream(FileInputStream(oldArsc), BUFFER_SIZE).use { input ->
            BufferedOutputStream(FileOutputStream(newArsc, false), BUFFER_SIZE).use { output ->
                ARSCDecoder(input, null, false).CloneArsc(output, packageName, true)
            }
        }
        if (!oldArsc.delete()) {
            throw IOException("Failed to replace resources.arsc: ${oldArsc.path}")
        }
        if (!newArsc.renameTo(oldArsc)) {
            copyFile(newArsc, oldArsc)
            if (!newArsc.delete()) {
                throw IOException("Failed to delete temporary resources.arsc: ${newArsc.path}")
            }
        }
    }

    private fun repackageAndSign(buildDir: File, outputApk: File, projectConfig: RemoteProjectConfig) {
        val unsignedApk = File(workspace.root, "${outputApk.name}.unsigned.apk")
        if (unsignedApk.exists()) {
            unsignedApk.delete()
        }
        if (outputApk.exists()) {
            outputApk.delete()
        }
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Creating unsigned APK", unsignedApk.path))
        packageUnsignedApk(buildDir, unsignedApk)
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Unsigned APK created", unsignedApk.path))
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Processing", "Re-signing APK"))
        signApk(unsignedApk, outputApk, projectConfig)
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Sign completed", outputApk.path))
        unsignedApk.delete()
    }

    private fun packageUnsignedApk(buildDir: File, unsignedApk: File) {
        RemoteUnsignedApkWriter.write(buildDir, unsignedApk, ::ensureActive)
    }

    private fun signApk(unsignedApk: File, outputApk: File, projectConfig: RemoteProjectConfig) {
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Preparing keystore", null))
        val signing = resolveSigningConfig()
        progress(ApkBuildProgress(ApkBuildProgress.STEP_SIGN, "Using keystore", signing.keyStoreFile.path))
        val signer = ApkSigner(unsignedApk, outputApk).apply {
            useDefaultSignatureVersion = false
            v1SigningEnabled = "V1" in projectConfig.signatureScheme
            v2SigningEnabled = "V2" in projectConfig.signatureScheme
            v3SigningEnabled = "V3" in projectConfig.signatureScheme
            v4SigningEnabled = "V4" in projectConfig.signatureScheme
        }
        if (!signer.signRelease(signing.keyStoreFile, signing.password, signing.alias, signing.aliasPassword)) {
            throw IOException("Failed to sign remote APK with scheme: ${projectConfig.signatureScheme}")
        }
    }

    private fun resolveSigningConfig(): SigningConfig {
        val customKeyStore = workspace.keyStoreFile
        if (customKeyStore != null) {
            return SigningConfig(
                keyStoreFile = customKeyStore,
                password = request.keyStorePassword ?: throw IOException("Remote build keystore password is missing."),
                alias = request.keyAlias ?: throw IOException("Remote build keystore alias is missing."),
                aliasPassword = request.keyAliasPassword ?: request.keyStorePassword
                ?: throw IOException("Remote build key alias password is missing."),
            )
        }
        val defaultKeyStore = File(workspace.root, "default_key_store.bks")
        appContext.assets.open(DEFAULT_KEY_STORE_ASSET).use { input ->
            FileOutputStream(defaultKeyStore, false).use { output ->
                input.copyTo(output, BUFFER_SIZE)
                output.flush()
            }
        }
        return SigningConfig(
            keyStoreFile = defaultKeyStore,
            password = DEFAULT_KEY_STORE_PASSWORD,
            alias = DEFAULT_KEY_ALIAS,
            aliasPassword = DEFAULT_KEY_ALIAS_PASSWORD,
        )
    }

    private fun ensureActive() {
        if (cancelSignal.get()) {
            throw CancellationException("Remote APK build session was cancelled.")
        }
        if (Thread.currentThread().isInterrupted) {
            throw CancellationException("Remote APK build thread was interrupted.")
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun md5(value: String): String {
        val digest = MessageDigest.getInstance("MD5")
        digest.update(value.toByteArray())
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun sanitizeOutputFileName(value: String?): String {
        val candidate = value?.replace('\\', '/')?.substringAfterLast('/')?.trim().orEmpty()
        val safeName = candidate.takeIf { it.isNotBlank() && it != "." && it != ".." } ?: DEFAULT_OUTPUT_APK
        return if (safeName.endsWith(".apk", ignoreCase = true)) safeName else "$safeName.apk"
    }

    private fun generateBuildId(buildNumber: Long, buildTime: Long): String {
        val crc32 = CRC32()
        crc32.update("$buildNumber$buildTime".toByteArray(Charsets.UTF_8))
        return "%08X-$buildNumber".format(crc32.value)
    }

    private data class SigningConfig(
        val keyStoreFile: File,
        val password: String,
        val alias: String,
        val aliasPassword: String,
    )

    companion object {
        private const val BUFFER_SIZE = 256 * 1024
        private const val TEMPLATE_APK_ASSET = ApkBuilderTemplateMetadata.TEMPLATE_APK_ASSET
        private const val DEFAULT_KEY_STORE_ASSET = ApkBuilderTemplateMetadata.DEFAULT_KEY_STORE_ASSET
        private const val CONFIG_FILE_NAME = "project.json"
        private const val DEFAULT_MAIN_SCRIPT = "main.js"
        private const val DEFAULT_OUTPUT_APK = "remote-build.apk"
        private const val DEFAULT_KEY_STORE_PASSWORD = "AutoJs6"
        private const val DEFAULT_KEY_ALIAS = "AutoJs6"
        private const val DEFAULT_KEY_ALIAS_PASSWORD = "AutoJs6"
        private const val ICON_RES_DIR = "mipmap"
        private const val ICON_NAME = "ic_launcher"
        private const val TAG = "RemoteApkBuilder"

        private const val KEY_MAIN = "main"
        private const val KEY_BUILD = "build"
        private const val KEY_BUILD_ID = "id"
        private const val KEY_BUILD_NUMBER = "number"
        private const val KEY_BUILD_TIME = "time"
        private val DEFAULT_NATIVE_LIBRARIES = listOf(
            "libjackpal-androidterm5.so",
            "libjackpal-termexec2.so",
        )
        private val BUILTIN_NATIVE_LIBRARIES_BY_LABEL = mapOf(
            "OpenCV" to listOf(
                "libc++_shared.so",
                "libopencv_java4.so",
            ),
            "Image Quantization" to listOf(
                "libpngquant_bridge.so",
            ),
        )
    }
}
