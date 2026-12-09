package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie

import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
import kotlinx.coroutines.flow.StateFlow

interface MovieComponent : Component {
    val movieState: StateFlow<MovieState>

    fun search(query: String)
    fun movieDetail(movie: TmdbMovie)
    fun back()
}
