package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import dev.neuefolge.burningseriesvibe.database.ExtendedSeries
import dev.neuefolge.burningseriesvibe.github.model.GitHubRelease
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.network.state.SearchState
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeState
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.K2KastComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface HomeComponent : K2KastComponent {
    val search: StateFlow<SearchState>
    val showFavorites: StateFlow<Boolean>
    val favorites: StateFlow<ImmutableCollection<ExtendedSeries>>
    val movieFavorites: StateFlow<ImmutableCollection<TmdbMovie>>
    val tmdbSeriesFavorites: StateFlow<ImmutableCollection<TmdbMovie>>
    val language: StateFlow<Language?>
    val movieHome: StateFlow<TmdbMovieHomeState>
    val seriesHome: StateFlow<TmdbMovieHomeState>
    val movieSearchState: StateFlow<MovieState>

    val selectedTab: MutableStateFlow<Int>

    val release: Flow<GitHubRelease?>
    val displayRelease: StateFlow<Boolean>

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>>

    fun details(data: SeriesData) = details(data, null)
    fun details(data: SeriesData, language: Language?)
    fun search(query: String?, genres: Collection<String>)

    fun retryLoadingSearch()
    fun toggleFavorites()
    fun settings()
    fun release(release: GitHubRelease)
    fun showQrCode()

    val k2KastState: Flow<EpisodeState>
    val k2KastSeries: StateFlow<Series?>
    suspend fun watch(episode: Series.Episode, streams: ImmutableCollection<DirectLink>)

    fun movies()
    fun movieDetail(movie: TmdbMovie)
    fun seriesDetailByTmdb(tmdb: TmdbMovie)
    fun tmdbSeriesDetail(tmdb: TmdbMovie)
    fun retryMovieHome()
    fun retrySeriesHome()
    fun searchMovies(query: String)

    data class GenreFilterInfo(
        val containerColor: Color,
        val labelColor: Color,
        val border: BorderStroke?
    )
}