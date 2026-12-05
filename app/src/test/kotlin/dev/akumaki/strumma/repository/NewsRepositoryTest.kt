/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsRepositoryTest {
    private val base = "https://news.example.org/feed"

    @Test
    fun `metadata and content URLs are built under the configured base`() {
        assertEquals("$base/metadata.json", NewsRepository.metadataUrl(base))
        assertEquals("$base/content/2026-12-05_release.md", NewsRepository.contentUrlOrNull(base, "2026-12-05_release.md"))
    }

    @Test
    fun `news ids that could leave the content folder are rejected`() {
        for (id in listOf("", ".", "..", "../metadata.json", "a/b", "a\\b", "%2e%2e", "id?x=1", "id#frag", "with space", "ü")) {
            assertFalse("id '$id' must be rejected", NewsRepository.isValidNewsId(id))
            assertNull(NewsRepository.contentUrlOrNull(base, id))
        }
    }

    @Test
    fun `plain news ids are accepted`() {
        for (id in listOf("1", "release-16.1.0", "post_2026.12.05", "A".repeat(128))) {
            assertTrue("id '$id' must be accepted", NewsRepository.isValidNewsId(id))
        }
        assertFalse(NewsRepository.isValidNewsId("A".repeat(129)))
    }
}
