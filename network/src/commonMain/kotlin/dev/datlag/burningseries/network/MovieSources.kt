package dev.datlag.burningseries.network

object MovieSources {
    const val STREAMKISTE = "streamkiste"
    const val KINOGER = "kinoger"
    const val FILMPALAST = "filmpalast"
    const val YESMOVIES = "yesmovies"

    val ALL: List<String> = listOf(STREAMKISTE, KINOGER, FILMPALAST, YESMOVIES)
    val GERMAN: List<String> = listOf(STREAMKISTE, KINOGER, FILMPALAST)
    val ENGLISH: List<String> = listOf(YESMOVIES)

    fun displayName(source: String): String = when (source) {
        STREAMKISTE -> "Streamkiste"
        KINOGER -> "Kinoger"
        FILMPALAST -> "Filmpalast"
        YESMOVIES -> "YesMovies"
        else -> source.replaceFirstChar { it.uppercase() }
    }
}
