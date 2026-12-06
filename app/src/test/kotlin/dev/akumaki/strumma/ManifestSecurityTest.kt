/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestSecurityTest {
    private val androidNamespace = "http://schemas.android.com/apk/res/android"

    private fun usesPermission(
        manifestPath: String,
        name: String,
    ): Element? {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val document = factory.newDocumentBuilder().parse(File(manifestPath))
        val permissions = document.getElementsByTagName("uses-permission")
        for (index in 0 until permissions.length) {
            val element = permissions.item(index) as Element
            if (element.getAttributeNS(androidNamespace, "name") == name) return element
        }
        return null
    }

    private fun activity(name: String): Element? {
        val manifest = File("src/main/AndroidManifest.xml")
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val document = factory.newDocumentBuilder().parse(manifest)
        val activities = document.getElementsByTagName("activity")
        for (index in 0 until activities.length) {
            val element = activities.item(index) as Element
            if (element.getAttributeNS(androidNamespace, "name") == name) return element
        }
        return null
    }

    @Test
    fun crashReportActivityIsNotExportedToOtherApps() {
        val debugActivity = activity(".DebugActivity")
        assertNotNull("DebugActivity must be declared", debugActivity)
        assertEquals("false", debugActivity!!.getAttributeNS(androidNamespace, "exported"))
        assertEquals(0, debugActivity.getElementsByTagName("intent-filter").length)
    }

    @Test
    fun castDiscoveryScansAreDeclaredAsNotUsedForLocation() {
        for (name in listOf("android.permission.BLUETOOTH_SCAN", "android.permission.NEARBY_WIFI_DEVICES")) {
            val permission = usesPermission("src/gms/AndroidManifest.xml", name)
            assertNotNull("$name must be declared in the gms manifest", permission)
            assertEquals(name, "neverForLocation", permission!!.getAttributeNS(androidNamespace, "usesPermissionFlags"))
        }
    }
}
