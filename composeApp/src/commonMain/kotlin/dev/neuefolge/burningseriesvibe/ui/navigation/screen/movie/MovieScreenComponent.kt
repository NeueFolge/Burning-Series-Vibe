package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.network.MovieStateMachine
import dev.neuefolge.burningseriesvibe.network.state.MovieAction
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.decompose.ioScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import org.kodein.di.DI
import org.kodein.di.instance

class MovieScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val onBack: () -> Unit,
    private val onMovieDetail: (TmdbMovie) -> Unit,
) : MovieComponent, ComponentContext by componentContext {

    private val movieStateMachine by instance<MovieStateMachine>()
    private val settings by instance<Settings.PlatformAppSettings>()
    override val movieState: StateFlow<MovieState> = movieStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = movieStateMachine.currentState
    )

    @Composable
    override fun render() {
        onRender {
            MovieScreen(this)
        }
    }

    override fun search(query: String) {
        launchIO {
            val lang = settings.language.firstOrNull()?.toTmdbLocale() ?: "de-DE"
            movieStateMachine.dispatch(MovieAction.Search(query, lang))
        }
    }

    override fun movieDetail(movie: TmdbMovie) {
        onMovieDetail(movie)
    }

    override fun back() {
        onBack()
    }
}
