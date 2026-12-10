package dev.neuefolge.burningseriesvibe.network

import dev.neuefolge.burningseriesvibe.model.SubtitleTrack
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class OpenSubtitles(
    private val client: HttpClient,
    private val apiKey: String,
    private val userAgent: String
) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private var token: String? = null
    private var baseUrl = BASE_URL

    /** Throws on network errors, returns false on wrong credentials. */
    suspend fun login(username: String, password: String): Boolean {
        val text = client.post("$BASE_URL/login") {
            header("Api-Key", apiKey)
            header("User-Agent", userAgent)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(LoginRequest(username, password)))
        }.bodyAsText()

        val response = suspendCatching { json.decodeFromString<LoginResponse>(text) }.getOrNull()
        token = response?.token?.ifBlank { null }
        baseUrl = response?.baseUrl?.ifBlank { null }?.let { "https://$it/api/v1" } ?: BASE_URL
        return token != null
    }

    /**
     * Searches by TMDB series id when given (exact), otherwise by title.
     * Per language the most downloaded, non machine translated subtitle wins.
     */
    suspend fun search(query: String, season: Int?, episode: Int?, tmdbId: Int? = null): List<SubtitleTrack> {
        val byId = tmdbId?.let { request(season, episode) { parameter("parent_tmdb_id", it) } }.orEmpty()
        val results = byId.ifEmpty { request(season, episode) { parameter("query", query) } }

        return results.sortedWith(
            compareBy<SearchResult> { it.attributes.aiTranslated || it.attributes.machineTranslated }
                .thenByDescending { it.attributes.downloadCount }
        ).mapNotNull { item ->
            val fileId = item.attributes.files.firstOrNull()?.fileId ?: return@mapNotNull null
            SubtitleTrack(
                language = item.attributes.language,
                fileId = fileId,
                release = item.attributes.release
            )
        }.distinctBy { it.language }
    }

    private suspend fun request(
        season: Int?,
        episode: Int?,
        filter: io.ktor.client.request.HttpRequestBuilder.() -> Unit
    ): List<SearchResult> {
        val text = client.get("$baseUrl/subtitles") {
            header("Api-Key", apiKey)
            header("User-Agent", userAgent)
            filter()
            parameter("type", "episode")
            season?.let { parameter("season_number", it) }
            episode?.let { parameter("episode_number", it) }
        }.bodyAsText()

        return suspendCatching { json.decodeFromString<SearchResponse>(text).data }.getOrNull().orEmpty()
    }

    /** Plain download of a (WebVTT) file, e.g. to shift its timing. */
    suspend fun fetch(url: String): String? = suspendCatching { client.get(url).bodyAsText() }.getOrNull()

    /** Returns null without a valid login token, call [login] first. */
    suspend fun download(fileId: Int): String? {
        val bearer = token ?: return null
        val response = client.post("$baseUrl/download") {
            header("Api-Key", apiKey)
            header("Authorization", "Bearer $bearer")
            header("User-Agent", userAgent)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(DownloadRequest(fileId, "webvtt")))
        }
        if (response.status == HttpStatusCode.Unauthorized) {
            token = null
        }

        return suspendCatching { json.decodeFromString<DownloadResponse>(response.bodyAsText()).link }.getOrNull()
    }

    @Serializable
    private data class SearchResponse(
        @SerialName("data") val data: List<SearchResult> = emptyList()
    )

    @Serializable
    private data class SearchResult(
        @SerialName("attributes") val attributes: SearchAttributes
    )

    @Serializable
    private data class SearchAttributes(
        @SerialName("language") val language: String,
        @SerialName("release") val release: String = "",
        @SerialName("download_count") val downloadCount: Int = 0,
        @SerialName("ai_translated") val aiTranslated: Boolean = false,
        @SerialName("machine_translated") val machineTranslated: Boolean = false,
        @SerialName("files") val files: List<SearchFile> = emptyList()
    )

    @Serializable
    private data class SearchFile(
        @SerialName("file_id") val fileId: Int
    )

    @Serializable
    private data class LoginRequest(
        @SerialName("username") val username: String,
        @SerialName("password") val password: String
    )

    @Serializable
    private data class LoginResponse(
        @SerialName("token") val token: String? = null,
        @SerialName("base_url") val baseUrl: String? = null
    )

    @Serializable
    private data class DownloadRequest(
        @SerialName("file_id") val fileId: Int,
        @SerialName("sub_format") val subFormat: String
    )

    @Serializable
    private data class DownloadResponse(
        @SerialName("link") val link: String? = null
    )

    companion object {
        private const val BASE_URL = "https://api.opensubtitles.com/api/v1"

        private val timestamp = Regex("""(?:(\d+):)?(\d{2}):(\d{2})\.(\d{3})""")

        /** Shifts all cue timings of a WebVTT file by [offsetMs] (positive = later). */
        fun shiftVtt(vtt: String, offsetMs: Long): String = vtt.lineSequence().joinToString("\n") { line ->
            if ("-->" !in line) {
                line
            } else {
                timestamp.replace(line) { m ->
                    val h = m.groupValues[1].ifEmpty { "0" }.toLong()
                    val total = (h * 3_600_000 + m.groupValues[2].toLong() * 60_000 +
                            m.groupValues[3].toLong() * 1_000 + m.groupValues[4].toLong() + offsetMs).coerceAtLeast(0)
                    "${(total / 3_600_000).toString().padStart(2, '0')}:" +
                            "${(total / 60_000 % 60).toString().padStart(2, '0')}:" +
                            "${(total / 1_000 % 60).toString().padStart(2, '0')}." +
                            (total % 1_000).toString().padStart(3, '0')
                }
            }
        }
    }
}
