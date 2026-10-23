package dev.datlag.burningseries.ui.navigation.screen.movie.detail

import dev.datlag.burningseries.model.DirectLink
import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.settings.model.Language
import dev.datlag.burningseries.ui.navigation.Component
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

interface MovieDetailComponent : Component {
    val isSeries: Boolean
    val displayTitle: String
    val displayYear: Int?
    val displayOverview: String?
    val displayPosterUrl: String?
    val displayBackdropUrl: String?
    val displayRating: Double?
    val displayGenres: StateFlow<List<String>>
    val movieStreamState: StateFlow<MovieStreamState>
    val isFavorite: StateFlow<Boolean>
    val selectedLanguage: StateFlow<Language?>
    val availableLanguages: ImmutableList<Language>
    val isUnavailableInLanguage: StateFlow<Boolean>

    fun clearStream()
    fun back()
    fun toggleFavorite()
    fun selectLanguage(language: Language)
    fun playStream(stream: DirectLink)
    fun activateMovie(embedUrl: String)
}
