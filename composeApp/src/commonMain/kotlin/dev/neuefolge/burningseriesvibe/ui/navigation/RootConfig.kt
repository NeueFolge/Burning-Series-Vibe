package dev.neuefolge.burningseriesvibe.ui.navigation

import dev.neuefolge.burningseriesvibe.model.SearchItem
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.model.serializer.SerializableImmutableList
import dev.neuefolge.burningseriesvibe.model.serializer.SerializableImmutableSet
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.serialization.Serializable

@Serializable
sealed class RootConfig {

    @Serializable
    data object Welcome : RootConfig()

    @Serializable
    data class Home(val syncId: String?) : RootConfig()

    @Serializable
    data class Medium(
        val seriesData: SeriesData,
        val language: Language?,
        val isAnime: Boolean = if (seriesData is SearchItem) seriesData.isAnime else false
    ) : RootConfig()

    @Serializable
    data class Video(
        val series: Series,
        val episode: Series.Episode,
        val streams: SerializableImmutableSet<DirectLink>
    ) : RootConfig()

    @Serializable
    data class Activate(
        val series: Series,
        val episode: Series.Episode,
        val embedUrl: String? = null,
        val languageValue: String? = null,
        val autoWatch: Boolean = false
    ) : RootConfig()

    @Serializable
    data object Movie : RootConfig()

    @Serializable
    data class MovieDetail(
        val tmdbMovie: TmdbMovie? = null,
        val isSeries: Boolean = false
    ) : RootConfig()
}