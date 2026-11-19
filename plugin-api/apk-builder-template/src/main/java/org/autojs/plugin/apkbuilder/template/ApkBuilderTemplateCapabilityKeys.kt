package org.autojs.plugin.apkbuilder.template

object ApkBuilderTemplateCapabilityKeys {
    const val PLUGIN_VERSION_NAME = "pluginVersionName"
    const val PLUGIN_VERSION_CODE = "pluginVersionCode"
    const val PLUGIN_VERSION_BUILD = "pluginVersionBuild"
    const val BUILT_FOR_HOST_VERSION_NAME = "builtForHostVersionName"
    const val BUILT_FOR_HOST_VERSION_CODE = "builtForHostVersionCode"
    const val COMPATIBILITY_MIN_HOST_VERSION_CODE = "apkBuilderCompatibilityMinHostVersionCode"
    const val COMPATIBILITY_MAX_HOST_VERSION_CODE = "apkBuilderCompatibilityMaxHostVersionCode"
    const val ALLOW_PATCH_VERSION_MISMATCH = "apkBuilderAllowPatchVersionMismatch"
    const val PROTOCOL_VERSION = "apkBuilderTemplateProtocolVersion"
    const val TEMPLATE_KIND = "apkBuilderTemplateKind"
    const val TEMPLATE_SUPPORTED_ABIS = "apkBuilderTemplateSupportedAbis"
    const val TEMPLATE_PACKAGE_NAME = "apkBuilderTemplatePackageName"
    const val TEMPLATE_SHA256 = "apkBuilderTemplateSha256"
    const val RUNTIME_KIT_ID = "runtimeKitId"
    const val RUNTIME_API_LEVEL = "runtimeApiLevel"
    const val RUNTIME_API_HASH = "runtimeApiHash"
    const val SCRIPT_ENGINE_HASH = "scriptEngineHash"
    const val RESOURCES_CONTRACT_HASH = "resourcesContractHash"
    const val NATIVE_LIB_MANIFEST_HASH = "nativeLibManifestHash"
    const val SUPPORTS_TEMPLATE_APK = "supportsTemplateApk"
    const val SUPPORTS_APK_BUILD = "supportsApkBuild"
    const val APK_BUILD_PROTOCOL_VERSION = "apkBuilderBuildProtocolVersion"
    const val APK_BUILD_EXECUTION_MODE = "apkBuilderBuildExecutionMode"
    const val SUPPORTS_REMOTE_BUILD = "supportsRemoteBuild"
    const val REMOTE_BUILD_PROTOCOL_VERSION = "apkBuilderRemoteBuildProtocolVersion"
    const val REMOTE_BUILD_STATUS = "remoteBuildStatus"
    const val REMOTE_BUILD_API_VERSION = "remoteBuildApiVersion"
    const val SUPPORTS_KEYSTORE_OPERATIONS = "supportsKeyStoreOperations"
    const val KEYSTORE_API_VERSION = "apkBuilderKeyStoreApiVersion"

    /** Boolean: the builder honors project.json `locales` (retained languages) and removes the other languages. */
    const val SUPPORTS_PROJECT_LOCALES = "supportsProjectLocales"

    /**
     * Boolean: the builder honors project.json `accessibilityService` / `notificationListenerService`
     * (`false` leaves the service undeclared in the packaged app).
     */
    const val SUPPORTS_PROJECT_SERVICE_DECLARATIONS = "supportsProjectServiceDeclarations"

    /**
     * Boolean: the Runtime Kit carries a valid `dex-compiler` add-on and the builder appends it to apps whose project.json
     * `libs` select "Runtime DEX Compilation". Absent or false with older kits, whose template carries R8 itself.
     */
    const val SUPPORTS_DEX_COMPILER_ADDON = "supportsDexCompilerAddon"
}
