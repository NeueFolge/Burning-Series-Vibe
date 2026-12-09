package dev.neuefolge.burningseriesvibe.network

import com.fleeksoft.ksoup.Ksoup
import dev.neuefolge.burningseriesvibe.model.Movie
import dev.neuefolge.burningseriesvibe.network.common.parseGet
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal data object YesMovies : MovieScraper {

    override val source = "yesmovies"
    private const val BASE_URL = "https://ww2.yesmovies.ag"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override fun browseUrl(query: String): String = BASE_URL

    override suspend fun search(client: HttpClient, query: String): List<Movie> {
        val text = suspendCatching {
            client.get("$BASE_URL/searching") {
                parameter("q", query)
                parameter("limit", "20")
                parameter("offset", "0")
                header("User-Agent", BROWSER_UA)
            }.bodyAsText()
        }.getOrNull() ?: return emptyList()

        val response = suspendCatching {
            json.decodeFromString<SearchResponse>(text)
        }.getOrNull() ?: return emptyList()

        return response.data
            .filter { it.type == "m" }
            .map { result ->
                Movie(
                    id = result.slug,
                    title = result.title,
                    _year = result.year?.toString(),
                    source = source
                )
            }
    }

    override suspend fun streams(client: HttpClient, movieId: String): List<String> {
        val numericId = movieId.substringAfterLast("-").toLongOrNull() ?: return emptyList()
        val url = "$BASE_URL/movie/$movieId.html"

        val doc = suspendCatching {
            Ksoup.parseGet(url, client) {
                header("User-Agent", BROWSER_UA)
            }
        }.getOrNull() ?: return emptyList()

        val servers = doc.select("ul#servers-list > li.server-item.embed")

        val embedUrls = coroutineScope {
            servers.mapIndexed { serverIndex, server ->
                async {
                    val serverId = server.attr("data-id").ifBlank { null } ?: return@async emptyList()
                    val episodes = doc.select("ul#episodes-sv-$serverId > li.ep-item")
                    val serverNum = episodes.firstOrNull()?.attr("data-server")?.ifBlank { null }
                        ?: (serverIndex + 1).toString()

                    episodes.mapNotNull { episode ->
                        val epId = episode.attr("data-id").ifBlank { null } ?: return@mapNotNull null
                        suspendCatching {
                            val resp = client.post("$BASE_URL/datas") {
                                contentType(ContentType.Application.Json)
                                setBody("""{"m":{"id":$numericId},"e":"$epId","s":"$serverNum"}""")
                                header("User-Agent", BROWSER_UA)
                                header("X-Requested-With", "XMLHttpRequest")
                                header("Referer", url)
                            }.bodyAsText()
                            val embedResp = json.decodeFromString<EmbedResponse>(resp)
                            if (embedResp.url.isNotBlank()) "https://ployan.me/watch?v=${embedResp.url}" else null
                        }.getOrNull()
                    }
                }
            }.awaitAll()
        }.flatten().filterNotNull()

        return embedUrls
    }

    @Serializable
    private data class SearchResponse(
        @SerialName("data") val data: List<SearchResult> = emptyList()
    )

    @Serializable
    private data class SearchResult(
        @SerialName("t") val title: String = "",
        @SerialName("s") val slug: String = "",
        @SerialName("d") val type: String = "",
        @SerialName("y") val year: Int? = null
    )

    @Serializable
    private data class EmbedResponse(
        @SerialName("url") val url: String = ""
    )
}
