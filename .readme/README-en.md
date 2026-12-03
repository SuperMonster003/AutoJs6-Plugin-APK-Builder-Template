<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Template plugin that powers the AutoJs6 "Package Application" feature</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Languages

******

The current README.md supports the following languages:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- English [en] # current
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ar.md)

******

### Introduction

******

The AutoJs6 "Package Application" feature turns a script or project into an APK that installs and runs independently. The large template and all packaging machinery live in this plugin so the AutoJs6 app can stay lean.

The plugin has no icon or UI. AutoJs6 discovers and validates it, prepares a bounded request, and shows progress. The plugin then unpacks its own template, writes the project and resources, changes the manifest/resources, selects ABIs, manages signing, and returns a candidate APK. AutoJs6 independently verifies that output before publishing it.

Everything runs on the same Android device through Binder and file descriptors. This feature does not upload project source to a network or cloud build service.

******

### How It Works

******

When packaging a standalone application, AutoJs6 and this plugin cooperate as follows:

1. Admission: AutoJs6 checks the official signature, enabled state, host version interval, ABI, formal build capability, protocol, and on-device execution mode
2. Request preparation: AutoJs6 creates bounded project/native/keystore inputs and fixes the expected package and signer identity
3. Plugin build: the plugin validates the request, unpacks its own Runtime Kit template, writes the project, changes Manifest/resources, trims ABIs, and signs the APK
4. Result transfer: the plugin returns the candidate APK through a read-only file descriptor and cleans its private workspace
5. Host publication: AutoJs6 rechecks size, SHA-256, APK structure, signature, signer, package name, and version, then atomically replaces the target only if every check passes

******

### Features

******

- Owns the complete on-device packaging core for AutoJs6, including template processing, project/resource injection, Manifest and resources.arsc changes, ABI selection, keystore operations, and signing.
- Keeps AutoJs6 lean: the host provides UI, trust and compatibility admission, request preparation, cancellation/progress, and independent output validation rather than a second builder.
- Runs entirely on the same Android device through Binder/AIDL and ParcelFileDescriptor; project source is not uploaded to a network or cloud service.
- Pairs every plugin build with a validated AutoJs6 Runtime Kit and can declare an explicitly verified closed patch interval.
- Provides universal, arm64-v8a, armeabi-v7a, x86_64, and x86 variants with exact-ABI selection and universal fallback.
- Ships a default keystore and supports plugin-owned BKS/JKS creation and verification, while custom keystores remain supported.
- Plugin metadata, usage instructions, README, and CHANGELOG cover 10 languages.

******

### Quick Start

******

- **How to install**: Install from the AutoJs6 Plugin Center when possible: supported host builds read the compatibility matrix and automatically select both the paired plugin version and the exact device ABI artifact, with universal fallback. For a manual install, download the APK from [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) and use the AutoJs6-named release tag or the autojs6- suffix in the plugin version to identify the paired host (e.g. plugin v1.0.0+autojs6-6.8.0-alpha5 pairs with AutoJs6 v6.8.0 Alpha5). If Plugin Center selects a lower version than the one installed, follow its uninstall-and-reinstall guidance because Android cannot overwrite an app with a downgrade.
- **How to use**: No extra steps. Use the "Package Application" feature in AutoJs6 as usual; the packaging flow discovers the plugin and uses its built-in template automatically.
- **How to confirm it works**: Without the plugin (or with a mismatched version), the packaging entry in AutoJs6 prompts you to install or enable it; once a matching version is installed the prompt disappears, which means the plugin is recognized. The plugin has no icon or UI, so not finding it on the launcher is expected.
- **Where to look when something fails**: On a compatibility warning, use the build selected by Plugin Center from the compatibility matrix or verify that the current host is inside the plugin's declared interval; if an incompatibility blocks packaging, install the matrix-matched build; on a template corruption or verification error, reinstall the plugin from an official source; for anything else, file an [issue](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) with AutoJs6 logs and reproduction steps.

******

### Boundaries

******

To avoid misunderstandings, the following are explicitly outside the scope of this plugin:

- The plugin cannot be used on its own: it has no icon or UI and is invoked by a compatible AutoJs6 host.
- The device build path is not a cloud build: no project source is uploaded by this protocol.
- AutoJs6 does not retain a second in-process packaging core. If the plugin is missing, disabled, untrusted, incompatible, or fails, that build stops and any previous output is preserved.
- The AutoJs6 repository still generates the Runtime Kit; the plugin verifies, packages, distributes, and uses that kit but does not invent a runtime template independently.
- The old "remote build" capability remains disabled for legacy hosts. Its name meant another on-device app process, not an Internet service, and it is separate from the formal plugin-managed capability.

******

### FAQ

******

**Q: How does Plugin Center choose a build?**

A: Supported AutoJs6 versions query compat-matrix.json with their own versionCode, select the highest compatible plugin build, then prefer the exact device ABI and fall back to universal. A matrix entry may cover a verified patch interval only when allowPatchVersionMismatch is explicitly true: its exact built-for host packages silently, another host inside the interval reuses the same build with a warning, and a host outside the interval cannot use it. If no matrix entry is usable, the existing Release/tag channel remains the fallback. If the matched plugin version is lower than the installed one, Plugin Center asks you to uninstall first and then install the matched build; Android cannot perform an in-place downgrade.

**Q: Why must the plugin pair with my AutoJs6 version?**

A: The runtime inside the template must match the host API. Plugin Center selects the highest compatible plugin build and the best ABI asset from the compatibility matrix; hosts outside the declared interval are blocked.

**Q: I cannot find the plugin on my launcher. Did installation fail?**

A: No. It intentionally has no icon or UI and runs only as a background service for AutoJs6. Check it under system Settings > Apps.

**Q: Is my project sent to a remote server?**

A: No. The host and plugin communicate between two app processes on the same Android device. Historical source names say "remote build" because Binder calls cross a process boundary; the formal mode is explicitly `on-device-plugin`.

**Q: What happens if the plugin fails?**

A: AutoJs6 stops the request, shows an actionable error, and preserves any existing output APK. It does not silently switch to a second host-side builder.

******

### Technical Reference

******

The sections below target plugin developers and integrators; they are usually not needed for simply using the plugin.

#### Runtime Kit

The Runtime Kit is built by the AutoJs6 main repository and is the only source of truth for the standalone application template. This plugin only verifies and packages that artifact; it does not generate `template.apk`. A complete Runtime Kit usually contains these files:

```text
template.apk
template.apk.sha256
default_key_store.bks
default_key_store.bks.sha256
runtime-kit.json
build-contract.json
public-api.txt
assets-manifest.json
native-libs.json
provenance.json
addons/dex-compiler/ (AutoJs6 6.8.1+)
```

#### Discovery Identifiers

The host discovers and binds this plugin through the following identifiers:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### Local Build

Generate a Runtime Kit from the AutoJs6 main repository first:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

Then build this repository with the generated Runtime Kit directory:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

You can also download a `autojs6-runtime-kit-*.zip` from [AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases), unpack it to `runtime-kit/` and build directly:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### Release Flow

The expected production release flow is:

```text
AutoJs6 tag
-> main repository generates autojs6-runtime-kit-*.zip
-> main repository uploads the Runtime Kit to the same tag Release of SuperMonster003/AutoJs6-Runtime-Kits
-> main repository dispatches SuperMonster003/AutoJs6-Plugin-APK-Builder-Template
-> this repository downloads and verifies the Runtime Kit
-> this repository builds the plugin APK
-> this repository uploads the plugin APK to the same tag Release
-> this repository records the pairing into compat-matrix.json
-> AutoJs6 Plugin Center installs this plugin
```

#### Signing

Production plugin releases must be signed with the trusted AutoJs6 plugin signing key. GitHub Actions releases require these repository secrets:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

Local release builds still support the ignored root-level `sign.properties` file:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### Roadmap

******

ROADMAP.md records the formal plugin-managed build path, release candidates, per-ABI delivery, compatibility, security evidence, and post-GA assurance as a verifiable checklist. The capabilities above and the checked ROADMAP items reflect what is implemented; unchecked items such as post-GA assurance were not implemented.

- [View ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### Release History

******

# v1.3.0

###### 2026/12/03

* `Hint` Runtime Kit (AutoJs6 6.8.1 / 6642): Apps packaged with this version no longer contain the features used only by AutoJs6; modules that need plugins, such as camera, gallery and terminal, are unavailable in packaged apps and report PACKAGED_APP_UNAVAILABLE when called
* `Feature` Packaged apps can keep only selected languages: the retained languages option on the build page (project config field locales) removes the interface text and language files of all other languages, the system app language list shows only the retained languages, and the APK gets smaller; default resources and English are always kept, and all languages are kept when nothing is set
* `Feature` Packaged apps can leave out the accessibility service or the notification listener service: the matching options on the build page (project config fields accessibilityService / notificationListenerService) remove the service declarations, so the packaged app no longer appears in the system accessibility service list or notification access list; both are declared when nothing is set
* `Feature` Packaged apps can include runtime DEX compilation: when the Runtime DEX compilation option on the build page is selected (Runtime DEX Compilation in the project config field libs), the R8 (D8) compiler shipped with the Runtime Kit is added, so the packaged app can convert jars of class files to dex and load them at run time (for example runtime.loadJar); without it the app carries no compiler and the APK is about 6 MiB smaller (requires a build paired with AutoJs6 6.8.1 or later)
* `Fix` Runtime Kit (AutoJs6 6.8.1 / 6642): Packaged apps with "Startup requires shared storage access" turned on (requiresSharedStorage in launchConfig of project.json) crashing as soon as the storage access dialog appeared, when access had not been granted yet and the splash screen was shown on launch; on Android 10 and below, the dialog no longer mentions "All files access", which those versions do not have; apps already packaged need to be packaged again with this version
* `Fix` Runtime Kit (AutoJs6 6.8.1 / 6642): When the project.json of a packaged app did not include the permissions needed for the foreground service, screen capture or running on boot, the app crashed as soon as "Foreground service" was turned on, failed only after the screen capture permission was granted, or did not run on boot without any hint; these permissions are now always kept when packaging, and the reason is stated directly when they are missing; apps already packaged need to be packaged again with this version
* `Fix` Runtime Kit (AutoJs6 6.8.1 / 6642): Packaged apps could not see other apps on Android 11 and later, so app.launch / launchApp returned false for installed apps, and app.launchApp did not launch the app with a launch entry when several apps shared the same name; apps already packaged need to be packaged again with this version
* `Fix` Runtime Kit (AutoJs6 6.8.1 / 6642): Packaged apps whose accessibility service was off asked to choose AutoJs6 instead of the packaged app itself, and did not read useFeatures, so continuation could not be used; apps already packaged need to be packaged again with this version
* `Fix` Cancelling a build during the signing step logged a ClosedByInterruptException error and reported the build as failed instead of cancelled; cancelling now stops the signing at once, deletes the unfinished output and reports the build as cancelled, and the app can be built again right away
* `Improvement` Runtime Kit (AutoJs6 6.8.1 / 6642): Packaged apps no longer contain the UI code, resources and text used only by AutoJs6 (home page, settings, editor, Plugin Center and so on), so the APK is about 5 MiB smaller, with the text of each interface language also about half its former size
* `Improvement` Runtime Kit (AutoJs6 6.8.1 / 6642): Packaged apps also no longer contain the companion pack, file manager, Plugin Center, packaging and compilation code used only by AutoJs6 or the related libraries, nor the client code of the Python, Lua, QuickJS, AutoJs4, Java and Kotlin Runtime plugins, so the APK is about 5.6 MiB smaller again and the text of each interface language about a third smaller again; together with the previous entry and leaving out the DEX compiler, the APK is about 16.5 MiB smaller in total; when scripts use these features or libraries, the error says that they are only available in AutoJs6
* `Improvement` Runtime Kit (AutoJs6 6.8.1 / 6642): When a packaged app opens another app from the background with app.launch and similar methods, the warning lists each missing permission ("display over other apps", and "Display pop-up windows while running in the background" on MIUI / HyperOS) and where to grant it in the system settings; a packaged app that does not declare SYSTEM_ALERT_WINDOW is told to check it on the build page and build again
* `Improvement` On a successful build, the ignored retained languages (languages the template does not provide) and a missing runtime DEX compilation add-on are now reported to AutoJs6 separately, so AutoJs6 can mention them in the build success dialog in the current interface language (requires AutoJs6 6.8.1 or later)
* `Improvement` During long steps such as signing, the time spent in the step and the size written so far are reported to AutoJs6 every 5 seconds, so AutoJs6 keeps showing progress and no longer shows a no-progress notice while the step runs normally (requires AutoJs6 6.8.1 or later)
* `Improvement` Rewrote the instructions shown in Plugin Center in four parts: getting started, main features, requirements and FAQ
* `Improvement` Updated the links to autojs6.com to their GitHub addresses (the domain expires in March 2027)

# v1.2.27

###### 2026/11/03

* `Fix` Each ABI-specific plugin package declared universal in its SUPPORTED_ABIS manifest meta-data; it now declares the ABIs supported by its embedded Runtime Kit

# v1.2.26

###### 2026/10/22

* `Feature` Runtime Kit (AutoJs6 6.8.0 / 5850): ai.agent task controls, events and registered-script context/results for Node.js, Bun and Workers, with explicit authorization for packaged applications

##### For more release history

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-en.md)

******

### License

******

This project is released under the Mozilla Public License 2.0, which permits use, modification, and distribution under its terms.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### Resource Layout

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contains localized plugin names, descriptions, and fallback instructions; `plugin_instruction.md` contains usage instructions displayed by the host. README and CHANGELOG files are generated from JSON sources by `.python/generate_markdown.py`; to change the documentation, edit the JSON sources and re-run the script instead of editing generated files.

******

### Links

******

- AutoJs6 main project: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 documentation: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
