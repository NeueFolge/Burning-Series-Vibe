package dev.datlag.burningseries.ui.navigation.screen.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import dev.datlag.burningseries.database.ExtendedSeries
import dev.datlag.burningseries.github.model.UserAndRelease
import dev.datlag.burningseries.model.Series
import dev.datlag.burningseries.model.SeriesData
import dev.datlag.burningseries.model.Movie
import dev.datlag.burningseries.network.state.EpisodeState
import dev.datlag.burningseries.network.state.HomeState
import dev.datlag.burningseries.network.state.MovieState
import dev.datlag.burningseries.network.state.SearchState
import dev.datlag.burningseries.network.state.TmdbMovieHomeState
import dev.datlag.burningseries.settings.model.Language
import dev.datlag.burningseries.ui.navigation.Component
import dev.datlag.burningseries.ui.navigation.DialogComponent
import dev.datlag.burningseries.ui.navigation.K2KastComponent
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.burningseries.model.TmdbMovie
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface HomeComponent : K2KastComponent {
    val home: StateFlow<HomeState>
    val search: StateFlow<SearchState>
    val showFavorites: StateFlow<Boolean>
    val favorites: StateFlow<ImmutableCollection<ExtendedSeries>>
    val movieFavorites: StateFlow<ImmutableCollection<TmdbMovie>>
    val language: StateFlow<Language?>
    val movieHome: StateFlow<TmdbMovieHomeState>
    val seriesHome: StateFlow<TmdbMovieHomeState>
    val movieSearchState: StateFlow<MovieState>

    val selectedTab: MutableStateFlow<Int>

    val release: Flow<UserAndRelease.Release?>
    val displayRelease: StateFlow<Boolean>

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>>

    fun details(data: SeriesData) = details(data, null)
    fun details(data: SeriesData, language: Language?)
    fun search(query: String?, genres: Collection<String>)

    fun retryLoadingSearch()
    fun toggleFavorites()
    fun settings()
    fun release(release: UserAndRelease.Release)
    fun showQrCode()

    val k2KastState: Flow<EpisodeState>
    val k2KastSeries: StateFlow<Series?>
    suspend fun watch(episode: Series.Episode, streams: ImmutableCollection<DirectLink>)

    fun movies()
    fun movieDetail(movie: TmdbMovie)
    fun seriesDetailByTmdb(tmdb: TmdbMovie)
    fun movieDetailByStreamkiste(movie: Movie)
    fun retryMovieHome()
    fun retrySeriesHome()
    fun searchMovies(query: String)

    data class GenreFilterInfo(
        val containerColor: Color,
        val labelColor: Color,
        val border: BorderStroke?
    )
}