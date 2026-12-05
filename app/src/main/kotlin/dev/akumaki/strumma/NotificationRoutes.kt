/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma

/**
 * Screens that the app's own notifications open through MainActivity's [EXTRA_ROUTE] extra.
 *
 * MainActivity is exported, so any app can start it with this extra. Only the routes the notifications use are
 * accepted; any other value is ignored rather than handed to the navigation graph.
 */
internal object NotificationRoutes {
    const val EXTRA_ROUTE = "navigate_to"
    const val UPDATE = "settings/update"
    private const val RECOGNITION_DETAILS_PREFIX = "music_recognition/details/"

    /** The URL-safe, unpadded Base64 alphabet that [recognitionDetails] payloads use. */
    private val encodedTrackPattern = Regex("[A-Za-z0-9_-]{1,65536}")

    fun recognitionDetails(encodedTrack: String): String = RECOGNITION_DETAILS_PREFIX + encodedTrack

    fun allowedRouteOrNull(route: String?): String? {
        if (route == null) return null
        if (route == UPDATE) return route
        if (!route.startsWith(RECOGNITION_DETAILS_PREFIX)) return null
        return route.takeIf { encodedTrackPattern.matches(route.substring(RECOGNITION_DETAILS_PREFIX.length)) }
    }
}
