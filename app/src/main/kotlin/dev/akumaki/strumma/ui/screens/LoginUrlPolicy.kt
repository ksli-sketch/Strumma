/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.ui.screens

import java.net.URI
import java.net.URISyntaxException

/**
 * Decides which pages the YouTube sign-in screen may open and which pages may report sign-in data to the app.
 *
 * The sign-in screen can be opened by a `strumma://login?url=...` link, and any app or web page can send one.
 * Only Google sign-in and YouTube pages are opened from such a link; any other address falls back to the default
 * sign-in page. Only YouTube pages may pass visitor data, the data sync id or the account index to the app.
 */
internal object LoginUrlPolicy {
    const val DEFAULT_LOGIN_URL = "https://accounts.google.com/ServiceLogin?continue=https%3A%2F%2Fmusic.youtube.com"

    private const val GOOGLE_ACCOUNTS_HOST = "accounts.google.com"
    private const val YOUTUBE_HOST = "youtube.com"

    /**
     * Returns the page the sign-in screen opens first. [requestedUrl] is used exactly as given (it is not decoded
     * again) when it is an https address on a YouTube host or on accounts.google.com; otherwise the default
     * sign-in page is used.
     */
    fun startUrl(requestedUrl: String?): String = trustedStartUrlOrNull(requestedUrl) ?: DEFAULT_LOGIN_URL

    fun trustedStartUrlOrNull(requestedUrl: String?): String? {
        val candidate = requestedUrl?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val uri = parseOrNull(candidate) ?: return null
        if (!uri.isAbsolute || !uri.scheme.equals("https", ignoreCase = true)) return null
        if (uri.rawUserInfo != null) return null
        if (uri.port != -1 && uri.port != 443) return null
        val host = uri.host?.lowercase() ?: return null
        return candidate.takeIf { isYouTubeHost(host) || host == GOOGLE_ACCOUNTS_HOST }
    }

    /** Whether the page at [pageUrl] may hand sign-in data to the app through the JavaScript bridge. */
    fun mayReportLoginContext(pageUrl: String?): Boolean {
        val uri = pageUrl?.let(::parseOrNull) ?: return false
        return uri.scheme.equals("https", ignoreCase = true) && isYouTubeHost(uri.host)
    }

    fun isYouTubeHost(host: String?): Boolean {
        val normalized = host?.lowercase()?.trimEnd('.') ?: return false
        return normalized == YOUTUBE_HOST || normalized.endsWith(".$YOUTUBE_HOST")
    }

    private fun parseOrNull(value: String): URI? =
        try {
            URI(value)
        } catch (_: URISyntaxException) {
            null
        }
}
