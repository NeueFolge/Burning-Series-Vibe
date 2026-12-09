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

    suspend fun search(query: String, season: Int?, episode: Int?): List<SubtitleTrack> {
        val text = client.get("$BASE_URL/subtitles") {
            header("Api-Key", apiKey)
            header("User-Agent", userAgent)
            parameter("query", query)
            season?.let { parameter("season_number", it) }
            episode?.let { parameter("episode_number", it) }
        }.bodyAsText()

        return json.decodeFromString<SearchResponse>(text).data.mapNotNull { item ->
            val fileId = item.attributes.files.firstOrNull()?.fileId ?: return@mapNotNull null
            SubtitleTrack(
                language = item.attributes.language,
                fileId = fileId,
                release = item.attributes.release
            )
        }.distinctBy { it.language }
    }

    suspend fun download(fileId: Int): String? {
        val text = client.post("$BASE_URL/download") {
            header("Api-Key", apiKey)
            header("User-Agent", userAgent)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(DownloadRequest(fileId, "vtt")))
        }.bodyAsText()

        return suspendCatching { json.decodeFromString<DownloadResponse>(text).link }.getOrNull()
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
        @SerialName("files") val files: List<SearchFile> = emptyList()
    )

    @Serializable
    private data class SearchFile(
        @SerialName("file_id") val fileId: Int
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
    }
}
