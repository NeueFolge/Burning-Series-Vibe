package dev.datlag.burningseries.ui.navigation.screen.movie.detail

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.datlag.burningseries.model.Movie
import dev.datlag.burningseries.model.Series
import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.network.MovieStreamStateMachine
import dev.datlag.burningseries.network.state.MovieStreamAction
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.ioScope
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import org.kodein.di.DI
import org.kodein.di.instance

class MovieDetailScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val tmdbMovie: TmdbMovie?,
    private val streamkisteMovie: Movie?,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
) : MovieDetailComponent, ComponentContext by componentContext {

    override val displayTitle: String = tmdbMovie?.displayTitle?.ifBlank { null } ?: streamkisteMovie?.title ?: ""
    override val displayYear: Int? = tmdbMovie?.displayDate?.take(4)?.toIntOrNull() ?: streamkisteMovie?.year
    override val displayOverview: String? = tmdbMovie?.overview?.ifBlank { null }
    override val displayPosterUrl: String? = tmdbMovie?.posterUrl
    override val displayRating: Double? = tmdbMovie?.voteAverage?.takeIf { it > 0.0 }

    private val movieStreamStateMachine by instance<MovieStreamStateMachine>()
    override val movieStreamState: StateFlow<MovieStreamState> = movieStreamStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = movieStreamStateMachine.currentState
    )

    @Composable
    override fun render() {
        onRender {
            MovieDetailScreen(this)
        }
    }

    override fun play() {
        launchIO {
            when {
                streamkisteMovie != null -> {
                    movieStreamStateMachine.dispatch(MovieStreamAction.Load(streamkisteMovie))
                }
                tmdbMovie != null -> {
                    movieStreamStateMachine.dispatch(MovieStreamAction.LoadByTitle(tmdbMovie.title))
                }
            }
        }
    }

    override fun clearStream() {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
        }
    }

    override fun back() {
        onBack()
    }

    fun watchMovie(success: MovieStreamState.Success) {
        val movie = success.movie
        val fakeSeries = Series(
            title = movie.title ?: displayTitle,
            description = "",
            href = "movie/${movie.id}",
            seasonTitle = "1",
            selectedLanguage = null
        )
        val fakeEpisode = Series.Episode(
            number = "1",
            fullTitle = movie.title ?: displayTitle,
            href = "movie/${movie.id}/1",
            hoster = persistentSetOf()
        )
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
            withMainContext {
                onWatch(fakeSeries, fakeEpisode, success.streams)
            }
        }
    }
}
