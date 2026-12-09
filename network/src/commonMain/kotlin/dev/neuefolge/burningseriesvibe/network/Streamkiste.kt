package dev.neuefolge.burningseriesvibe.network

import io.ktor.http.encodeURLParameter

internal data object Streamkiste : MovieSite {

    override val source = "streamkiste"
    private const val BASE_URL = "https://streamkiste.al"

    override fun browseUrl(query: String): String {
        val term = query.split(Regex("[^\\p{L}\\p{N}]+")).firstOrNull { it.length >= 4 } ?: query
        return "$BASE_URL/search?query=${term.encodeURLParameter()}"
    }
}
