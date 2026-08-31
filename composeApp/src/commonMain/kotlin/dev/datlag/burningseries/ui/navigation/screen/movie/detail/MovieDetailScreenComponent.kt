package dev.datlag.burningseries.ui.navigation.screen.movie.detail

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.datlag.burningseries.BuildKonfig
import dev.datlag.burningseries.Sekret
import dev.datlag.burningseries.database.BurningSeries
import dev.datlag.burningseries.database.common.isFavoriteMovie
import dev.datlag.burningseries.database.common.isFavoriteMovieOneShot
import dev.datlag.burningseries.database.common.setMovieFavorite
import dev.datlag.burningseries.database.common.unsetMovieFavorite
import dev.datlag.burningseries.model.Series
import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.network.MovieStreamStateMachine
import dev.datlag.burningseries.network.TMDB
import dev.datlag.burningseries.network.state.MovieStreamAction
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.burningseries.network.MovieSources
import dev.datlag.burningseries.settings.model.Language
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import org.kodein.di.DI
import org.kodein.di.instance

class MovieDetailScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val tmdbMovie: TmdbMovie?,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
    private val onActivate: (Series, Series.Episode, String) -> Unit,
) : MovieDetailComponent, ComponentContext by componentContext {

    override val displayTitle: String = tmdbMovie?.displayTitle?.ifBlank { null } ?: ""
    override val displayYear: Int? = tmdbMovie?.displayDate?.take(4)?.toIntOrNull()
    override val displayOverview: String? = tmdbMovie?.overview?.ifBlank { null }
    override val displayPosterUrl: String? = tmdbMovie?.posterUrl
    override val displayBackdropUrl: String? = tmdbMovie?.backdropUrl
    override val displayRating: Double? = tmdbMovie?.voteAverage?.takeIf { it > 0.0 }
    override val displayGenres: List<String> = tmdbMovie?.genreIds
        ?.mapNotNull { genreName(it) }
        ?: emptyList()

    private val _enrichedTmdb = MutableStateFlow<TmdbMovie?>(tmdbMovie)
    val enrichedTmdb: StateFlow<TmdbMovie?> = _enrichedTmdb.asStateFlow()

    private val database by instance<BurningSeries>()
    private val httpClient by instance<HttpClient>()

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
        database.isFavoriteMovie(id, ioDispatcher()).stateIn(
            scope = ioScope(),
            started = SharingStarted.WhileSubscribed(),
            initialValue = database.isFavoriteMovieOneShot(id)
        )
    } ?: MutableStateFlow(false)

    init {
        launchIO {
            movieStreamStateMachine.state.collect { state ->
                if (state is MovieStreamState.Success && state.streams.isNotEmpty()) {
                    watchMovie(state.streams.map { it.link }.toImmutableSet())
                }
            }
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
            val apiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: ""
            val locale = language.toTmdbLocale()
            val found = suspendCatching {
                TMDB.searchMovies(httpClient, apiKey, title, locale).firstOrNull()
            }.getOrNull()
            if (found != null) {
                _enrichedTmdb.value = found
                _isUnavailableInLanguage.value = false
            } else {
                _isUnavailableInLanguage.value = language !is Language.German
            }
            movieStreamStateMachine.dispatch(MovieStreamAction.LoadAll(title, sources))
        }
    }

    override fun back() {
        onBack()
    }

    override fun toggleFavorite() {
        val movie = _enrichedTmdb.value ?: tmdbMovie ?: return
        launchIO {
            if (database.isFavoriteMovieOneShot(movie.id)) {
                database.unsetMovieFavorite(movie)
            } else {
                database.setMovieFavorite(movie)
            }
        }
    }

    fun watchMovie(streams: ImmutableCollection<DirectLink>) {
        val fakeSeries = Series(
            title = displayTitle,
            description = "",
            href = "movie/${tmdbMovie?.id ?: displayTitle}",
            seasonTitle = "1",
            selectedLanguage = null
        )
        val fakeEpisode = Series.Episode(
            number = "1",
            fullTitle = displayTitle,
            href = "movie/${tmdbMovie?.id ?: displayTitle}/1",
            hoster = persistentSetOf()
        )
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
            withMainContext {
                onWatch(fakeSeries, fakeEpisode, streams)
            }
        }
    }

    override fun activateMovie(embedUrl: String) {
        val fakeSeries = Series(
            title = displayTitle,
            description = "",
            href = "movie/${tmdbMovie?.id ?: displayTitle}",
            seasonTitle = "1",
            selectedLanguage = null
        )
        val fakeEpisode = Series.Episode(
            number = "1",
            fullTitle = displayTitle,
            href = "movie/${tmdbMovie?.id ?: displayTitle}/1",
            hoster = persistentSetOf()
        )
        launchIO {
            movieStreamStateMachine.dispatch(MovieStreamAction.Clear)
            withMainContext {
                onActivate(fakeSeries, fakeEpisode, embedUrl)
            }
        }
    }

    companion object {
        private val GENRE_NAMES = mapOf(
            28 to "Action",
            12 to "Abenteuer",
            16 to "Animation",
            35 to "Komödie",
            80 to "Krimi",
            99 to "Dokumentarfilm",
            18 to "Drama",
            10751 to "Familie",
            14 to "Fantasy",
            36 to "Geschichte",
            27 to "Horror",
            10402 to "Musik",
            9648 to "Mystery",
            10749 to "Romanze",
            878 to "Science Fiction",
            10770 to "TV-Film",
            53 to "Thriller",
            10752 to "Kriegsfilm",
            37 to "Western",
            10759 to "Action & Abenteuer",
            10762 to "Kinder",
            10763 to "Nachrichten",
            10764 to "Reality",
            10765 to "Sci-Fi & Fantasy",
            10766 to "Seifenoper",
            10767 to "Talkshow",
            10768 to "Krieg & Politik"
        )

        fun genreName(id: Int): String? = GENRE_NAMES[id]
    }
}
