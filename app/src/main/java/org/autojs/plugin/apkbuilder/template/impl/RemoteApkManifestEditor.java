package org.autojs.plugin.apkbuilder.template.impl;

import pxb.android.StringItem;
import pxb.android.axml.AxmlReader;
import pxb.android.axml.AxmlWriter;
import pxb.android.axml.NodeVisitor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

class RemoteApkManifestEditor {

    private static final String NS_ANDROID = "http://schemas.android.com/apk/res/android";

    // Optional service declarations (project.json accessibilityService / notificationListenerService, D7).
    // A service is matched by its class name or, in case a template renames the class, by its intent-filter action.
    static final String ACCESSIBILITY_SERVICE_CLASS = "org.autojs.autojs.core.accessibility.AccessibilityServiceUsher";
    static final String ACCESSIBILITY_SERVICE_ACTION = "android.accessibilityservice.AccessibilityService";
    static final String NOTIFICATION_LISTENER_SERVICE_CLASS = "org.autojs.autojs.core.notification.NotificationListenerService";
    static final String NOTIFICATION_LISTENER_SERVICE_ACTION = "android.service.notification.NotificationListenerService";

    private final InputStream mManifestInputStream;
    private boolean mAccessibilityServiceDeclared = true;
    private boolean mNotificationListenerServiceDeclared = true;
    private int mVersionCode = -1;
    private int mSplashThemeId;
    private int mNoSplashThemeId;
    private String mVersionName;
    private String mAppName;
    private String mPackageName;
    private Set<String> mPermissions;
    private byte[] mManifestData;

    RemoteApkManifestEditor(InputStream manifestInputStream) {
        mManifestInputStream = manifestInputStream;
    }

    RemoteApkManifestEditor setVersionCode(int versionCode) {
        mVersionCode = versionCode;
        return this;
    }

    RemoteApkManifestEditor setVersionName(String versionName) {
        mVersionName = versionName;
        return this;
    }

    RemoteApkManifestEditor setAppName(String appName) {
        mAppName = appName;
        return this;
    }

    RemoteApkManifestEditor setPackageName(String packageName) {
        mPackageName = packageName;
        return this;
    }

    RemoteApkManifestEditor setPermissions(Collection<String> permissions) {
        mPermissions = permissions == null ? null : new HashSet<>(permissions);
        // Chromium requires this normal permission as well as the user's microphone grant.
        if (mPermissions != null && mPermissions.contains("android.permission.RECORD_AUDIO")) {
            mPermissions.add("android.permission.MODIFY_AUDIO_SETTINGS");
            mPermissions.add("android.permission.FOREGROUND_SERVICE_MICROPHONE");
        }
        if (mPermissions != null && mPermissions.contains("android.permission.CAMERA"))
            mPermissions.add("android.permission.FOREGROUND_SERVICE_CAMERA");
        if (mPermissions != null && mPermissions.stream().anyMatch(p -> p.startsWith("android.permission.FOREGROUND_SERVICE_")))
            mPermissions.add("android.permission.FOREGROUND_SERVICE");
        return this;
    }

    /**
     * False removes the whole service node (with its intent-filter and meta-data children). The xml resource the
     * accessibility meta-data points to stays; nothing else in the template exists only for these services.
     */
    RemoteApkManifestEditor setServiceDeclarations(boolean accessibilityService, boolean notificationListenerService) {
        mAccessibilityServiceDeclared = accessibilityService;
        mNotificationListenerServiceDeclared = notificationListenerService;
        return this;
    }

    RemoteApkManifestEditor setSplashThemeReplacement(int splashThemeId, int noSplashThemeId) {
        mSplashThemeId = splashThemeId;
        mNoSplashThemeId = noSplashThemeId;
        return this;
    }

    RemoteApkManifestEditor commit() throws IOException {
        AxmlWriter writer = new MutableAxmlWriter();
        AxmlReader reader = new AxmlReader(readFully(mManifestInputStream));
        reader.accept(writer);
        mManifestData = writer.toByteArray();
        return this;
    }

    void writeTo(OutputStream manifestOutputStream) throws IOException {
        try (OutputStream output = manifestOutputStream) {
            output.write(mManifestData);
        }
    }

    private static byte[] readFully(InputStream input) throws IOException {
        try (InputStream source = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[256 * 1024];
            int read;
            while ((read = source.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private void onAttr(AxmlWriter.Attr attr) {
        if ("package".equals(attr.name.data) && mPackageName != null && attr.value instanceof StringItem) {
            ((StringItem) attr.value).data = mPackageName;
            return;
        }
        if (attr.ns == null || !NS_ANDROID.equals(attr.ns.data)) {
            rewriteAuthorities(attr);
            return;
        }
        if ("theme".equals(attr.name.data)
                && mSplashThemeId != 0
                && mNoSplashThemeId != 0
                && attr.value instanceof Integer
                && (Integer) attr.value == mSplashThemeId
        ) {
            attr.value = mNoSplashThemeId;
            return;
        }
        if ("versionCode".equals(attr.name.data) && mVersionCode != -1) {
            attr.value = mVersionCode;
            return;
        }
        if ("versionName".equals(attr.name.data) && mVersionName != null) {
            attr.value = new StringItem(mVersionName);
            return;
        }
        if ("label".equals(attr.name.data) && mAppName != null && attr.value instanceof StringItem) {
            ((StringItem) attr.value).data = mAppName;
            return;
        }
        rewriteAuthorities(attr);
    }

    private void rewriteAuthorities(AxmlWriter.Attr attr) {
        if (!"authorities".equals(attr.name.data) || mPackageName == null || !(attr.value instanceof StringItem)) {
            return;
        }
        ((StringItem) attr.value).data = ((StringItem) attr.value).data.replace(BuildConfig.TEMPLATE_PACKAGE_NAME, mPackageName);
    }

    private boolean shouldIgnoreComponentNode(String nodeName, String componentClassName) {
        if ("meta-data".equals(nodeName) && "android.app.shortcuts".equals(componentClassName)) {
            return true;
        }
        return "org.autojs.autojs.external.open.EditIntentActivity".equals(componentClassName)
                || "org.autojs.autojs.external.open.RunIntentActivity".equals(componentClassName)
                || "org.autojs.autojs.external.open.ImportIntentActivity".equals(componentClassName)
                || "org.autojs.autojs.external.tile.LayoutBoundsTile".equals(componentClassName)
                || "org.autojs.autojs.external.tile.LayoutHierarchyTile".equals(componentClassName);
    }

    private boolean isPermissionRequired(String permissionName) {
        return mPermissions == null || mPermissions.contains(permissionName);
    }

    private boolean shouldRemoveService(MutableAxmlWriter.MutableNodeImpl service) {
        if (!mAccessibilityServiceDeclared
                && service.declares(ACCESSIBILITY_SERVICE_CLASS, ACCESSIBILITY_SERVICE_ACTION)) {
            return true;
        }
        return !mNotificationListenerServiceDeclared
                && service.declares(NOTIFICATION_LISTENER_SERVICE_CLASS, NOTIFICATION_LISTENER_SERVICE_ACTION);
    }

    private class MutableAxmlWriter extends AxmlWriter {
        private class MutableNodeImpl extends AxmlWriter.NodeImpl {
            private String mAndroidName;

            MutableNodeImpl(String ns, String name) {
                super(ns, name);
            }

            /** True when this node is named {@code className} or has an intent-filter with {@code action}. */
            boolean declares(String className, String action) {
                if (className.equals(mAndroidName)) {
                    return true;
                }
                for (NodeImpl child : children) {
                    if (!(child instanceof MutableNodeImpl)) continue;
                    MutableNodeImpl filter = (MutableNodeImpl) child;
                    if (!"intent-filter".equals(filter.name.data)) continue;
                    for (NodeImpl grandChild : filter.children) {
                        if (grandChild instanceof MutableNodeImpl
                                && "action".equals(((MutableNodeImpl) grandChild).name.data)
                                && action.equals(((MutableNodeImpl) grandChild).mAndroidName)
                        ) {
                            return true;
                        }
                    }
                }
                return false;
            }

            @Override
            public void end() {
                // Children are complete only here; ignore is read when the tree is written.
                if (!this.ignore && "service".equals(this.name.data) && shouldRemoveService(this)) {
                    this.ignore = true;
                }
                super.end();
            }

            @Override
            protected void onAttr(AxmlWriter.Attr attr) {
                if (attr.ns != null
                        && NS_ANDROID.equals(attr.ns.data)
                        && "name".equals(attr.name.data)
                        && attr.value instanceof StringItem
                ) {
                    mAndroidName = ((StringItem) attr.value).data;
                }
                if (attr.ns != null
                        && NS_ANDROID.equals(attr.ns.data)
                        && "name".equals(attr.name.data)
                        && attr.value instanceof StringItem
                        && shouldIgnoreComponentNode(this.name.data, ((StringItem) attr.value).data)
                ) {
                    this.ignore = true;
                    return;
                }
                if ("permission".equals(this.name.data)
                        && "name".equals(attr.name.data)
                        && attr.value instanceof StringItem
                ) {
                    String permissionName = ((StringItem) attr.value).data;
                    if ((BuildConfig.TEMPLATE_PACKAGE_NAME + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION").equals(permissionName)) {
                        ((StringItem) attr.value).data = mPackageName + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION";
                        super.onAttr(attr);
                        return;
                    }
                    if ("org.autojs.permission.PLUGIN".equals(permissionName)) {
                        this.ignore = true;
                        return;
                    }
                }
                if ("uses-permission".equals(this.name.data)
                        && "name".equals(attr.name.data)
                        && attr.value instanceof StringItem
                ) {
                    String permissionName = ((StringItem) attr.value).data;
                    this.ignore = !isPermissionRequired(permissionName);
                    if (this.ignore) {
                        return;
                    }
                }
                RemoteApkManifestEditor.this.onAttr(attr);
                super.onAttr(attr);
            }

            @Override
            public NodeVisitor child(String ns, String name) {
                NodeImpl child = new MutableNodeImpl(ns, name);
                this.children.add(child);
                return child;
            }
        }

        @Override
        public NodeVisitor child(String ns, String name) {
            NodeImpl first = new MutableNodeImpl(ns, name);
            this.firsts.add(first);
            return first;
        }
    }
}
