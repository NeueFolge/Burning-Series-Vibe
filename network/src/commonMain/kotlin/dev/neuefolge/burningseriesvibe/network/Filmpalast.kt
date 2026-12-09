package dev.neuefolge.burningseriesvibe.network

import com.fleeksoft.ksoup.Ksoup
import dev.neuefolge.burningseriesvibe.model.Movie
import dev.neuefolge.burningseriesvibe.network.common.parseGet
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.http.encodeURLPathPart

internal data object Filmpalast : MovieScraper {

    override val source = "filmpalast"
    private const val BASE_URL = "https://filmpalast.to"

    override fun browseUrl(query: String): String = "$BASE_URL/search/title/${query.encodeURLPathPart()}"

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val url = browseUrl(query)
        val doc = suspendCatching {
            Ksoup.parseGet(url, client) {
                header("User-Agent", BROWSER_UA)
            }
        }.getOrNull() ?: return emptyList()

        return doc.select("article.liste").mapNotNull { article ->
            val titleAnchor = article.selectFirst("h2 > a") ?: return@mapNotNull null
            val title = titleAnchor.text().ifBlank { null } ?: return@mapNotNull null
            val href = article.selectFirst("a[href]")?.absUrl("href")?.ifBlank { null }
                ?: return@mapNotNull null
            Movie(id = href, title = title, source = source)
        }
    }

    override suspend fun streams(client: HttpClient, movieId: String): List<String> {
        val doc = suspendCatching {
            Ksoup.parseGet(movieId, client) {
                header("User-Agent", BROWSER_UA)
                header("Referer", BASE_URL)
            }
        }.getOrNull() ?: return emptyList()

        val dataPlayerUrls = doc.select("a.button.rb.iconPlay[data-player-url]")
            .mapNotNull { it.attr("data-player-url").ifBlank { null } }
        val hrefUrls = doc.select("a.button.rb.iconPlay[href]:not([href='#'])")
            .mapNotNull { it.absUrl("href").takeIf { u -> u.isNotBlank() && !u.endsWith("#") } }
        return (dataPlayerUrls + hrefUrls).distinct()
    }
}
