package dev.neuefolge.burningseriesvibe.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class TmdbMovie(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("original_title") val originalTitle: String = "",
    @SerialName("original_name") val originalName: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("overview") val overview: String = "",
    @SerialName("release_date") val releaseDate: String = "",
    @SerialName("first_air_date") val firstAirDate: String = "",
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList()
) {
    @Transient
    val posterUrl: String? = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }

    @Transient
    val backdropUrl: String? = backdropPath?.let { "https://image.tmdb.org/t/p/w1280$it" }

    @Transient
    val displayTitle: String = title.ifBlank { name }

    @Transient
    val displayDate: String = releaseDate.ifBlank { firstAirDate }
}

@Serializable
data class TmdbPage(
    @SerialName("results") val results: List<TmdbMovie> = emptyList(),
    @SerialName("page") val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1
)

@Serializable
data class TmdbGenre(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String
)

@Serializable
data class TmdbGenreList(
    @SerialName("genres") val genres: List<TmdbGenre> = emptyList()
)

@Serializable
data class TmdbTvDetails(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String = "",
    @SerialName("original_name") val originalName: String = "",
    @SerialName("overview") val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("first_air_date") val firstAirDate: String = "",
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("genres") val genres: List<TmdbGenre> = emptyList()
) {
    fun toTmdbMovie() = TmdbMovie(
        id = id,
        name = name,
        originalName = originalName,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview,
        firstAirDate = firstAirDate,
        voteAverage = voteAverage,
        genreIds = genres.map { it.id }
    )
}

@Serializable
data class TmdbEpisodeStill(
    @SerialName("still_path") val stillPath: String? = null
) {
    @Transient
    val stillUrl: String? = stillPath?.let { "https://image.tmdb.org/t/p/w300$it" }
}
