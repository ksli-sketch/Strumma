/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceConfigTest {
    @Test
    fun `https base URL is accepted and loses its trailing slash`() {
        assertEquals("https://together.example.org", ServiceConfig.normalizeHttpsBaseUrlOrNull("https://together.example.org/"))
        assertEquals("https://example.org/news/v1", ServiceConfig.normalizeHttpsBaseUrlOrNull("  https://example.org/news/v1  "))
        assertEquals("HTTPS://example.org:8443", ServiceConfig.normalizeHttpsBaseUrlOrNull("HTTPS://example.org:8443"))
    }

    @Test
    fun `unset or malformed base URL disables the service`() {
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull(null))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull(""))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("   "))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("example.org"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("https://"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("https://exa mple.org"))
    }

    @Test
    fun `cleartext and non-web schemes are rejected`() {
        // The network security config blocks cleartext traffic, so an http server could never be reached.
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("http://together.example.org"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("ftp://example.org"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("javascript:alert(1)"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("file:///data/local/tmp"))
    }

    @Test
    fun `credentials query and fragment are rejected`() {
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("https://user:secret@example.org"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("https://example.org/?token=abc"))
        assertNull(ServiceConfig.normalizeHttpsBaseUrlOrNull("https://example.org/#news"))
    }

    @Test
    fun `discord application id must be a positive number`() {
        assertTrue(ServiceConfig.isValidDiscordApplicationId("1234567890123456789"))
        assertFalse(ServiceConfig.isValidDiscordApplicationId(""))
        assertFalse(ServiceConfig.isValidDiscordApplicationId("0"))
        assertFalse(ServiceConfig.isValidDiscordApplicationId("-12"))
        assertFalse(ServiceConfig.isValidDiscordApplicationId("12a4"))
        assertFalse(ServiceConfig.isValidDiscordApplicationId(" 123"))
        assertFalse(ServiceConfig.isValidDiscordApplicationId("99999999999999999999999"))
    }
}
