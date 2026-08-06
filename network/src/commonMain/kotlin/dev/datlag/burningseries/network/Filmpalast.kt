package dev.datlag.burningseries.network

import com.fleeksoft.ksoup.Ksoup
import dev.datlag.burningseries.model.Movie
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText

internal data object Filmpalast : MovieScraper {

    override val source = "filmpalast"
    private const val BASE_URL = "https://filmpalast.to"

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val url = "$BASE_URL/search/title/$query"
        val text = suspendCatching {
            client.get(url) {
                header("User-Agent", BROWSER_UA)
            }.bodyAsText()
        }.getOrNull() ?: return emptyList()

        val doc = Ksoup.parse(html = text, baseUri = url)
        return doc.select("article.liste").mapNotNull { article ->
            val titleAnchor = article.selectFirst("h2 > a") ?: return@mapNotNull null
            val title = titleAnchor.text().ifBlank { null } ?: return@mapNotNull null
            val href = article.selectFirst("a[href]")?.absUrl("href")?.ifBlank { null }
                ?: return@mapNotNull null
            Movie(id = href, title = title, source = source)
        }
    }

    override suspend fun streams(client: HttpClient, movieId: String): List<String> {
        val text = suspendCatching {
            client.get(movieId) {
                header("User-Agent", BROWSER_UA)
                header("Referer", BASE_URL)
            }.bodyAsText()
        }.getOrNull() ?: return emptyList()

        val doc = Ksoup.parse(html = text, baseUri = movieId)
        val dataPlayerUrls = doc.select("a.button.rb.iconPlay[data-player-url]")
            .mapNotNull { it.attr("data-player-url").ifBlank { null } }
        val hrefUrls = doc.select("a.button.rb.iconPlay[href]:not([href='#'])")
            .mapNotNull { it.absUrl("href").takeIf { u -> u.isNotBlank() && !u.endsWith("#") } }
        return (dataPlayerUrls + hrefUrls).distinct()
    }
}
