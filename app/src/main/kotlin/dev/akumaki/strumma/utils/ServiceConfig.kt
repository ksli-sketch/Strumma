/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

import dev.akumaki.strumma.BuildConfig
import java.net.URI

/**
 * Build-time switches for online services that depend on infrastructure outside the app.
 * Each one is off unless the matching key is set when building (see CONTRIBUTING.md).
 */
object ServiceConfig {
    private const val AssetBranch = "main"
    private const val AppIconPath = "fastlane/metadata/android/en-US/images/icon.png"
    private const val PauseIconPath = "fastlane/metadata/android/en-US/images/RPC/pause_icon.png"

    /** Repository named by GITHUB_OWNER / GITHUB_REPO, or null when not configured. */
    val sourceRepository: GitHubRepository? by lazy {
        GitHubRepository.parseOrNull(BuildConfig.GITHUB_OWNER, BuildConfig.GITHUB_REPO)
    }

    val isDiscordConfigured: Boolean
        get() = isValidDiscordApplicationId(BuildConfig.DISCORD_APPLICATION_ID)

    val togetherServerUrl: String? by lazy { normalizeHttpsBaseUrlOrNull(BuildConfig.TOGETHER_SERVER_URL) }

    val newsBaseUrl: String? by lazy { normalizeHttpsBaseUrlOrNull(BuildConfig.NEWS_BASE_URL) }

    val appIconUrl: String?
        get() = sourceRepository?.rawFileUrl(AssetBranch, AppIconPath)

    val pauseIconUrl: String?
        get() = sourceRepository?.rawFileUrl(AssetBranch, PauseIconPath)

    fun isValidDiscordApplicationId(id: String): Boolean = id.isNotEmpty() && id.all { it in '0'..'9' } && (id.toLongOrNull() ?: 0L) > 0L

    /**
     * Returns [raw] without a trailing slash when it is an absolute https URL with a host and nothing after the path.
     * Plain http is rejected because the app's network security config does not permit cleartext traffic.
     */
    fun normalizeHttpsBaseUrlOrNull(raw: String?): String? {
        val candidate = raw?.trim().orEmpty()
        if (candidate.isEmpty()) return null
        val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        if (uri.host.isNullOrBlank() || uri.rawUserInfo != null || uri.rawQuery != null || uri.rawFragment != null) return null
        return candidate.trimEnd('/')
    }
}

/** Default label of the second Discord Rich Presence button. */
const val DefaultProjectButtonLabel = "Go to Strumma"

/** Default target of the second Discord Rich Presence button: the configured repository, or no button. */
fun defaultProjectButtonUrl(): String = ServiceConfig.sourceRepository?.webUrl.orEmpty()
