package dev.neuefolge.burningseriesvibe.network

import dev.neuefolge.burningseriesvibe.model.TmdbEpisodeStill
import dev.neuefolge.burningseriesvibe.model.TmdbGenreList
import dev.neuefolge.burningseriesvibe.model.TmdbTvDetails
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.model.TmdbPage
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

    suspend fun searchSeries(client: HttpClient, apiKey: String, query: String, language: String = "de-DE"): List<TmdbMovie> {
        val text = client.get("$BASE_URL/search/tv") {
            parameter("api_key", apiKey)
            parameter("language", language)
            parameter("query", query)
        }.bodyAsText()
        return json.decodeFromString<TmdbPage>(text).results
    }

    suspend fun tvDetails(client: HttpClient, apiKey: String, id: Int, language: String = "de-DE"): TmdbMovie {
        val text = client.get("$BASE_URL/tv/$id") {
            parameter("api_key", apiKey)
            parameter("language", language)
        }.bodyAsText()
        return json.decodeFromString<TmdbTvDetails>(text).toTmdbMovie()
    }

    suspend fun movieGenres(client: HttpClient, apiKey: String, language: String = "de-DE"): Map<Int, String> {
        val text = client.get("$BASE_URL/genre/movie/list") {
            parameter("api_key", apiKey)
            parameter("language", language)
        }.bodyAsText()
        return json.decodeFromString<TmdbGenreList>(text).genres.associate { it.id to it.name }
    }

    // ponytail: plain MutableMap, not thread-safe under concurrent series-detail screens; upgrade to Mutex-guarded map only if that's ever observed
    private val tvIdCache = mutableMapOf<String, Int?>()

    suspend fun resolveTvId(client: HttpClient, apiKey: String, title: String, language: String = "de-DE"): Int? {
        val key = "$title|$language"
        if (tvIdCache.containsKey(key)) {
            return tvIdCache[key]
        }
        val id = searchSeries(client, apiKey, title, language).firstOrNull()?.id
        tvIdCache[key] = id
        return id
    }

    suspend fun tvEpisodeStill(client: HttpClient, apiKey: String, tvId: Int, season: Int, episode: Int, language: String = "de-DE"): String? {
        val text = client.get("$BASE_URL/tv/$tvId/season/$season/episode/$episode") {
            parameter("api_key", apiKey)
            parameter("language", language)
        }.bodyAsText()
        return json.decodeFromString<TmdbEpisodeStill>(text).stillUrl
    }
}
