package dev.neuefolge.burningseriesvibe.network

import com.fleeksoft.ksoup.Ksoup
import dev.neuefolge.burningseriesvibe.model.Movie
import dev.neuefolge.burningseriesvibe.network.common.parseGet
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.encodeURLParameter

internal data object Kinoger : MovieScraper {

    override val source = "kinoger"
    private const val BASE_URL = "https://kinoger.beer"

    private val embedUrlRegex = Regex("""'(https?://[^']+)'""")

    override fun browseUrl(query: String): String =
        "$BASE_URL/?do=search&subaction=search&titleonly=3&story=${query.encodeURLParameter()}"

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val doc = suspendCatching {
            Ksoup.parseGet("$BASE_URL/", client) {
                parameter("do", "search")
                parameter("subaction", "search")
                parameter("titleonly", "3")
                parameter("story", query)
                header("User-Agent", BROWSER_UA)
            }
        }.getOrNull() ?: return emptyList()

        return doc.select("div.titlecontrol div.title a[href]").mapNotNull { anchor ->
            val title = anchor.text().ifBlank { null } ?: return@mapNotNull null
            val href = anchor.absUrl("href").ifBlank { anchor.attr("href").ifBlank { null } }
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

        val mirrors = doc.select(".player-mirrors span[data-link]")
            .map { it.attr("data-link") }
            .filter { it.startsWith("https://") && !it.contains("youtube.com") }

        val matchingScripts = doc.select(".ignore-select script, #container-video script")
            .filter { it.html().let { s -> s.contains("ollhd") || s.contains("https://") } }
            .ifEmpty {
                doc.select("script").filter { it.html().contains("ollhd.show") }
            }

        val scriptUrls = matchingScripts
            .flatMap { embedUrlRegex.findAll(it.html()).map { m -> m.groupValues[1] } }

        return (mirrors + scriptUrls).filter { it.isNotBlank() }.distinct()
    }
}
