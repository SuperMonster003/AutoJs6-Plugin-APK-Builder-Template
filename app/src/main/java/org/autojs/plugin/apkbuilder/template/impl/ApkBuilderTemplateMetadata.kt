package org.autojs.plugin.apkbuilder.template.impl

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateCapabilityKeys
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateInfo
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplatePluginIds
import org.autojs.plugin.apkbuilder.template.ApkBuilderTemplateProtocol
import org.autojs.plugin.common.api.PluginCapabilityKeys
import org.autojs.plugin.common.api.PluginInfo
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object ApkBuilderTemplateMetadata {

    const val RUNTIME_KIT_ASSET_DIR = "runtime-kit"
    const val RUNTIME_KIT_JSON_ASSET = "$RUNTIME_KIT_ASSET_DIR/runtime-kit.json"
    const val TEMPLATE_APK_ASSET = "runtime-kit/template.apk"
    const val DEFAULT_KEY_STORE_ASSET = "runtime-kit/default_key_store.bks"
    private const val TEMPLATE_SHA256_ASSET = "runtime-kit/template.apk.sha256"

    private const val TAG = "ApkBuilderTemplateMeta"

    @Volatile
    private var cachedTemplateSizeBytes = -1L

    /** The parsed dex-compiler add-on, or [NO_ADDON]; assets do not change while the plugin is installed. */
    @Volatile
    private var cachedDexCompilerAddon: Any? = null
    private val NO_ADDON = Any()

    fun pluginInfo(context: Context): PluginInfo {
        val templateInfo = templateInfo(context)
        return PluginInfo(
            name = context.getString(R.string.plugin_name),
            description = context.getString(R.string.plugin_description),
            instruction = context.readTextRawResourceOrNull(R.raw.plugin_instruction)
                ?: context.getString(R.string.plugin_instruction),
            author = "SuperMonster003",
            collaborators = null,
            versionName = templateInfo.versionName,
            versionCode = templateInfo.versionCode,
            versionDate = templateInfo.versionDate,
            id = ApkBuilderTemplatePluginIds.ID,
            engine = ApkBuilderTemplatePluginIds.ENGINE,
            variant = templateInfo.capabilities?.getString(ApkBuilderTemplateCapabilityKeys.TEMPLATE_KIND)
                ?: ApkBuilderTemplatePluginIds.VARIANT_INRT_UNIVERSAL,
            supportedAbis = templateInfo.capabilities?.getStringArray(
                ApkBuilderTemplateCapabilityKeys.TEMPLATE_SUPPORTED_ABIS
            ) ?: emptyArray(),
            capabilities = templateInfo.capabilities,
        )
    }

    fun templateInfo(context: Context): ApkBuilderTemplateInfo {
        val installed = context.packageManager.getPackageInfo(context.packageName, 0)
        @Suppress("DEPRECATION")
        val installedCode = if (Build.VERSION.SDK_INT >= 28) installed.longVersionCode else installed.versionCode.toLong()
        val kit = loadRuntimeKitOrNull(context)
        val host = kit?.optJSONObject("host")
        val template = kit?.optJSONObject("template")
        val contract = kit?.optJSONObject("contract")
        val compatibility = kit?.optJSONObject("compatibility")

        val hostVersionName = host.optStringOrDefault("versionName", BuildConfig.HOST_VERSION_NAME)
        val hostVersionCode = host.optLongOrDefault("versionCode", BuildConfig.HOST_VERSION_CODE)
        val protocolVersion = contract.optIntOrDefault("apkBuilderProtocolVersion", BuildConfig.PROTOCOL_VERSION)
        val apkBuildProtocolVersion = contract.optIntOrDefault(
            "apkBuildProtocolVersion",
            contract.optIntOrDefault(
                "remoteBuildProtocolVersion",
                BuildConfig.APK_BUILD_PROTOCOL_VERSION,
            ),
        )
        val remoteBuildProtocolVersion = contract.optIntOrDefault(
            "remoteBuildProtocolVersion",
            BuildConfig.REMOTE_BUILD_PROTOCOL_VERSION,
        )
        val templateSha256 = template.optStringOrNull("sha256")
            ?: readTextAssetOrNull(context, TEMPLATE_SHA256_ASSET)?.trim()?.takeIf { it.isNotEmpty() }
        val runtimeApiLevel = contract.optIntOrDefault("runtimeApiLevel", hostVersionCode.toInt())
        val runtimeKitId = kit.optStringOrNull("runtimeKitId")
        val minHostVersionCode = compatibility.optLongOrDefault("minHostVersionCode", hostVersionCode)
        val maxHostVersionCode = compatibility.optLongOrDefault("maxHostVersionCode", hostVersionCode)
        val allowPatchVersionMismatch = compatibility.optBooleanOrDefault("allowPatchVersionMismatch", false)
        val templateVariant = template.optStringOrDefault(
            "variant",
            ApkBuilderTemplatePluginIds.VARIANT_INRT_UNIVERSAL,
        )
        val templateSupportedAbis = template.optStringArray("supportedAbis")

        return ApkBuilderTemplateInfo(
            id = ApkBuilderTemplatePluginIds.ID,
            name = context.getString(R.string.plugin_name),
            description = context.getString(R.string.plugin_description),
            author = "SuperMonster003",
            versionName = requireNotNull(installed.versionName),
            versionCode = installedCode,
            versionDate = context.getString(R.string.plugin_version_date),
            protocolVersion = protocolVersion,
            hostPackageName = host.optStringOrDefault("packageName", BuildConfig.HOST_PACKAGE_NAME),
            hostVersionName = hostVersionName,
            hostVersionCode = hostVersionCode,
            templatePackageName = template.optStringOrDefault("packageName", BuildConfig.TEMPLATE_PACKAGE_NAME),
            templateSha256 = templateSha256,
            templateSizeBytes = templateSizeBytes(context),
            capabilities = Bundle().apply {
                putLong(PluginCapabilityKeys.REQUIRES_HOST_VERSION, minHostVersionCode)
                putString(ApkBuilderTemplateCapabilityKeys.PLUGIN_VERSION_NAME, BuildConfig.PLUGIN_VERSION_NAME)
                putLong(ApkBuilderTemplateCapabilityKeys.PLUGIN_VERSION_CODE, installedCode)
                putInt(ApkBuilderTemplateCapabilityKeys.PLUGIN_VERSION_BUILD, BuildConfig.PLUGIN_VERSION_BUILD)
                putString(ApkBuilderTemplateCapabilityKeys.BUILT_FOR_HOST_VERSION_NAME, hostVersionName)
                putLong(ApkBuilderTemplateCapabilityKeys.BUILT_FOR_HOST_VERSION_CODE, hostVersionCode)
                putLong(ApkBuilderTemplateCapabilityKeys.COMPATIBILITY_MIN_HOST_VERSION_CODE, minHostVersionCode)
                putLong(ApkBuilderTemplateCapabilityKeys.COMPATIBILITY_MAX_HOST_VERSION_CODE, maxHostVersionCode)
                putBoolean(ApkBuilderTemplateCapabilityKeys.ALLOW_PATCH_VERSION_MISMATCH, allowPatchVersionMismatch)
                putInt(ApkBuilderTemplateCapabilityKeys.PROTOCOL_VERSION, protocolVersion)
                putString(ApkBuilderTemplateCapabilityKeys.TEMPLATE_KIND, templateVariant)
                putStringArray(ApkBuilderTemplateCapabilityKeys.TEMPLATE_SUPPORTED_ABIS, templateSupportedAbis)
                putString(ApkBuilderTemplateCapabilityKeys.TEMPLATE_PACKAGE_NAME, template.optStringOrDefault("packageName", BuildConfig.TEMPLATE_PACKAGE_NAME))
                putString(ApkBuilderTemplateCapabilityKeys.TEMPLATE_SHA256, templateSha256)
                putString(ApkBuilderTemplateCapabilityKeys.RUNTIME_KIT_ID, runtimeKitId)
                putInt(ApkBuilderTemplateCapabilityKeys.RUNTIME_API_LEVEL, runtimeApiLevel)
                putString(ApkBuilderTemplateCapabilityKeys.RUNTIME_API_HASH, contract.optStringOrNull("runtimeApiHash"))
                putString(ApkBuilderTemplateCapabilityKeys.SCRIPT_ENGINE_HASH, contract.optStringOrNull("scriptEngineHash"))
                putString(ApkBuilderTemplateCapabilityKeys.RESOURCES_CONTRACT_HASH, contract.optStringOrNull("resourcesContractHash"))
                putString(ApkBuilderTemplateCapabilityKeys.NATIVE_LIB_MANIFEST_HASH, contract.optStringOrNull("nativeLibManifestHash"))
                putBoolean(ApkBuilderTemplateCapabilityKeys.SUPPORTS_TEMPLATE_APK, true)
                putBoolean(ApkBuilderTemplateCapabilityKeys.SUPPORTS_APK_BUILD, BuildConfig.ENABLE_APK_BUILD)
                putInt(ApkBuilderTemplateCapabilityKeys.APK_BUILD_PROTOCOL_VERSION, apkBuildProtocolVersion)
                putString(
                    ApkBuilderTemplateCapabilityKeys.APK_BUILD_EXECUTION_MODE,
                    ApkBuilderTemplateProtocol.APK_BUILD_EXECUTION_MODE_ON_DEVICE_PLUGIN,
                )
                putBoolean(ApkBuilderTemplateCapabilityKeys.SUPPORTS_REMOTE_BUILD, true)
                putInt(ApkBuilderTemplateCapabilityKeys.REMOTE_BUILD_PROTOCOL_VERSION, remoteBuildProtocolVersion)
                putString(ApkBuilderTemplateCapabilityKeys.REMOTE_BUILD_STATUS, "enabled")
                putInt(
                    ApkBuilderTemplateCapabilityKeys.REMOTE_BUILD_API_VERSION,
                    ApkBuilderTemplateProtocol.REMOTE_BUILD_VERSION,
                )
                putBoolean(ApkBuilderTemplateCapabilityKeys.SUPPORTS_KEYSTORE_OPERATIONS, true)
                putInt(
                    ApkBuilderTemplateCapabilityKeys.KEYSTORE_API_VERSION,
                    ApkBuilderTemplateProtocol.KEYSTORE_VERSION,
                )
                putBoolean(ApkBuilderTemplateCapabilityKeys.SUPPORTS_PROJECT_LOCALES, BuildConfig.ENABLE_APK_BUILD)
                putBoolean(
                    ApkBuilderTemplateCapabilityKeys.SUPPORTS_PROJECT_SERVICE_DECLARATIONS,
                    BuildConfig.ENABLE_APK_BUILD,
                )
                putBoolean(
                    ApkBuilderTemplateCapabilityKeys.SUPPORTS_DEX_COMPILER_ADDON,
                    BuildConfig.ENABLE_APK_BUILD && dexCompilerAddon(context) != null,
                )
            },
        )
    }

    /**
     * The `dex-compiler` add-on declared in `runtime-kit.json` (AutoJs6 inrt-slim P2.4), or null when the Runtime Kit
     * declares none (older kits, whose template carries R8) or the declaration or its files are unusable.
     */
    internal fun dexCompilerAddon(context: Context): RemoteDexCompilerAddon? {
        cachedDexCompilerAddon?.let { return it as? RemoteDexCompilerAddon }
        return synchronized(this) {
            cachedDexCompilerAddon?.let { return@synchronized it as? RemoteDexCompilerAddon }
            val addon = runCatching {
                parseDexCompilerAddon(loadRuntimeKitOrNull(context))?.also { addon ->
                    (addon.dexFiles + addon.resources).forEach { entry ->
                        context.assets.open(addonAssetPath(addon, entry.path)).close()
                    }
                }
            }.onFailure {
                Log.w(TAG, "The dex-compiler add-on of the Runtime Kit is unusable.", it)
            }.getOrNull()
            cachedDexCompilerAddon = addon ?: NO_ADDON
            addon
        }
    }

    internal fun addonAssetPath(addon: RemoteDexCompilerAddon, path: String): String =
        "$RUNTIME_KIT_ASSET_DIR/${addon.directory}/$path"

    private fun parseDexCompilerAddon(kit: JSONObject?): RemoteDexCompilerAddon? {
        val addons = kit?.optJSONArray("addons") ?: return null
        for (index in 0 until addons.length()) {
            val addon = addons.optJSONObject(index) ?: continue
            if (addon.optString("id") != RemoteDexCompilerAddon.ID) continue
            return RemoteDexCompilerAddon.of(
                directory = addon.getString("directory"),
                dexFiles = addonEntries(addon.getJSONArray("dexFiles")),
                resources = addonEntries(addon.optJSONArray("resources") ?: JSONArray()),
            )
        }
        return null
    }

    private fun addonEntries(array: JSONArray): List<RemoteDexCompilerAddon.Entry> {
        if (array.length() > RemoteDexCompilerAddon.MAX_FILES) {
            throw IOException("The dex-compiler add-on declares too many files.")
        }
        return (0 until array.length()).map { index ->
            val entry = array.getJSONObject(index)
            RemoteDexCompilerAddon.Entry(
                path = entry.getString("path"),
                sizeBytes = entry.getLong("sizeBytes"),
                sha256 = entry.getString("sha256"),
            )
        }
    }

    private fun loadRuntimeKitOrNull(context: Context): JSONObject? {
        return runCatching {
            JSONObject(readTextAssetOrNull(context, RUNTIME_KIT_JSON_ASSET).orEmpty())
        }.getOrNull()
    }

    private fun JSONObject?.optStringOrNull(key: String): String? {
        return this?.optString(key)?.takeIf { it.isNotBlank() }
    }

    private fun JSONObject?.optStringOrDefault(key: String, defaultValue: String): String {
        return optStringOrNull(key) ?: defaultValue
    }

    private fun JSONObject?.optLongOrDefault(key: String, defaultValue: Long): Long {
        return this?.optLong(key, defaultValue) ?: defaultValue
    }

    private fun JSONObject?.optIntOrDefault(key: String, defaultValue: Int): Int {
        return this?.optInt(key, defaultValue) ?: defaultValue
    }

    private fun JSONObject?.optBooleanOrDefault(key: String, defaultValue: Boolean): Boolean {
        return this?.optBoolean(key, defaultValue) ?: defaultValue
    }

    private fun JSONObject?.optStringArray(key: String): Array<String> {
        val values = this?.optJSONArray(key) ?: return emptyArray()
        return buildList {
            for (index in 0 until values.length()) {
                values.optString(index).trim().takeIf { it.isNotEmpty() }?.let(::add)
            }
        }.distinct().toTypedArray()
    }

    private fun readTextAssetOrNull(context: Context, assetPath: String): String? {
        return runCatching {
            context.assets.open(assetPath).use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            }
        }.getOrNull()
    }

    private fun Context.readTextRawResourceOrNull(resourceId: Int): String? {
        return runCatching {
            resources.openRawResource(resourceId).use { input ->
                input.readBytes().toString(Charsets.UTF_8).trim()
            }.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    private fun templateSizeBytes(context: Context): Long {
        cachedTemplateSizeBytes.takeIf { it >= 0L }?.let { return it }
        return synchronized(this) {
            cachedTemplateSizeBytes.takeIf { it >= 0L } ?: runCatching {
                context.assets.open(TEMPLATE_APK_ASSET).use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                    }
                    total
                }
            }.getOrDefault(0L).also { measured ->
                cachedTemplateSizeBytes = measured
            }
        }
    }
}
