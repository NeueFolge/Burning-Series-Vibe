package dev.datlag.burningseries.network

import com.fleeksoft.ksoup.Ksoup
import dev.datlag.burningseries.model.Movie
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText

internal data object Kinoger : MovieScraper {

    override val source = "kinoger"
    private const val BASE_URL = "https://kinoger.com"

    private val embedUrlRegex = Regex("""'(https?://[^']+)'""")

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val text = suspendCatching {
            client.get("$BASE_URL/") {
                parameter("do", "search")
                parameter("subaction", "search")
                parameter("titleonly", "3")
                parameter("story", query)
                header("User-Agent", BROWSER_UA)
            }.bodyAsText()
        }.getOrNull() ?: return emptyList()

        val doc = Ksoup.parse(html = text, baseUri = BASE_URL)
        return doc.select("div.titlecontrol div.title a[href*='/stream/']").mapNotNull { anchor ->
            val title = anchor.text().ifBlank { null } ?: return@mapNotNull null
            val href = anchor.absUrl("href").ifBlank { anchor.attr("href").ifBlank { null } }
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
        val matchingScripts = doc.select(".ignore-select script, #container-video script")
            .filter { it.html().let { s -> s.contains("ollhd") || s.contains("https://") } }
            .ifEmpty {
                doc.select("script").filter { it.html().contains("ollhd.show") }
            }

        if (matchingScripts.isEmpty()) return emptyList()

        return matchingScripts
            .flatMap { embedUrlRegex.findAll(it.html()).map { m -> m.groupValues[1] } }
            .filter { it.isNotBlank() }
            .distinct()
    }
}
