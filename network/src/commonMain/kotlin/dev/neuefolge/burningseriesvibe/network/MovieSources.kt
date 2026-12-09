package dev.neuefolge.burningseriesvibe.network

object MovieSources {
    const val STREAMKISTE = "streamkiste"
    const val KINOGER = "kinoger"
    const val FILMPALAST = "filmpalast"
    const val YESMOVIES = "yesmovies"

    val ALL: List<String> = listOf(STREAMKISTE, KINOGER, FILMPALAST, YESMOVIES)
    val GERMAN: List<String> = listOf(STREAMKISTE, KINOGER, FILMPALAST)
    val ENGLISH: List<String> = listOf(YESMOVIES)

    val HOSTER_DOMAINS: List<String> = listOf(
        "voe.sx", "streamtape.com", "mixdrop.co", "luluvdo.com", "speedfiles.net", "vidmoly.to",
        "vidara.to", "vidaraa.cc", "veev.to", "firestream.to", "vidsonic.net", "devideosrc.co", "ployan.me",
        "derricknationtop.com",
    )

    fun displayName(source: String): String = when (source) {
        STREAMKISTE -> "Streamkiste"
        KINOGER -> "Kinoger"
        FILMPALAST -> "Filmpalast"
        YESMOVIES -> "YesMovies"
        else -> source.replaceFirstChar { it.uppercase() }
    }
}
