/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.innertube

import dev.akumaki.strumma.innertube.models.response.BrowseResponse
import dev.akumaki.strumma.innertube.pages.AlbumPage
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Album pages put the explicit badge in the header's `subtitleBadge`. It used to be ignored, so every album
 * opened from YouTube Music was saved and shown as clean.
 */
class AlbumPageExplicitTest {
    // The same settings InnerTube uses to decode responses.
    private val json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            encodeDefaults = true
        }

    private fun albumResponse(subtitleBadge: String?): BrowseResponse {
        val badge = subtitleBadge?.let { ""","subtitleBadge": $it""" }.orEmpty()
        return json.decodeFromString(
            BrowseResponse.serializer(),
            """
            {
              "responseContext": {},
              "contents": {
                "twoColumnBrowseResultsRenderer": {
                  "tabs": [
                    {
                      "tabRenderer": {
                        "content": {
                          "sectionListRenderer": {
                            "contents": [
                              {
                                "musicResponsiveHeaderRenderer": {
                                  "title": { "runs": [{ "text": "Night Drive" }] },
                                  "subtitle": { "runs": [{ "text": "Album" }, { "text": " • " }, { "text": "2026" }] }
                                  $badge
                                }
                              }
                            ]
                          }
                        }
                      }
                    }
                  ]
                }
              }
            }
            """.trimIndent(),
        )
    }

    @Test
    fun `an album with the explicit badge is explicit`() {
        val response =
            albumResponse(
                """[{ "musicInlineBadgeRenderer": { "icon": { "iconType": "MUSIC_EXPLICIT_BADGE" } } }]""",
            )

        assertEquals("Night Drive", AlbumPage.getTitle(response))
        assertTrue(AlbumPage.isExplicit(response))
    }

    @Test
    fun `an album without the explicit badge is not explicit`() {
        assertFalse(AlbumPage.isExplicit(albumResponse(subtitleBadge = null)))
        assertFalse(AlbumPage.isExplicit(albumResponse("[]")))
        assertFalse(
            AlbumPage.isExplicit(
                albumResponse("""[{ "musicInlineBadgeRenderer": { "icon": { "iconType": "LIBRARY_SAVED" } } }]"""),
            ),
        )
    }

    @Test
    fun `a response without an album header is not explicit`() {
        val response = json.decodeFromString(BrowseResponse.serializer(), """{ "responseContext": {} }""")

        assertFalse(AlbumPage.isExplicit(response))
    }
}
