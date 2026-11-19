package org.autojs.plugin.apkbuilder.template.impl

import android.os.Bundle
import org.autojs.plugin.apkbuilder.template.ApkBuildResultExtraKeys

/**
 * What a successful build tells about its content (AutoJs6 inrt-slim D14 / D21 / D27): project locales that the
 * template does not provide were ignored, and "Runtime DEX Compilation" was selected while the Runtime Kit has no
 * dex-compiler add-on. Both go into the result extras ([ApkBuildResultExtraKeys]), from which AutoJs6 shows its own
 * translation, and into the English warnings, which stay for logs and other callers.
 *
 * zh-CN: 打包成功时的内容类提示 (D14 被忽略的保留语言, D21 勾选了运行时 DEX 编译但 Runtime Kit 没有附加件). 两者都写进结果
 * extras 的结构化字段 (宿主按字段显示自己的译文), 也照旧写进 warnings 的英文句子 (日志与其他调用方仍可读).
 */
internal data class RemoteBuildContentNotices(
    val ignoredLocales: List<String>,
    val dexCompilerAddonMissing: Boolean,
) {

    /** The English warnings in the order the build meets them: the add-on first, then the locales. */
    val warnings: List<String>
        get() = buildList {
            if (dexCompilerAddonMissing) add(DEX_COMPILER_ADDON_MISSING_WARNING)
            if (ignoredLocales.isNotEmpty()) add(IGNORED_LOCALES_WARNING_PREFIX + ignoredLocales.joinToString(", "))
        }

    /** Puts both keys, also when there is nothing to tell, so that their absence marks an older plugin. */
    fun writeTo(extras: Bundle) {
        extras.putStringArrayList(ApkBuildResultExtraKeys.IGNORED_LOCALES, ArrayList(ignoredLocales))
        extras.putBoolean(ApkBuildResultExtraKeys.DEX_COMPILER_ADDON_MISSING, dexCompilerAddonMissing)
    }

    companion object {

        const val DEX_COMPILER_ADDON_MISSING_WARNING =
            "Runtime DEX Compilation is selected, but this Runtime Kit has no dex-compiler add-on; " +
                "the template is packaged as it is."

        const val IGNORED_LOCALES_WARNING_PREFIX = "Project locales not provided by the template were ignored: "

        /**
         * @param dexCompilerSelected the project libraries select "Runtime DEX Compilation" ([RemoteDexCompilerAddon.isSelected])
         * @param dexCompilerAddonAvailable the Runtime Kit of the plugin has a usable dex-compiler add-on
         * @param ignoredLocales the unknown tags of [RemoteApkLocaleTrimmer.Result], empty when the project retains all locales
         */
        fun of(
            dexCompilerSelected: Boolean,
            dexCompilerAddonAvailable: Boolean,
            ignoredLocales: List<String>,
        ) = RemoteBuildContentNotices(
            ignoredLocales = ignoredLocales.toList(),
            dexCompilerAddonMissing = dexCompilerSelected && !dexCompilerAddonAvailable,
        )
    }
}
