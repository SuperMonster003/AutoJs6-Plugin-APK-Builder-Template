APK Builder Template provides the standalone app template and the packaging core for "Build APK" in AutoJs6, which packages a script or project into an APK that runs without AutoJs6 installed. The plugin has no icon or interface; AutoJs6 calls it automatically while packaging, everything runs on the device, and no project source is uploaded.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. In the AutoJs6 file manager, open the menu of a script or project and choose "Build APK"; the editor menu has the same item.
3. Fill in the app information and start packaging; AutoJs6 calls this plugin automatically to produce the APK.

### Main features

- **Version pairing**: each plugin build belongs to one AutoJs6 version, shown by the suffix at the end of the version name (for example `+autojs6-6.8.0`); the Plugin Center picks the build for the current AutoJs6 and the device architecture.
- **Signing**: a default keystore is built in, and a custom keystore can be used when packaging.
- **On-device packaging**: packaging happens on the same device; AutoJs6 checks the APK produced by the plugin before saving it, and keeps the previous output when packaging fails.
- **Slimming options**: with AutoJs6 6.8.1 or later, the build page can keep only some languages, leave out the accessibility service or the notification listener service, and include runtime DEX compilation when needed (required when the packaged app converts jars of class files to dex at run time; jars inside the project are converted while packaging and load without it).

### Requirements

- Android 7.0 or later, AutoJs6 6.8.0 or later.
- The AutoJs6 version must match the plugin build: within the compatible range but not an exact match, a risk prompt appears; outside the range, packaging is not possible.

### FAQ

**What to do when "APK Builder template is unavailable" appears**

This prompt appears when this plugin is not installed, is turned off or does not match the current AutoJs6. Tap "Plugin center" in the dialog, install or enable the build that matches the current AutoJs6, and try again.

**Why a version mismatch prompt appears before packaging**

The plugin build is for a different AutoJs6 version, but the current one is within its declared compatible range. Tap "Continue with plugin template" to keep packaging, although the generated app may not run correctly; after updating to the matching build in the Plugin Center, the prompt no longer appears.

**Why the Plugin Center asks to uninstall before installing**

When the plugin build that matches the current AutoJs6 has a lower version than the installed one (for example after AutoJs6 is rolled back), Android does not allow installing a lower version over it, so uninstall this plugin first and then install.

**Why there is no launcher icon**

The plugin has no entry of its own and is only called by AutoJs6 while packaging. Its installation can be confirmed in the app list of the system settings.

See [AutoJs6 documentation > Project configuration](https://supermonster003.github.io/AutoJs6-Documentation/#/projectConfig) for packaging settings of a project, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template) for other information.
