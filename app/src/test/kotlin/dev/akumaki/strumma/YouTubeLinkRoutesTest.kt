/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeLinkRoutesTest {
    @Test
    fun `playlist ids from YouTube links open the online playlist screen`() {
        listOf(
            "PLFgquLnL59alCl_2TQvOiD5Vgm1hCaGSI",
            "OLAK5uy_kMSJ1bU5DRCNRBp4TR9c1ZqG9oV2s7ux8",
            "RDCLAK5uy_kmPRjHDECIcuVwnKsx2Ng7fyNgFKWNJFs",
            "VLPLFgquLnL59alCl_2TQvOiD5Vgm1hCaGSI",
            "LM",
        ).forEach { id ->
            assertEquals("online_playlist/$id", YouTubeLinkRoutes.onlinePlaylistOrNull(id))
        }
        assertEquals("online_playlist/PLabc", YouTubeLinkRoutes.onlinePlaylistOrNull(" PLabc "))
    }

    @Test
    fun `values that would match no destination are rejected`() {
        // Uri.getQueryParameter decodes the value, so ?list=a%2Fb arrives here as "a/b".
        listOf(
            null,
            "",
            "   ",
            "a/b",
            "PL../settings",
            "PLabc?x=1",
            "PLabc#top",
            "PL abc",
            "PL%2Fabc",
            "PLé",
            "P".repeat(257),
        ).forEach { value ->
            assertNull(value.toString(), YouTubeLinkRoutes.onlinePlaylistOrNull(value))
        }
    }
}
