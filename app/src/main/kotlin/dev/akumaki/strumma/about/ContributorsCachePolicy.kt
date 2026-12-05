/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.about

import dev.akumaki.strumma.utils.GitHubRepository

/**
 * When the cached GitHub contributors list may be shown without asking GitHub again.
 *
 * The list is kept for [REFRESH_INTERVAL_MS] and then revalidated with its ETag. A list cached for another
 * repository (the configured source repository changed) is never shown.
 */
internal object ContributorsCachePolicy {
    const val REFRESH_INTERVAL_MS: Long = 24 * 60 * 60 * 1000L

    fun repositoryKey(repository: GitHubRepository): String = "${repository.owner}/${repository.name}".lowercase()

    fun cacheBelongsTo(
        cachedRepositoryKey: String?,
        repository: GitHubRepository,
    ): Boolean = cachedRepositoryKey == repositoryKey(repository)

    /** A check time in the future (the clock was changed) does not count as fresh. */
    fun isFresh(
        lastCheckedAtMs: Long?,
        nowMs: Long,
    ): Boolean = lastCheckedAtMs != null && nowMs >= lastCheckedAtMs && nowMs - lastCheckedAtMs < REFRESH_INTERVAL_MS
}
