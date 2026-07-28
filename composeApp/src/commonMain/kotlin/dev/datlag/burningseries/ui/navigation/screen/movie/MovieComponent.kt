package dev.datlag.burningseries.ui.navigation.screen.movie

import dev.datlag.burningseries.model.Movie
import dev.datlag.burningseries.network.state.MovieState
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.ui.navigation.Component
import kotlinx.coroutines.flow.StateFlow

interface MovieComponent : Component {
    val movieState: StateFlow<MovieState>
    val movieStreamState: StateFlow<MovieStreamState>

    fun search(query: String)
    fun selectMovie(movie: Movie)
    fun retryStream(movie: Movie)
    fun clearStream()
    fun watchMovie(success: MovieStreamState.Success)
    fun back()
}
