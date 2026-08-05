package dev.datlag.burningseries.network

import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.model.TmdbPage
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json

data object TMDB {

    private const val BASE_URL = "https://api.themoviedb.org/3"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private suspend fun page(client: HttpClient, apiKey: String, path: String): List<TmdbMovie> {
        val text = client.get("$BASE_URL$path") {
            parameter("api_key", apiKey)
            parameter("language", "de-DE")
        }.bodyAsText()
        return json.decodeFromString<TmdbPage>(text).results
    }

    suspend fun trending(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/trending/movie/week")

    suspend fun topRated(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/movie/top_rated")

    suspend fun popular(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/movie/popular")

    suspend fun trendingSeries(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/trending/tv/week")

    suspend fun topRatedSeries(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/tv/top_rated")

    suspend fun popularSeries(client: HttpClient, apiKey: String): List<TmdbMovie> =
        page(client, apiKey, "/tv/popular")

    suspend fun searchMovies(client: HttpClient, apiKey: String, query: String): List<TmdbMovie> {
        val text = client.get("$BASE_URL/search/movie") {
            parameter("api_key", apiKey)
            parameter("language", "de-DE")
            parameter("query", query)
        }.bodyAsText()
        return json.decodeFromString<TmdbPage>(text).results
    }
}
