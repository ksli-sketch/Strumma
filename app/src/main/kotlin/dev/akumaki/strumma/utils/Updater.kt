/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.utils

import android.net.Uri
import androidx.datastore.preferences.core.edit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import dev.akumaki.strumma.App
import dev.akumaki.strumma.BuildConfig
import dev.akumaki.strumma.constants.GitHubReleasesEtagKey
import dev.akumaki.strumma.constants.GitHubReleasesFingerprintKey
import dev.akumaki.strumma.constants.GitHubReleasesJsonKey
import dev.akumaki.strumma.constants.GitHubReleasesLastCheckedAtKey
import org.json.JSONArray
import org.json.JSONObject

data class GitCommit(
    val sha: String,
    val message: String,
    val author: String,
    val date: String,
    val url: String,
    val authorAvatarUrl: String? = null,
)

data class ReleaseInfo(
    val tagName: String,
    val name: String,
    val body: String?,
    val publishedAt: String,
    val htmlUrl: String,
    val downloadUrl: String? = null,
    val downloadSizeBytes: Long? = null,
    val isDraft: Boolean = false,
    val isPrerelease: Boolean = false,
)

private data class ReleasesNetworkResult(
    val status: HttpStatusCode,
    val body: String?,
    val etag: String?,
)

object Updater {
    private val client = HttpClient { install(HttpTimeout) }
    private const val ReleaseCacheCheckIntervalMs: Long = 6 * 60 * 60 * 1000L

    private val releaseOwner: String
        get() = BuildConfig.RELEASE_GITHUB_OWNER
    private val releaseRepo: String
        get() = BuildConfig.RELEASE_GITHUB_REPO

    private val sourceRepository: GitHubRepository?
        get() = GitHubRepository.parseOrNull(BuildConfig.GITHUB_OWNER, BuildConfig.GITHUB_REPO)

    private val stableReleaseBaseUrl: String
        get() = "https://github.com/$releaseOwner/$releaseRepo/releases"
    var lastCheckTime = -1L
        private set
    private var latestReleaseTag: String? = null
    private var latestReleaseDownloadUrl: String? = null

    private val isUpdaterDistribution: Boolean
        get() =
            BuildConfig.UPDATER_AVAILABLE &&
                GitHubRepository.parseOrNull(releaseOwner, releaseRepo) != null &&
                when (BuildConfig.DISTRIBUTION) {
                    "gms", "foss" -> true
                    else -> false
                }

    private val canDownloadUpdatesDirectly: Boolean
        get() = BuildConfig.DISTRIBUTION == "gms"

    private val releaseArtifactPrefix: String
        get() =
            when (BuildConfig.DISTRIBUTION) {
                "gms" -> "gms-"
                "foss" -> "foss-"
                else -> ""
            }

    private fun stableReleaseArtifactName(): String =
        "app-$releaseArtifactPrefix${BuildConfig.DEVICE}-${BuildConfig.ARCHITECTURE}-release.apk"

    private fun parseReleaseSemVerOrNull(release: ReleaseInfo): SemVer? =
        parseSemVerOrNull(release.tagName) ?: parseSemVerOrNull(release.name)

    internal fun isSameVersion(
        a: String,
        b: String,
    ): Boolean {
        val aSemVer = parseSemVerOrNull(a)
        val bSemVer = parseSemVerOrNull(b)
        return if (aSemVer != null && bSemVer != null) {
            aSemVer.major == bSemVer.major &&
                aSemVer.minor == bSemVer.minor &&
                aSemVer.patch == bSemVer.patch &&
                aSemVer.preRelease == bSemVer.preRelease
        } else {
            a.trim() == b.trim()
        }
    }

    internal fun isUpdateAvailable(
        latestVersion: String,
        currentVersion: String,
    ): Boolean {
        val latestSemVer = parseSemVerOrNull(latestVersion)
        val currentSemVer = parseSemVerOrNull(currentVersion)
        return if (latestSemVer != null && currentSemVer != null) {
            latestSemVer > currentSemVer
        } else {
            !isSameVersion(latestVersion, currentVersion)
        }
    }

    /**
     * The release to offer as the latest one. Drafts are never offered. A release counts as stable only when GitHub
     * does not mark it as a pre-release and its version has no pre-release part (such as `-beta.1`); pre-releases are
     * offered only when there is no stable release. [AppUpdateUseCase][dev.akumaki.strumma.updates.AppUpdateUseCase]
     * and [newerStableReleaseCount] judge releases the same way, so every update prompt names the same version.
     */
    internal fun findLatestRelease(releases: List<ReleaseInfo>): ReleaseInfo? {
        val published = releases.filterNot { it.isDraft }
        if (published.isEmpty()) return null
        val parsed =
            published.mapNotNull { release ->
                parseReleaseSemVerOrNull(release)?.let { version -> version to release }
            }

        if (parsed.isEmpty()) return published.firstOrNull()

        val stable = parsed.filter { (version, release) -> version.preRelease.isEmpty() && !release.isPrerelease }
        val candidates = stable.ifEmpty { parsed }
        return candidates.maxWithOrNull(compareBy({ it.first }, { it.second.publishedAt }))?.second
    }

    internal fun newerStableReleaseCount(releases: List<ReleaseInfo>, currentVersion: String): Int {
        val current = parseSemVerOrNull(currentVersion) ?: return 0
        return releases.asSequence()
            .filter { !it.isDraft && !it.isPrerelease && it.publishedAt.isNotBlank() }
            .mapNotNull(::parseReleaseSemVerOrNull)
            .filter { it.preRelease.isEmpty() && it > current }
            .distinct()
            .count()
    }

    private fun preferredReleaseVersionNameOrNull(release: ReleaseInfo): String? =
        parseReleaseSemVerOrNull(release)?.normalizedName()

    internal fun getReleaseVersionName(release: ReleaseInfo): String =
        preferredReleaseVersionNameOrNull(release) ?: release.name.ifBlank { release.tagName }

    private fun parseReleasesJson(
        json: String,
        expectedArtifactName: String,
    ): List<ReleaseInfo> {
        val jsonArray = JSONArray(json)
        val releases = ArrayList<ReleaseInfo>(jsonArray.length())
        for (i in 0 until jsonArray.length()) {
            releases.add(parseReleaseJson(jsonArray.getJSONObject(i), expectedArtifactName))
        }
        return releases
    }

    private fun parseReleaseJson(item: JSONObject, expectedArtifactName: String): ReleaseInfo {
        val assets = item.optJSONArray("assets")
        val asset =
            assets?.let { releaseAssets ->
                (0 until releaseAssets.length())
                    .asSequence()
                    .mapNotNull(releaseAssets::optJSONObject)
                    .firstOrNull { asset -> asset.optString("name") == expectedArtifactName }
            }
        val assetDownloadUrl = asset?.optString("browser_download_url")?.takeIf { it.isNotBlank() }
        val downloadUrl = item.optString("download_url").takeIf { !item.isNull("download_url") && it.isNotBlank() }
            ?: assetDownloadUrl
        return ReleaseInfo(
            tagName = item.optString("tag_name", ""),
            name = item.optString("name", ""),
            body = if (item.isNull("body")) null else item.optString("body"),
            publishedAt = item.optString("published_at", ""),
            htmlUrl = item.optString("html_url", ""),
            downloadUrl = downloadUrl,
            downloadSizeBytes = asset?.optLong("size")?.takeIf { it > 0 && downloadUrl == assetDownloadUrl },
            isDraft = item.optBoolean("draft", false),
            isPrerelease = item.optBoolean("prerelease", false),
        )
    }

    internal fun getReleasePageUrl(version: String? = null): String {
        if (version == null) return stableReleaseBaseUrl
        val versionName = parseSemVerOrNull(version)?.normalizedName() ?: version.trim().removePrefix("v")
        return "$stableReleaseBaseUrl/tag/${Uri.encode("v$versionName")}"
    }

    internal suspend fun getReleaseForVersion(version: String): Result<ReleaseInfo?> =
        runCatchingCancellable {
            getCachedReleases().firstOrNull { isSameVersion(getReleaseVersionName(it), version) }?.let {
                return@runCatchingCancellable it
            }
            val versionName = parseSemVerOrNull(version)?.normalizedName() ?: version.trim().removePrefix("v")
            for (tag in listOf("v$versionName", versionName)) {
                val response = client.get("https://api.github.com/repos/$releaseOwner/$releaseRepo/releases/tags/${Uri.encode(tag)}") {
                    headers {
                        append("Accept", "application/vnd.github+json")
                        append("User-Agent", "Strumma")
                    }
                    timeout { requestTimeoutMillis = 10_000 }
                }
                val body = response.bodyAsText()
                if (response.status == HttpStatusCode.NotFound) continue
                check(response.status.value in 200..299) { "Failed to fetch release: HTTP ${response.status.value}" }
                val release = parseReleaseJson(JSONObject(body), stableReleaseArtifactName())
                check(isSameVersion(getReleaseVersionName(release), version)) { "Release does not match installed version" }
                return@runCatchingCancellable release
            }
            null
        }

    private fun getTopReleaseFingerprint(releases: List<ReleaseInfo>): String {
        val latest = findLatestRelease(releases) ?: return ""
        return listOf(
            latest.tagName,
            latest.name,
            latest.publishedAt,
            latest.body.orEmpty(),
            latest.htmlUrl,
        ).joinToString("||")
    }

    private suspend fun fetchReleasesNetwork(
        perPage: Int,
        cachedEtag: String?,
    ): ReleasesNetworkResult {
        val response: HttpResponse =
            client.get("https://api.github.com/repos/$releaseOwner/$releaseRepo/releases?per_page=$perPage") {
                timeout { requestTimeoutMillis = 10_000 }
                headers {
                    append("Accept", "application/vnd.github+json")
                    append("User-Agent", "Strumma")
                    if (!cachedEtag.isNullOrBlank()) {
                        append("If-None-Match", cachedEtag)
                    }
                }
            }
        val etag = response.headers["ETag"]
        return when (response.status) {
            HttpStatusCode.NotModified -> {
                ReleasesNetworkResult(
                    status = response.status,
                    body = null,
                    etag = cachedEtag ?: etag,
                )
            }

            else -> {
                ReleasesNetworkResult(
                    status = response.status,
                    body = response.bodyAsText(),
                    etag = etag,
                )
            }
        }
    }

    suspend fun getCachedReleases(): List<ReleaseInfo> {
        if (!isUpdaterDistribution) {
            return emptyList()
        }

        val cachedJson = App.instance.dataStore.getAsync(GitHubReleasesJsonKey)
        return cachedJson
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { parseReleasesJson(it, stableReleaseArtifactName()) }.getOrNull() }
            ?: emptyList()
    }

    suspend fun getLatestVersionName(): Result<String> = getLatestReleaseInfo().map(::getReleaseVersionName)

    suspend fun getLatestReleaseNotes(): Result<String?> = getLatestReleaseInfo().map { it.body }

    suspend fun getLatestReleaseInfo(forceRefresh: Boolean = false): Result<ReleaseInfo> =
        runCatchingCancellable {
            if (!isUpdaterDistribution) {
                throw IllegalStateException("Updater is not available for this distribution")
            }

            val releases = getAllReleases(forceRefresh = forceRefresh).getOrThrow()
            val latest =
                findLatestRelease(releases)
                    ?: throw IllegalStateException("No releases found")
            lastCheckTime = System.currentTimeMillis()
            latestReleaseTag = latest.tagName
            latestReleaseDownloadUrl = latest.downloadUrl
            latest
        }

    suspend fun getCommitHistory(count: Int = 20): Result<List<GitCommit>> =
        runCatchingCancellable {
            val repository = sourceRepository
            if (!isUpdaterDistribution || repository == null) {
                return@runCatchingCancellable emptyList()
            }

            val response =
                client
                    .get(repository.recentCommitsApiUrl(count))
                    .bodyAsText()
            val jsonArray = JSONArray(response)
            val commits = mutableListOf<GitCommit>()
            for (i in 0 until jsonArray.length()) {
                val commitObj = jsonArray.getJSONObject(i)
                val commit = commitObj.getJSONObject("commit")
                val authorObj = commit.optJSONObject("author")
                val githubAuthorObj = commitObj.optJSONObject("author")
                commits.add(
                    GitCommit(
                        sha = commitObj.optString("sha", "").take(7),
                        message = commit.optString("message", "").lines().firstOrNull() ?: "",
                        author = authorObj?.optString("name", "Unknown") ?: "Unknown",
                        date = authorObj?.optString("date", "") ?: "",
                        url = commitObj.optString("html_url", ""),
                        authorAvatarUrl = githubAuthorObj?.optString("avatar_url")?.takeIf { it.isNotBlank() },
                    ),
                )
            }
            commits
        }

    fun getLatestDownloadUrl(): String {
        if (!isUpdaterDistribution) {
            return ""
        }

        if (!canDownloadUpdatesDirectly) {
            return "$stableReleaseBaseUrl/latest"
        }

        val artifactName = stableReleaseArtifactName()
        latestReleaseDownloadUrl?.let { return it }
        val tag = latestReleaseTag
        if (tag != null) {
            return "$stableReleaseBaseUrl/download/$tag/$artifactName"
        }
        return "$stableReleaseBaseUrl/latest/download/$artifactName"
    }

    internal fun getReleaseDownloadUrl(release: ReleaseInfo): String =
        if (canDownloadUpdatesDirectly) {
            release.downloadUrl
                ?: "$stableReleaseBaseUrl/download/${Uri.encode(release.tagName)}/${stableReleaseArtifactName()}"
        } else {
            release.htmlUrl.takeIf { it.startsWith("$stableReleaseBaseUrl/tag/") }
                ?: getReleasePageUrl(getReleaseVersionName(release))
        }

    suspend fun getAllReleases(
        perPage: Int = 30,
        forceRefresh: Boolean = false,
    ): Result<List<ReleaseInfo>> {
        if (!isUpdaterDistribution) {
            return Result.success(emptyList())
        }

        return runCatchingCancellable {
            val now = System.currentTimeMillis()
            val cachedJson = App.instance.dataStore.getAsync(GitHubReleasesJsonKey)
            val cachedEtag = App.instance.dataStore.getAsync(GitHubReleasesEtagKey)
            val lastCheckedAt = App.instance.dataStore.getAsync(GitHubReleasesLastCheckedAtKey, 0L)
            val cachedFingerprint = App.instance.dataStore.getAsync(GitHubReleasesFingerprintKey)

            val cachedReleases =
                cachedJson
                    ?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { parseReleasesJson(it, stableReleaseArtifactName()) }.getOrNull() }

            val shouldCheckNetwork =
                forceRefresh || cachedJson.isNullOrBlank() || (now - lastCheckedAt) >= ReleaseCacheCheckIntervalMs

            if (!shouldCheckNetwork) {
                lastCheckTime = now
                return@runCatchingCancellable cachedReleases ?: emptyList()
            }

            val networkResult =
                try {
                    fetchReleasesNetwork(
                        perPage = perPage,
                        cachedEtag = cachedEtag,
                    )
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    if (forceRefresh) throw error
                    null
                }

            if (networkResult == null) {
                val fallback = cachedReleases
                if (fallback != null) {
                    lastCheckTime = now
                    return@runCatchingCancellable fallback
                }
                throw IllegalStateException("Failed to fetch releases")
            }

            when {
                networkResult.status == HttpStatusCode.NotModified -> {
                    App.instance.dataStore.edit { settings ->
                        settings[GitHubReleasesLastCheckedAtKey] = now
                        networkResult.etag?.let { settings[GitHubReleasesEtagKey] = it }
                    }
                    val fallback = cachedReleases
                    if (fallback != null) {
                        lastCheckTime = now
                        return@runCatchingCancellable fallback
                    }
                    throw IllegalStateException("Release cache is empty")
                }

                networkResult.status.value in 200..299 && !networkResult.body.isNullOrBlank() -> {
                    val networkBody = networkResult.body
                    val releases = parseReleasesJson(networkBody, stableReleaseArtifactName())
                    val newFingerprint = getTopReleaseFingerprint(releases)
                    val hasPayloadChanged = cachedJson != networkBody
                    val hasTopReleaseChanged = cachedFingerprint != newFingerprint

                    App.instance.dataStore.edit { settings ->
                        settings[GitHubReleasesLastCheckedAtKey] = now
                        networkResult.etag?.let { settings[GitHubReleasesEtagKey] = it }
                        if (hasPayloadChanged || hasTopReleaseChanged || cachedJson.isNullOrBlank()) {
                            settings[GitHubReleasesJsonKey] = networkBody
                            settings[GitHubReleasesFingerprintKey] = newFingerprint
                        }
                    }
                    lastCheckTime = now
                    releases
                }

                else -> {
                    check(!forceRefresh) { "Failed to fetch releases: HTTP ${networkResult.status.value}" }
                    val fallback = cachedReleases
                    if (fallback != null) {
                        lastCheckTime = now
                        fallback
                    } else {
                        throw IllegalStateException("Failed to fetch releases: HTTP ${networkResult.status.value}")
                    }
                }
            }
        }
    }

    private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            Result.failure(error)
        }
}
