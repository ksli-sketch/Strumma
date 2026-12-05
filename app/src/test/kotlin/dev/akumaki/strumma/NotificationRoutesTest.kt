/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationRoutesTest {
    @Test
    fun `routes used by the app's notifications are accepted`() {
        assertEquals("settings/update", NotificationRoutes.allowedRouteOrNull(NotificationRoutes.UPDATE))
        val details = NotificationRoutes.recognitionDetails("eyJ0aXRsZSI6IkEifQ_-")
        assertEquals("music_recognition/details/eyJ0aXRsZSI6IkEifQ_-", details)
        assertEquals(details, NotificationRoutes.allowedRouteOrNull(details))
    }

    @Test
    fun `other routes sent to the exported activity are ignored`() {
        listOf(
            null,
            "",
            "login?url=https%3A%2F%2Fevil.example",
            "settings/storage",
            "settings/update/extra",
            "settings/update?x=1",
            "music_recognition/details/",
            "music_recognition/details/abc/def",
            "music_recognition/details/abc?x=1",
            "music_recognition/details/abc=",
            "music_recognition/details/a b",
            "MUSIC_RECOGNITION/details/abc",
        ).forEach { route ->
            assertNull(route.toString(), NotificationRoutes.allowedRouteOrNull(route))
        }
    }
}
