package dev.neuefolge.burningseriesvibe.network

import dev.neuefolge.burningseriesvibe.model.Movie
import io.ktor.client.HttpClient

internal interface MovieSite {
    val source: String
    fun browseUrl(query: String): String
}

internal interface MovieScraper : MovieSite {
    suspend fun search(client: HttpClient, query: String): List<Movie>
    suspend fun streams(client: HttpClient, movieId: String): List<String>
}

internal val ALL_MOVIE_SITES: List<MovieSite> = listOf(
    Streamkiste,
    Kinoger,
    Filmpalast,
    YesMovies,
)

internal val ALL_MOVIE_SCRAPERS: List<MovieScraper> = listOf(
    Kinoger,
    Filmpalast,
    YesMovies,
)

internal const val BROWSER_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
