package dev.datlag.burningseries.ui.navigation.screen.movie.detail

import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.ui.navigation.Component
import kotlinx.coroutines.flow.StateFlow

interface MovieDetailComponent : Component {
    val displayTitle: String
    val displayYear: Int?
    val displayOverview: String?
    val displayPosterUrl: String?
    val displayRating: Double?
    val movieStreamState: StateFlow<MovieStreamState>

    fun play()
    fun clearStream()
    fun back()
}
