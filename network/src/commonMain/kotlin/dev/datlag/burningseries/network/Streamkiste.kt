package dev.datlag.burningseries.network

import dev.datlag.burningseries.model.Movie
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal data object Streamkiste : MovieScraper {

    override val source = "streamkiste"
    private const val BASE_URL = "https://streamkiste.sx"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val text = client.get("$BASE_URL/data/browse") {
            parameter("lang", "all")
            parameter("keyword", query)
            parameter("type", "movies")
        }.bodyAsText()
        return json.decodeFromString<BrowseResponse>(text).movies
    }

    override suspend fun streams(client: HttpClient, movieId: String): List<String> {
        val text = client.get("$BASE_URL/data/watch") {
            parameter("_id", movieId)
        }.bodyAsText()
        val watchData = json.decodeFromString<WatchResponse>(text)
        val movieStreams = watchData.streams.filter { it.episode == null && it.stream.isNotBlank() }
        return movieStreams.ifEmpty {
            watchData.streams.filter { it.stream.isNotBlank() }
        }.map { it.stream }
    }

    @Serializable
    private data class BrowseResponse(
        @SerialName("movies") val movies: List<Movie> = emptyList()
    )

    @Serializable
    private data class WatchResponse(
        @SerialName("streams") val streams: List<WatchStream> = emptyList()
    )

    @Serializable
    private data class WatchStream(
        @SerialName("stream") val stream: String = "",
        @SerialName("e") val episode: String? = null,
        @SerialName("deleted") val deleted: String? = null
    )
}
