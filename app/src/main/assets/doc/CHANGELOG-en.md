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

# v1.2.25

###### 2026/10/22

* `Feature` AI text generation, streaming, model catalog and persistent sessions for Node.js, Bun and Workers, with cancellation and per-app consent in 3-Stone AI for packaged apps

# v1.2.24

###### 2026/10/21

* `Improvement` Runtime Kit: Flow within/scope with inherited search roots, compass navigation and typed result projections, plus press/swipe/gesture/gestures overloads for Node.js, Bun and Workers

# v1.2.23

###### 2026/10/21

* `Improvement` Runtime Kit: Flow advanced clicks, scrolling, text entry, list collection and real event waits for Node.js, Bun and Workers, with subscription readiness, snapshot validation and cancellation

# v1.2.22

###### 2026/10/21

* `Improvement` Runtime Kit: Flow asynchronous chains and condition/stability waits for Node.js, Bun and Workers, with branch cancellation, step retries and host UI snapshots

# v1.2.21

###### 2026/10/21

* `Improvement` Packaged runtime: Mail account connections, message operations, attachments and mailbox watches, with cancellation and Worker cleanup

# v1.2.20

###### 2026/10/21

* `Improvement` Runtime Kit - Node.js/Bun/Worker: EPUB book reading, resource export, search and reader sessions with events

# v1.2.19

###### 2026/10/20

* `Feature` Speech recognition and model management APIs for Node.js, Bun and Workers, with WAV/PCM, dictation and wake sessions, model installation/import, synthesis and cancellation cleanup

# v1.2.18

###### 2026/10/20

* `Feature` Text-to-speech APIs for Node.js, Bun and Workers, with engine and voice queries, speech, silence, audio file synthesis and task events

# v1.2.17

###### 2026/10/20

* `Feature` Java callbacks, generated subclasses and JAR/DEX loading for Node.js, Bun and Workers, with Promise results, superclass calls and execution cleanup
* `Fix` Bun packaged apps with hidden launch/log pages can lose their host process during cold startup because the launch activity closes before runtime initialization

# v1.2.16

###### 2026/10/20

* `Feature` Java/Android object interop for Node.js, Bun and Workers, including public constructors and members, arrays, exact long values, explicit overloads and application Context handles

# v1.2.15

###### 2026/10/19

* `Feature` Android object helpers for Node.js, Bun and Workers, including Paint, ColorStateList, theme colors and FileProvider URIs
* `Feature` Persistent calendar and IntentTask APIs for Node.js and Bun, with daily, weekly, monthly, yearly, one-shot, countdown and broadcast tasks
* `Fix` FileProvider URI helpers in built applications using the template authority instead of the actual manifest authority

# v1.2.14

###### 2026/10/19

* `Feature` Device controls and dialogs for Bun and Node.js Workers, including brightness, volume and independent window cleanup

# v1.2.13

###### 2026/10/19

* `Feature` Host event observers and notifications for Bun and Node.js Workers, with independent subscription and notification cleanup

# v1.2.12

###### 2026/10/19

* `Feature` Host Shell streaming, Shizuku authorization and process cleanup for Bun, Node.js and Workers

# v1.2.11

###### 2026/10/19

* `Feature` Sensor sampling and subscriptions for Bun and Node.js Workers with cancellation and automatic listener cleanup

# v1.2.10

###### 2026/10/19

* `Feature` Host database/sqlite APIs for Bun and Node.js Workers with parameterized queries, transactions and persistence

# v1.2.9

###### 2026/10/19

* `Feature` Bun file and persistent storage APIs with separate host-file grants and shared Node.js storage

# v1.2.8

###### 2026/10/19

* `Feature` Bun accessibility, app operations and clipboard APIs aligned with the Node.js interfaces, with independent grants and packaged-app support

# v1.2.7

###### 2026/10/18

* `Feature` WebView screen sharing adapter, foreground-service audio capture and native background camera recording in Node.js/Bun, including Node Workers

# v1.2.6

###### 2026/10/18

* `Feature` WebView getUserMedia/MediaRecorder streaming audio and video, awaited page Promises, explicit Android media permission requests and Worker lifecycle support
* `Fix` Packaged microphone access retains MODIFY_AUDIO_SETTINGS alongside RECORD_AUDIO, allowing WebView audio capture

# v1.2.5

###### 2026/10/18

* `Feature` Node.js/Bun: WebView video capture and foreground AAC/M4A audio recording, with media options, configurable chooser deadlines and temporary-file cleanup

# v1.2.4

###### 2026/10/18

* `Feature` Node.js/Bun: WebView full-size camera capture, save and directory selection, document byte reads, and streamed blob/data downloads with selected output locations

# v1.2.3

###### 2026/10/18

* `Feature` Node.js/Bun: WebView HTTP(S) downloads, system file selection and asynchronous WebViewClient/WebChromeClient callbacks with native navigation and resource rules

# v1.2.2

###### 2026/10/18

* `Feature` Node.js/Bun: WebView page loading and JavaScript results, Drawer panels, Toolbar navigation and menus, and ViewPager pages with asynchronous native events

# v1.2.1

###### 2026/10/18

* `Feature` Node.js/Bun support common XML form and layout widgets and asynchronous native View property access, including ordered assignments, error recovery and Worker use

# v1.2.0

###### 2026/10/18

* `Feature` APK Builder supports independently signed Bun projects with explicit host capabilities and a matching Runtime Kit for Compose interoperability

# v1.1.0

###### 2026/10/11

* `Feature` Packaged Node.js projects and scripts use the external Node.js Runtime plugin, support independently signed applications, and show installation guidance when the runtime is unavailable

# v1.0.4

###### 2026/10/05

* `Improvement` Plugin Center icons use the sizes, positions, light and dark artwork, and circular backgrounds adjusted in Icon Studio, retaining reproducible sources and parameters
* `Improvement` Android App info icons share Icon Studio artwork and light/dark backgrounds while preserving transparent Plugin Center artwork and existing launcher choices

# v1.0.3

###### 2026/09/20

* `Fix` Store resources.arsc uncompressed and 4-byte aligned in generated APKs so that apps targeting Android 11 or newer can be installed
* `Fix` SDK XML v4 parsing warnings with AGP 9.1 and APK native alignment checks incorrectly triggered by JVM unit-test assembly tasks, using shared build plugins 1.8.3
* `Improvement` Removed the `enableRemoteBuild` build switch; the plugin always declares its APK build capability
* `Improvement` Raise compileSdk and targetSdk to 37 (Android 17); the plugin's behavior does not depend on the new target
* `Improvement` Rebuild the complete five-ABI Runtime Kit matrix for AutoJs6 6.8.0 build 5282 with an explicit paired-host compatibility range

# v1.0.2

###### 2026/09/13

* `Fix` Keep the plugin version date in English regardless of the build machine locale
* `Improvement` Consistent localized resources, explicit plugin activation and validated release preparation

# v1.0.1

###### 2026/09/13

* `Improvement` Consistent localized resources, explicit plugin activation and validated release preparation

# v6.8.0

###### 2026/09/11

* `Improvement` Build verification of 16 KB page alignment for 64-bit native libraries, including manifest contract checks and JSON reports

# v1.0.0

###### 2026/09/10

* `Hint` The ordinary Package Application path now requires the on-device APK Builder plugin; the legacy supportsRemoteBuild switch remains disabled but no longer disables normal packaging
* `Hint` First formal release on the independent plugin version line, paired exactly with the AutoJs6 v6.8.0 (versionCode 5277) Runtime Kit; the composite plugin version is 1.0.0+autojs6-6.8.0 (versionCode 527701), Plugin Center selects the paired ABI build through compat-matrix.json, and remote builds remain disabled by default
* `Feature` Promoted the plugin-side engine to the only formal on-device packaging path; AutoJs6 stays lean and independently validates every returned APK
* `Feature` Moved BKS/JKS creation and verification into the plugin through a versioned, fail-closed keystore API
* `Feature` Introduced plugin SemVer 1.0.0, independent build numbering, composite version names, and monotonic Android versionCode values that support multiple plugin releases for the same host
* `Feature` Added universal, arm64-v8a, armeabi-v7a, x86_64, and x86 variants with exact-ABI selection and universal fallback
* `Feature` Added a fail-closed host compatibility range contract and an authoritative compatibility matrix so one explicitly validated adjacent patch range can share a plugin build
* `Fix` Aligned experimental remote single-file build numbering with the legacy builder, and added fail-closed workspace storage preflight using cross-checked expanded input sizes, a build-verified template expansion bound, and a 256 MiB reserve
* `Fix` Rejected legacy Embedded Node.js packaging metadata and source directives before BUILD/SIGN with external Runtime-plugin migration guidance, and removed obsolete Manifest service and foreground-permission injection
* `Fix` Fixed a close/build-thread race in experimental remote sessions that could recreate a deleted session workspace after cancellation or closure; cleanup now waits for the worker and leaves zero residual files
* `Fix` Hardened experimental remote builds by rejecting unlisted TypeScript staging ciphertext and loading custom BKS keystores after workspace filename normalization
* `Fix` Tightened experimental remote-build input boundaries with strict Parcelable/Bundle and project.json type, size, and nesting checks; bounded keystores, icons, and ZIP path depth/segments; and fixed ARSC package-name and derived-output filename overflows
* `Fix` The plugin could not be activated from Plugin Center after installation on some systems
* `Improvement` Expand project and build-input archive preflight to 262144 entries, 4 GiB compressed archives, 2 GiB per entry, 8 GiB extracted totals, and a 2000:1 compression ratio
* `Improvement` Trusted release workflow now supports an isolated candidate mode that builds five production-signed APKs and evidence from a pinned host Actions artifact without creating a Release or updating the authoritative compatibility matrix
* `Improvement` Unified Runtime Kit validation rules across Gradle and Python, including hashes, sizes, required files, APK entries, and five-variant consistency
* `Improvement` Published a machine-readable JSON evidence manifest beside the five APKs, binding artifact digests, signer certificate, plugin/host versions, compatibility range, Runtime Kit IDs, and protocol versions
* `Improvement` Updated installation instructions, FAQ, release drill, and 10-language documentation for paired versions, ABI selection, downgrade recovery, and independent versioning
* `Improvement` Standardize the README layout and Gradle platform version management

# v6.8.0 Alpha5

###### 2026/07/16

* `Hint` Pairs with AutoJs6 v6.8.0 Alpha5; supported Plugin Center versions resolve paired builds automatically, while manual installs use the matching Release tag or autojs6- suffix; the plugin has no icon or UI and is invoked automatically when packaging applications
* `Feature` Let AutoJs6 discover the plugin and read its built-in template automatically, so "Package Application" no longer depends on a template APK bundled in the main app
* `Feature` Bundled the complete Runtime Kit: template APK, default keystore, runtime metadata, and contract files
* `Feature` Added automatic version and protocol compatibility checks before packaging, warning or blocking on mismatch to avoid producing broken apps
* `Feature` Validated Runtime Kit SHA-256 digests and required template entries at plugin build time, and reported the template digest to AutoJs6 for re-verification at runtime
* `Feature` Added an experimental remote build protocol that performs a lightweight build inside the plugin process (disabled by default, must be enabled explicitly at build time)
* `Feature` Wired up the automated release flow: when the AutoJs6 main repository publishes a release, a matching plugin APK is built, signed with the trusted key, certificate-fingerprint-verified, and published
* `Feature` Covered 10 languages in plugin metadata, usage instructions, README, and CHANGELOG: Simplified Chinese, Traditional Chinese (Hong Kong/Taiwan), English, French, Spanish, Japanese, Korean, Russian, and Arabic

# v6.7.1 Alpha4

###### 2026/07/09

* `Hint` First public release; pairs with AutoJs6 of the same version (v6.7.1 Alpha4)
* `Feature` Split off from the AutoJs6 main repository as a standalone plugin repository with the initial template APK plugin service
* `Feature` Established the Runtime-Kit-driven pipeline, triggered by the AutoJs6 main repository, that fetches, verifies, builds, and publishes the plugin
