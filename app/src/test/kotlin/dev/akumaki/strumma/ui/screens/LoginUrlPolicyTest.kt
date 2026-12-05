/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUrlPolicyTest {
    @Test
    fun `recovery links to YouTube pages are opened as given`() {
        val url = "https://music.youtube.com/watch?v=dQw4w9WgXcQ"
        assertEquals(url, LoginUrlPolicy.startUrl(url))
        assertEquals("https://www.youtube.com/", LoginUrlPolicy.startUrl(" https://www.youtube.com/ "))
        assertEquals("https://youtube.com:443/", LoginUrlPolicy.startUrl("https://youtube.com:443/"))
        assertEquals(LoginUrlPolicy.DEFAULT_LOGIN_URL, LoginUrlPolicy.startUrl(LoginUrlPolicy.DEFAULT_LOGIN_URL))
    }

    @Test
    fun `escaped characters in the start address are kept`() {
        val url = "https://accounts.google.com/ServiceLogin?continue=https%3A%2F%2Fmusic.youtube.com%2Fwatch%3Fv%3Da%2Bb"
        assertEquals(url, LoginUrlPolicy.startUrl(url))
    }

    @Test
    fun `missing addresses use the default sign-in page`() {
        assertEquals(LoginUrlPolicy.DEFAULT_LOGIN_URL, LoginUrlPolicy.startUrl(null))
        assertEquals(LoginUrlPolicy.DEFAULT_LOGIN_URL, LoginUrlPolicy.startUrl(""))
        assertEquals(LoginUrlPolicy.DEFAULT_LOGIN_URL, LoginUrlPolicy.startUrl("   "))
    }

    @Test
    fun `addresses from other sites are never opened`() {
        listOf(
            "https://evil.example/login",
            "https://youtube.com.evil.example/",
            "https://evilyoutube.com/",
            "https://accounts.google.com.evil.example/",
            "https://evil.example/?next=https://music.youtube.com",
            "https://user@music.youtube.com/",
            "https://music.youtube.com:8443/",
            "http://music.youtube.com/watch?v=x",
            "javascript:alert(1)",
            "file:///data/data/dev.akumaki.strumma/shared_prefs/x.xml",
            "intent://music.youtube.com#Intent;scheme=https;end",
            "//music.youtube.com/watch",
            "music.youtube.com/watch",
            "https://music.youtube.com/watch?v=%zz",
            "https://",
        ).forEach { url ->
            assertNull(url, LoginUrlPolicy.trustedStartUrlOrNull(url))
            assertEquals(url, LoginUrlPolicy.DEFAULT_LOGIN_URL, LoginUrlPolicy.startUrl(url))
        }
    }

    @Test
    fun `only YouTube pages may report sign-in data`() {
        assertTrue(LoginUrlPolicy.mayReportLoginContext("https://music.youtube.com/"))
        assertTrue(LoginUrlPolicy.mayReportLoginContext("https://www.youtube.com/account"))
        assertTrue(LoginUrlPolicy.mayReportLoginContext("https://youtube.com/"))

        assertFalse(LoginUrlPolicy.mayReportLoginContext(null))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("https://accounts.google.com/ServiceLogin"))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("https://evil.example/"))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("https://youtube.com.evil.example/"))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("http://music.youtube.com/"))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("data:text/html,<script>Android.x()</script>"))
        assertFalse(LoginUrlPolicy.mayReportLoginContext("about:blank"))
    }

    @Test
    fun `YouTube hosts are matched on label boundaries`() {
        assertTrue(LoginUrlPolicy.isYouTubeHost("youtube.com"))
        assertTrue(LoginUrlPolicy.isYouTubeHost("MUSIC.YouTube.com"))
        assertTrue(LoginUrlPolicy.isYouTubeHost("music.youtube.com."))
        assertFalse(LoginUrlPolicy.isYouTubeHost(null))
        assertFalse(LoginUrlPolicy.isYouTubeHost(""))
        assertFalse(LoginUrlPolicy.isYouTubeHost("notyoutube.com"))
        assertFalse(LoginUrlPolicy.isYouTubeHost("youtube.com.example"))
    }
}
