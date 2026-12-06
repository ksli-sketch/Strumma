/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

/**
 * Builds navigation routes from the YouTube links that other apps and web pages open in MainActivity.
 *
 * The values come from the link, so a value that is not a YouTube playlist id is rejected instead of being put in a
 * route. The navigation graph throws when a route matches no destination, which happens for an empty id or one with
 * a `/` in it, and that would crash the app.
 */
internal object YouTubeLinkRoutes {
    /** YouTube playlist ids (PL…, OLAK5uy_…, RD…, VL…, LM and others) use only these characters. */
    private val playlistIdPattern = Regex("[A-Za-z0-9_-]{1,256}")

    /** Returns the route of the online playlist screen for [playlistId], or null when it is not a playlist id. */
    fun onlinePlaylistOrNull(playlistId: String?): String? =
        playlistId
            ?.trim()
            ?.takeIf(playlistIdPattern::matches)
            ?.let { "online_playlist/$it" }
}
