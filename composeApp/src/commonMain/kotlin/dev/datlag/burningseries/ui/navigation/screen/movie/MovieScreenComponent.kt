package dev.datlag.burningseries.ui.navigation.screen.movie

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.datlag.burningseries.model.Movie
import dev.datlag.burningseries.model.Series
import dev.datlag.burningseries.network.MovieStateMachine
import dev.datlag.burningseries.network.MovieStreamStateMachine
import dev.datlag.burningseries.network.state.MovieAction
import dev.datlag.burningseries.network.state.MovieState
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

class MovieScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
) : MovieComponent, ComponentContext by componentContext {

    private val movieStateMachine by instance<MovieStateMachine>()
    override val movieState: StateFlow<MovieState> = movieStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = movieStateMachine.currentState
    )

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
            MovieScreen(this)
        }
    }

    override fun search(query: String) {
        launchIO {
            movieStateMachine.dispatch(MovieAction.Search(query))
        }
    }

    override fun selectMovie(movie: Movie) {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Load(movie))
        }
    }

    override fun retryStream(movie: Movie) {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Retry(movie))
        }
    }

    override fun clearStream() {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
        }
    }

    override fun watchMovie(success: MovieStreamState.Success) {
        val movie = success.movie
        val fakeSeries = Series(
            title = movie.title ?: "Film",
            description = "",
            href = "movie/${movie.id}",
            seasonTitle = "1",
            selectedLanguage = null
        )
        val fakeEpisode = Series.Episode(
            number = "1",
            fullTitle = movie.title ?: "Film",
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

    override fun back() {
        onBack()
    }
}
