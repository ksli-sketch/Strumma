/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerTest {
    private fun version(text: String): SemVer = requireNotNull(parseSemVerOrNull(text)) { "Not parsed: $text" }

    @Test
    fun `numeric pre-release identifiers longer than a Long are parsed`() {
        val tag = "v1.2.3-rc.12345678901234567890123"
        val parsed = version(tag)
        assertEquals("1.2.3-rc.12345678901234567890123", parsed.normalizedName())
        assertTrue(version("v1.2.3-rc.12345678901234567890124") > parsed)
        assertTrue(version("v1.2.3-rc.9") < parsed)
    }

    @Test
    fun `pre-release identifiers follow SemVer precedence`() {
        val ordered =
            listOf(
                "1.0.0-alpha",
                "1.0.0-alpha.1",
                "1.0.0-alpha.beta",
                "1.0.0-beta",
                "1.0.0-beta.2",
                "1.0.0-beta.11",
                "1.0.0-rc.1",
                "1.0.0",
                "1.0.1",
                "1.1.0",
                "2.0.0",
            ).map(::version)
        assertEquals(ordered, ordered.shuffled(java.util.Random(7)).sorted())
    }

    @Test
    fun `versions are found inside tags and names`() {
        assertEquals("4.5.6", version("Strumma v4.5.6").normalizedName())
        assertEquals("4.5.6", version("v4.5.6+build.7").normalizedName())
        assertNull(parseSemVerOrNull("nightly"))
        assertNull(parseSemVerOrNull("v1.2"))
    }
}
