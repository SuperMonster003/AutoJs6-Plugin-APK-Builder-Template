package org.autojs.plugin.apkbuilder.template.impl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import pxb.android.axml.AxmlReader
import pxb.android.axml.AxmlVisitor
import pxb.android.axml.AxmlWriter
import pxb.android.axml.NodeVisitor
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Optional service declarations (project.json `accessibilityService` / `notificationListenerService`, AutoJs6 inrt-slim
 * D7 / P1.6). The manifest audit runs on a real template manifest: only the selected service nodes may disappear.
 */
class RemoteApkServiceDeclarationsTest {

    @Test
    fun serviceDeclarationValuesAreStrictBooleansDefaultingToDeclared() {
        val key = RemoteProjectConfigParser.KEY_ACCESSIBILITY_SERVICE
        assertTrue(RemoteProjectConfigParser.serviceDeclarationValue(key, null))
        assertTrue(RemoteProjectConfigParser.serviceDeclarationValue(key, true))
        assertFalse(RemoteProjectConfigParser.serviceDeclarationValue(key, false))
        listOf<Any>("false", "true", 0, 1, 0L).forEach { value ->
            val error = assertThrows(IOException::class.java) {
                RemoteProjectConfigParser.serviceDeclarationValue(key, value)
            }
            assertEquals("Project accessibilityService must be a boolean.", error.message)
        }
    }

    @Test
    fun templateManifestAuditRemovesOnlyTheDeselectedServices() {
        val template = readSample()
        val original = ManifestSummary.of(template)
        assertTrue(ACCESSIBILITY in original.components)
        assertTrue(NOTIFICATION_LISTENER in original.components)

        for (accessibility in listOf(true, false)) {
            for (notificationListener in listOf(true, false)) {
                val edited = ManifestSummary.of(edit(template, accessibility, notificationListener))
                val expectedComponents = original.components
                    .filterNot { it in LEGACY_IGNORED_COMPONENTS }
                    .filterNot { !accessibility && it == ACCESSIBILITY }
                    .filterNot { !notificationListener && it == NOTIFICATION_LISTENER }
                    .toSet()
                val label = "accessibility=$accessibility, notificationListener=$notificationListener"
                assertEquals(label, expectedComponents, edited.components)
                assertEquals(label, accessibility, ACCESSIBILITY in edited.components)
                assertEquals(label, notificationListener, NOTIFICATION_LISTENER in edited.components)
                // The service children go with the node; nothing else of the template changes.
                assertEquals(label, accessibility, ACCESSIBILITY_ACTION in edited.actions.map { it.second })
                assertEquals(label, notificationListener, NOTIFICATION_LISTENER_ACTION in edited.actions.map { it.second })
                assertEquals(label, accessibility, "android.accessibilityservice" in edited.metaData.map { it.second })
                assertEquals(label, original.usesPermissions, edited.usesPermissions)
                val kept = { entry: Pair<String, String> -> entry.first == "" || entry.first in expectedComponents }
                assertEquals(label, original.actions.filter(kept).toSet(), edited.actions)
                assertEquals(
                    label,
                    original.metaData.filter(kept).filterNot { it.second == "android.app.shortcuts" }.toSet(),
                    edited.metaData,
                )
            }
        }
    }

    @Test
    fun renamedServicesAreMatchedByTheirIntentFilterAction() {
        val writer = AxmlWriter()
        val manifest = writer.child(null, "manifest")
        manifest.attr(null, "package", -1, NodeVisitor.TYPE_STRING, "org.autojs.fixture")
        val application = manifest.child(null, "application")
        fun service(name: String, action: String?) = application.child(null, "service").apply {
            attr(NS_ANDROID, "name", android.R.attr.name, NodeVisitor.TYPE_STRING, name)
            if (action != null) {
                child(null, "intent-filter").apply {
                    child(null, "action").apply {
                        attr(NS_ANDROID, "name", android.R.attr.name, NodeVisitor.TYPE_STRING, action)
                        end()
                    }
                    end()
                }
            }
            end()
        }
        service("org.example.RenamedAccessibility", ACCESSIBILITY_ACTION)
        service("org.example.RenamedListener", NOTIFICATION_LISTENER_ACTION)
        service("org.example.Unrelated", "org.example.action.RUN")
        service("org.example.NoFilter", null)
        application.end()
        manifest.end()
        writer.end()
        val source = writer.toByteArray()

        val both = ManifestSummary.of(edit(source, accessibility = false, notificationListener = false))
        assertEquals(setOf("service:org.example.Unrelated", "service:org.example.NoFilter"), both.components)
        val listenerOnly = ManifestSummary.of(edit(source, accessibility = true, notificationListener = false))
        assertEquals(
            setOf(
                "service:org.example.RenamedAccessibility",
                "service:org.example.Unrelated",
                "service:org.example.NoFilter",
            ),
            listenerOnly.components,
        )
        val unchanged = ManifestSummary.of(edit(source, accessibility = true, notificationListener = true))
        assertEquals(4, unchanged.components.size)
    }

    private fun edit(source: ByteArray, accessibility: Boolean, notificationListener: Boolean): ByteArray {
        val output = ByteArrayOutputStream()
        RemoteApkManifestEditor(source.inputStream())
            .setServiceDeclarations(accessibility, notificationListener)
            .commit()
            .writeTo(output)
        return output.toByteArray()
    }

    private fun readSample(): ByteArray {
        val stream = javaClass.classLoader!!.getResourceAsStream(SAMPLE)
            ?: throw AssertionError("Missing test resource $SAMPLE")
        return stream.use { it.readBytes() }
    }

    /**
     * Component nodes as "tag:android:name"; intent-filter actions and meta-data names paired with the component they
     * belong to ("" outside components); uses-permission names.
     */
    private class ManifestSummary(
        val components: Set<String>,
        val actions: Set<Pair<String, String>>,
        val metaData: Set<Pair<String, String>>,
        val usesPermissions: Set<String>,
    ) {
        companion object {
            private val COMPONENT_TAGS = setOf("activity", "activity-alias", "service", "receiver", "provider")

            fun of(manifest: ByteArray): ManifestSummary {
                val components = linkedSetOf<String>()
                val actions = linkedSetOf<Pair<String, String>>()
                val metaData = linkedSetOf<Pair<String, String>>()
                val usesPermissions = linkedSetOf<String>()

                fun visitor(tag: String?, owner: () -> String): NodeVisitor = object : NodeVisitor() {
                    private var component: String? = null

                    override fun child(ns: String?, name: String?): NodeVisitor =
                        visitor(name) { component ?: owner() }

                    override fun attr(ns: String?, name: String?, resourceId: Int, type: Int, value: Any?) {
                        if (ns != NS_ANDROID || name != "name" || value !is String) return
                        when (tag) {
                            in COMPONENT_TAGS -> component = "$tag:$value".also { components += it }
                            "action" -> actions += owner() to value
                            "meta-data" -> metaData += owner() to value
                            "uses-permission" -> usesPermissions += value
                        }
                    }
                }
                AxmlReader(manifest).accept(object : AxmlVisitor() {
                    override fun child(ns: String?, name: String?): NodeVisitor = visitor(name) { "" }
                })
                return ManifestSummary(components, actions, metaData, usesPermissions)
            }
        }
    }

    private companion object {
        const val NS_ANDROID = "http://schemas.android.com/apk/res/android"
        const val SAMPLE = "manifest/inrt-template-6.8.0-AndroidManifest.xml"
        const val ACCESSIBILITY = "service:" + RemoteApkManifestEditor.ACCESSIBILITY_SERVICE_CLASS
        const val NOTIFICATION_LISTENER = "service:" + RemoteApkManifestEditor.NOTIFICATION_LISTENER_SERVICE_CLASS
        const val ACCESSIBILITY_ACTION = RemoteApkManifestEditor.ACCESSIBILITY_SERVICE_ACTION
        const val NOTIFICATION_LISTENER_ACTION = RemoteApkManifestEditor.NOTIFICATION_LISTENER_SERVICE_ACTION

        /** The legacy deny list of the editor (S7), still applied to old templates. */
        val LEGACY_IGNORED_COMPONENTS = setOf(
            "activity:org.autojs.autojs.external.open.EditIntentActivity",
            "activity:org.autojs.autojs.external.open.RunIntentActivity",
            "activity:org.autojs.autojs.external.open.ImportIntentActivity",
            "service:org.autojs.autojs.external.tile.LayoutBoundsTile",
            "service:org.autojs.autojs.external.tile.LayoutHierarchyTile",
        )
    }
}
