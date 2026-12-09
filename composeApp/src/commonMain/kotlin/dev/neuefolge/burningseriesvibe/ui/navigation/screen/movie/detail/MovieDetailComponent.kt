package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie.detail

import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamState
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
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
