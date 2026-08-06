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

    private suspend fun page(client: HttpClient, apiKey: String, path: String, language: String = "de-DE"): List<TmdbMovie> {
        val text = client.get("$BASE_URL$path") {
            parameter("api_key", apiKey)
            parameter("language", language)
        }.bodyAsText()
        return json.decodeFromString<TmdbPage>(text).results
    }

    suspend fun trending(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/trending/movie/week", language)

    suspend fun topRated(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/movie/top_rated", language)

    suspend fun popular(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/movie/popular", language)

    suspend fun trendingSeries(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/trending/tv/week", language)

    suspend fun topRatedSeries(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/tv/top_rated", language)

    suspend fun popularSeries(client: HttpClient, apiKey: String, language: String = "de-DE"): List<TmdbMovie> =
        page(client, apiKey, "/tv/popular", language)

    suspend fun searchMovies(client: HttpClient, apiKey: String, query: String, language: String = "de-DE"): List<TmdbMovie> {
        val text = client.get("$BASE_URL/search/movie") {
            parameter("api_key", apiKey)
            parameter("language", language)
            parameter("query", query)
        }.bodyAsText()
        return json.decodeFromString<TmdbPage>(text).results
    }
}
