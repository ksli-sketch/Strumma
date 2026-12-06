/*
 * Strumma (2026)
 * © Akumaki
 * GPL-3.0 License | Contributors: see git history
 */

package dev.akumaki.strumma.utils

/**
 * A GitHub repository named by build configuration. [parseOrNull] rejects blank or malformed
 * values so callers turn GitHub-backed features off instead of requesting broken URLs.
 */
data class GitHubRepository(
    val owner: String,
    val name: String,
) {
    val webUrl: String
        get() = "https://github.com/$owner/$name"

    val apiUrl: String
        get() = "https://api.github.com/repos/$owner/$name"

    fun rawFileUrl(
        branch: String,
        path: String,
    ): String = "https://raw.githubusercontent.com/$owner/$name/$branch/${path.trimStart('/')}"

    /**
     * The newest [count] commits. No branch is named, so GitHub lists the repository's default branch, whatever a
     * fork calls it.
     */
    fun recentCommitsApiUrl(count: Int): String = "$apiUrl/commits?per_page=$count"

    companion object {
        private val OwnerPattern = Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,38})$")
        private val NamePattern = Regex("^[A-Za-z0-9._-]{1,100}$")

        fun parseOrNull(
            owner: String?,
            name: String?,
        ): GitHubRepository? {
            val normalizedOwner = owner?.trim().orEmpty()
            val normalizedName = name?.trim()?.removeSuffix(".git").orEmpty()
            if (!OwnerPattern.matches(normalizedOwner)) return null
            if (!NamePattern.matches(normalizedName) || normalizedName == "." || normalizedName == "..") return null
            return GitHubRepository(normalizedOwner, normalizedName)
        }
    }
}
