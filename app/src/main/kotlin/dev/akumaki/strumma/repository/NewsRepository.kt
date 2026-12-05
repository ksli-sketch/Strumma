/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.akumaki.strumma.repository

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import dev.akumaki.strumma.models.NewsItem
import dev.akumaki.strumma.utils.ServiceConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the News feed from the server named by the `NEWS_BASE_URL` build setting.
 * The server serves `metadata.json` (a list of [NewsItem]) and `content/<id>` (the body of one item).
 * Without that setting the feed is empty and no request is made.
 */
@Singleton
class NewsRepository
    @Inject
    constructor() {
        private val client =
            HttpClient(OkHttp) {
                engine {
                    config {
                        connectTimeout(15, TimeUnit.SECONDS)
                        readTimeout(15, TimeUnit.SECONDS)
                        writeTimeout(15, TimeUnit.SECONDS)
                        retryOnConnectionFailure(false)
                    }
                }
            }

        private val json =
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

        @Volatile private var metadataCache: List<NewsItem>? = null

        suspend fun fetchNews(): List<NewsItem> {
            val baseUrl = ServiceConfig.newsBaseUrl ?: return emptyList()
            val response = getUncached(metadataUrl(baseUrl))
            val items =
                json
                    .decodeFromString<List<NewsItem>>(response.bodyAsText())
                    .filter { isValidNewsId(it.id) }
            metadataCache = items
            return items
        }

        suspend fun fetchNewsContent(id: String): String {
            val baseUrl = ServiceConfig.newsBaseUrl ?: throw IOException("News is not configured in this build")
            val url = contentUrlOrNull(baseUrl, id) ?: throw IllegalArgumentException("Invalid news id")
            return getUncached(url).bodyAsText()
        }

        fun getCachedItem(id: String): NewsItem? = metadataCache?.find { it.id == id }

        private suspend fun getUncached(url: String): HttpResponse {
            val response =
                client.get(url) {
                    headers {
                        append(HttpHeaders.CacheControl, "no-cache, no-store, must-revalidate")
                        append(HttpHeaders.Pragma, "no-cache")
                        append(HttpHeaders.Expires, "0")
                    }
                }
            if (!response.status.isSuccess()) {
                throw IOException("News server returned HTTP ${response.status.value}")
            }
            return response
        }

        internal companion object {
            private val NewsIdPattern = Regex("^[A-Za-z0-9._-]{1,128}$")

            fun isValidNewsId(id: String): Boolean = NewsIdPattern.matches(id) && id != "." && id != ".."

            fun metadataUrl(baseUrl: String): String = "$baseUrl/metadata.json"

            fun contentUrlOrNull(
                baseUrl: String,
                id: String,
            ): String? = if (isValidNewsId(id)) "$baseUrl/content/$id" else null
        }
    }
