package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie.detail

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.BuildKonfig
import dev.neuefolge.burningseriesvibe.Sekret
import dev.neuefolge.burningseriesvibe.database.BurningSeries
import dev.neuefolge.burningseriesvibe.database.common.isFavoriteMovie
import dev.neuefolge.burningseriesvibe.database.common.isFavoriteMovieOneShot
import dev.neuefolge.burningseriesvibe.database.common.isFavoriteTmdbSeries
import dev.neuefolge.burningseriesvibe.database.common.isFavoriteTmdbSeriesOneShot
import dev.neuefolge.burningseriesvibe.database.common.setMovieFavorite
import dev.neuefolge.burningseriesvibe.database.common.unsetMovieFavorite
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.network.MovieStreamStateMachine
import dev.neuefolge.burningseriesvibe.network.TMDB
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamAction
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamState
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.network.MovieSources
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.ioScope
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import org.kodein.di.DI
import org.kodein.di.instance

class MovieDetailScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val tmdbMovie: TmdbMovie?,
    override val isSeries: Boolean = false,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
    private val onActivate: (Series, Series.Episode, String, String?) -> Unit,
) : MovieDetailComponent, ComponentContext by componentContext {

    override val displayTitle: String = tmdbMovie?.displayTitle?.ifBlank { null } ?: ""
    override val displayYear: Int? = tmdbMovie?.displayDate?.take(4)?.toIntOrNull()
    override val displayOverview: String? = tmdbMovie?.overview?.ifBlank { null }
    override val displayPosterUrl: String? = tmdbMovie?.posterUrl
    override val displayBackdropUrl: String? = tmdbMovie?.backdropUrl
    override val displayRating: Double? = tmdbMovie?.voteAverage?.takeIf { it > 0.0 }
    private val _enrichedTmdb = MutableStateFlow<TmdbMovie?>(tmdbMovie)
    val enrichedTmdb: StateFlow<TmdbMovie?> = _enrichedTmdb.asStateFlow()

    private val _genreNames = MutableStateFlow<Map<Int, String>>(emptyMap())
    override val displayGenres: StateFlow<List<String>> = combine(_enrichedTmdb, _genreNames) { movie, names ->
        movie?.genreIds?.mapNotNull { names[it] }.orEmpty()
    }.stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )

    private val settings by instance<Settings.PlatformAppSettings>()
    private val database by instance<BurningSeries>()
    private val httpClient by instance<HttpClient>()
    private val tmdbApiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: ""

    override val availableLanguages: ImmutableList<Language> = persistentListOf(
        Language.German.Default,
        Language.English
    )

    private val _selectedLanguage = MutableStateFlow<Language?>(null)
    override val selectedLanguage: StateFlow<Language?> = _selectedLanguage.asStateFlow()

    private val _isUnavailableInLanguage = MutableStateFlow(false)
    override val isUnavailableInLanguage: StateFlow<Boolean> = _isUnavailableInLanguage.asStateFlow()
    private val movieStreamStateMachine by instance<MovieStreamStateMachine>()
    override val movieStreamState: StateFlow<MovieStreamState> = movieStreamStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = movieStreamStateMachine.currentState
    )

    override val isFavorite: StateFlow<Boolean> = tmdbMovie?.id?.let { id ->
        val favoriteFlow = if (isSeries) database.isFavoriteTmdbSeries(id, ioDispatcher()) else database.isFavoriteMovie(id, ioDispatcher())
        favoriteFlow.stateIn(
            scope = ioScope(),
            started = SharingStarted.WhileSubscribed(),
            initialValue = if (isSeries) database.isFavoriteTmdbSeriesOneShot(id) else database.isFavoriteMovieOneShot(id)
        )
    } ?: MutableStateFlow(false)

    init {
        launchIO {
            val movie = tmdbMovie?.takeIf { it.displayTitle.isNotBlank() } ?: return@launchIO
            val locale = settings.language.firstOrNull()?.toTmdbLocale() ?: "de-DE"
            if (isSeries) {
                suspendCatching {
                    TMDB.tvDetails(httpClient, tmdbApiKey, movie.id, locale)
                }.getOrNull()?.let { _enrichedTmdb.value = it }
            } else {
                suspendCatching {
                    TMDB.searchMovies(httpClient, tmdbApiKey, movie.displayTitle, locale).firstOrNull { it.id == movie.id }
                }.getOrNull()?.let { _enrichedTmdb.value = it }
            }
            suspendCatching {
                TMDB.movieGenres(httpClient, tmdbApiKey, locale)
            }.getOrNull()?.let { _genreNames.value = it }
        }
    }

    @Composable
    override fun render() {
        onRender {
            MovieDetailScreen(this)
        }
    }

    override fun clearStream() {
        _selectedLanguage.value = null
        _isUnavailableInLanguage.value = false
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
        }
    }

    override fun selectLanguage(language: Language) {
        if (_selectedLanguage.value == language) {
            _selectedLanguage.value = null
            _isUnavailableInLanguage.value = false
            launchIO { movieStreamStateMachine.dispatch(MovieStreamAction.Clear) }
            return
        }
        _selectedLanguage.value = language
        if (language is Language.German) {
            _isUnavailableInLanguage.value = false
        }
        val title = tmdbMovie?.displayTitle?.ifBlank { null } ?: return
        val sources = if (language is Language.English) MovieSources.ENGLISH else MovieSources.GERMAN
        launchIO {
            val locale = language.toTmdbLocale()
            val found = suspendCatching {
                TMDB.searchMovies(httpClient, tmdbApiKey, title, locale).firstOrNull()
            }.getOrNull()
            val searchTitle = if (found != null) {
                _isUnavailableInLanguage.value = false
                found.displayTitle.ifBlank { title }
            } else {
                _isUnavailableInLanguage.value = language !is Language.German
                title
            }
            movieStreamStateMachine.dispatch(MovieStreamAction.LoadAll(searchTitle, sources))
        }
    }

    override fun back() {
        onBack()
    }

    override fun toggleFavorite() {
        val movie = _enrichedTmdb.value ?: tmdbMovie ?: return
        launchIO {
            val favorite = if (isSeries) database.isFavoriteTmdbSeriesOneShot(movie.id) else database.isFavoriteMovieOneShot(movie.id)
            if (favorite) {
                database.unsetMovieFavorite(movie, isSeries)
            } else {
                database.setMovieFavorite(movie, isSeries)
            }
        }
    }

    private fun fakeSeries() = Series(
        title = displayTitle,
        description = "",
        href = "movie/${tmdbMovie?.id ?: displayTitle}",
        seasonTitle = "1",
        selectedLanguage = null
    )

    private fun fakeEpisode() = Series.Episode(
        number = "1",
        fullTitle = displayTitle,
        href = "movie/${tmdbMovie?.id ?: displayTitle}/1",
        hoster = persistentSetOf()
    )

    override fun playStream(stream: DirectLink) {
        watchMovie(persistentSetOf(stream))
    }

    fun watchMovie(streams: ImmutableCollection<DirectLink>) {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
            withMainContext {
                onWatch(fakeSeries(), fakeEpisode(), streams)
            }
        }
    }

    override fun activateMovie(embedUrl: String) {
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
            withMainContext {
                onActivate(fakeSeries(), fakeEpisode(), embedUrl, null)
            }
        }
    }

}
