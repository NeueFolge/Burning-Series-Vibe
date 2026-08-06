package dev.datlag.burningseries.network

object MovieSources {
    const val STREAMKISTE = "streamkiste"
    const val KINOGER = "kinoger"
    const val FILMPALAST = "filmpalast"
    const val YESMOVIES = "yesmovies"

    val ALL: List<String> = listOf(STREAMKISTE, KINOGER, FILMPALAST, YESMOVIES)

    fun displayName(source: String): String = when (source) {
        STREAMKISTE -> "Streamkiste"
        KINOGER -> "Kinoger"
        FILMPALAST -> "Filmpalast"
        YESMOVIES -> "YesMovies"
        else -> source.replaceFirstChar { it.uppercase() }
    }
}
