package dev.datlag.burningseries.ui.navigation.screen.movie

import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.network.state.MovieState
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.ui.navigation.Component
import kotlinx.coroutines.flow.StateFlow

interface MovieComponent : Component {
    val movieState: StateFlow<MovieState>

    fun search(query: String)
    fun movieDetail(movie: TmdbMovie)
    fun back()
}
