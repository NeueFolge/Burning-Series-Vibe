package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import dev.chrisbanes.haze.HazeState
import dev.neuefolge.burningseriesvibe.LocalHaze
import dev.neuefolge.burningseriesvibe.database.BurningSeries
import dev.neuefolge.burningseriesvibe.database.ExtendedSeries
import dev.neuefolge.burningseriesvibe.database.common.favoriteMovies
import dev.neuefolge.burningseriesvibe.database.common.favoriteMoviesOneShot
import dev.neuefolge.burningseriesvibe.database.common.favoriteTmdbSeries
import dev.neuefolge.burningseriesvibe.database.common.favoriteTmdbSeriesOneShot
import dev.neuefolge.burningseriesvibe.database.common.favoritesSeries
import dev.neuefolge.burningseriesvibe.database.common.favoritesSeriesOneShot
import dev.neuefolge.burningseriesvibe.database.common.seriesFullHref
import dev.neuefolge.burningseriesvibe.github.model.GitHubRelease
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.network.EpisodeStateMachine
import dev.neuefolge.burningseriesvibe.network.SearchStateMachine
import dev.neuefolge.burningseriesvibe.network.MovieStateMachine
import dev.neuefolge.burningseriesvibe.network.TmdbHomeStateMachine
import dev.neuefolge.burningseriesvibe.network.common.dispatchIgnoreCollect
import dev.neuefolge.burningseriesvibe.network.state.EpisodeAction
import dev.neuefolge.burningseriesvibe.network.state.MovieAction
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.network.state.SearchAction
import dev.neuefolge.burningseriesvibe.network.state.SearchState
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeAction
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeState
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.neuefolge.burningseriesvibe.other.UpdateChecker
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.about.AboutDialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.qrcode.QrCodeDialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.release.ReleaseDialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.settings.SettingsDialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.sync.SyncDialogComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withIOContext
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.ioScope
import kotlinx.coroutines.launch
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import org.kodein.di.DI
import org.kodein.di.instance
import dev.neuefolge.burningseriesvibe.network.BurningSeries as BSLoader

class HomeScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val syncId: String?,
    private val onMedium: (SeriesData, Language?) -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
    private val onMovies: () -> Unit = {},
    private val onMovieDetail: (TmdbMovie, Boolean) -> Unit = { _, _ -> },
): HomeComponent, ComponentContext by componentContext {

    private val searchStateMachine by instance<SearchStateMachine>()
    override val search: StateFlow<SearchState> = searchStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = searchStateMachine.currentState
    )

    private val database by instance<BurningSeries>()
    override val selectedTab: MutableStateFlow<Int> = MutableStateFlow(0)
    override val showFavorites: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val favorites: StateFlow<ImmutableCollection<ExtendedSeries>> = database.favoritesSeries(
        ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = database.favoritesSeriesOneShot()
    )
    override val movieFavorites: StateFlow<ImmutableCollection<TmdbMovie>> = database.favoriteMovies(
        ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = database.favoriteMoviesOneShot()
    )
    override val tmdbSeriesFavorites: StateFlow<ImmutableCollection<TmdbMovie>> = database.favoriteTmdbSeries(
        ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = database.favoriteTmdbSeriesOneShot()
    )

    private val settings by instance<Settings.PlatformAppSettings>()
    override val language: StateFlow<Language?> = settings.language.flowOn(ioDispatcher()).stateIn(
        scope = ioScope(),
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    private val updateChecker by instance<UpdateChecker>()
    override val release: Flow<GitHubRelease?> = updateChecker.release
    override val displayRelease: MutableStateFlow<Boolean> = MutableStateFlow(true)

    private val dialogNavigation = SlotNavigation<DialogConfig>()
    override val dialog: Value<ChildSlot<DialogConfig, DialogComponent>> = childSlot(
        source = dialogNavigation,
        serializer = DialogConfig.serializer(),
        initialConfiguration = { syncId?.ifBlank { null }?.let(DialogConfig::Sync) }
    ) { config, context ->
        when (config) {
            is DialogConfig.Settings -> SettingsDialogComponent(
                componentContext = context,
                di = di,
                onDismiss = dialogNavigation::dismiss,
                onAbout = {
                    dialogNavigation.activate(DialogConfig.About)
                }
            )
            is DialogConfig.Release -> ReleaseDialogComponent(
                componentContext = context,
                di = di,
                release = config.release,
                onDismiss = {
                    dialogNavigation.dismiss {
                        displayRelease.update { false }
                    }
                }
            )
            is DialogConfig.QrCode -> QrCodeDialogComponent(
                componentContext = context,
                di = di,
                onDismiss = dialogNavigation::dismiss
            )
            is DialogConfig.Sync -> SyncDialogComponent(
                componentContext = context,
                di = di,
                connectId = config.id,
                onDismiss = dialogNavigation::dismiss
            )
            is DialogConfig.About -> AboutDialogComponent(
                componentContext = context,
                di = di,
                onDismiss = dialogNavigation::dismiss
            )
        }
    }

    private val tmdbStateMachine by instance<TmdbHomeStateMachine>("movie")
    override val movieHome: StateFlow<TmdbMovieHomeState> = tmdbStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = TmdbMovieHomeState.Loading
    )

    private val tmdbSeriesStateMachine by instance<TmdbHomeStateMachine>("series")
    override val seriesHome: StateFlow<TmdbMovieHomeState> = tmdbSeriesStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = TmdbMovieHomeState.Loading
    )

    private val movieStateMachine by instance<MovieStateMachine>()
    override val movieSearchState: StateFlow<MovieState> = movieStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = MovieState.None
    )

    private val httpClient by instance<HttpClient>()
    private val episodeStateMachine by instance<EpisodeStateMachine>()
    override val k2KastState = episodeStateMachine.state
    override val k2KastSeries = MutableStateFlow<Series?>(null)

    init {
        launchIO {
            language.collect { lang ->
                val locale = lang?.toTmdbLocale() ?: "de-DE"
                tmdbStateMachine.dispatchIgnoreCollect(TmdbMovieHomeAction.Load(locale))
                tmdbSeriesStateMachine.dispatchIgnoreCollect(TmdbMovieHomeAction.Load(locale))
            }
        }
        doOnDestroy {
            K2Kast.hide()
        }
    }

    @Composable
    override fun render() {
        val haze = remember { HazeState() }

        CompositionLocalProvider(
            LocalHaze provides haze
        ) {
            onRender {
                HomeScreen(this)
            }
        }
    }

    override fun details(data: SeriesData, language: Language?) {
        val savedSeries = database.seriesFullHref(data)?.let { href ->
            data.shadowCopy(href = href)
        }
        val effectiveLanguage = language ?: this.language.value
        if (savedSeries != null) {
            onMedium(savedSeries, effectiveLanguage)
        } else {
            onMedium(data, effectiveLanguage)
        }
    }

    private var seriesSearchJob: Job? = null

    override fun search(query: String?, genres: Collection<String>) {
        val normalized = query?.ifBlank { null }
        seriesSearchJob?.cancel()
        seriesSearchJob = ioScope().launch {
            if (normalized != null) delay(SEARCH_DEBOUNCE_MILLIS)
            val lang = settings.language.firstOrNull()?.toTmdbLocale() ?: "de-DE"
            search.filterIsInstance<SearchState.Success>().first()
            searchStateMachine.dispatchIgnoreCollect(SearchAction.Query(normalized, genres, lang))
        }
    }

    override fun retryLoadingSearch() {
        launchIO {
            searchStateMachine.dispatchIgnoreCollect(SearchAction.Retry)
        }
    }

    override fun toggleFavorites() {
        showFavorites.update { !it }
    }

    override fun settings() {
        dialogNavigation.activate(DialogConfig.Settings)
    }

    override fun release(release: GitHubRelease) {
        dialogNavigation.activate(DialogConfig.Release(release))
    }

    override fun showQrCode() {
        dialogNavigation.activate(DialogConfig.QrCode)
    }

    override suspend fun k2kastLoad(href: String?) = withIOContext {
        if (!href.isNullOrBlank()) {
            val series = k2KastSeries.updateAndGet {
                BSLoader.series(client = httpClient, href)
            }
            val episode = series?.episodes?.firstOrNull { it.href.equals(href, ignoreCase = true) }

            if (episode != null) {
                episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.LoadNonSuccess(episode))
            } else {
                k2KastSeries.update { null }
            }
        }
    }

    override suspend fun watch(episode: Series.Episode, streams: ImmutableCollection<DirectLink>) {
        withIOContext {
            episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Clear)

            k2KastSeries.getAndUpdate { null }?.let {
                withMainContext {
                    onWatch(it, episode, streams)
                }
            }
        }
    }

    override fun movies() {
        onMovies()
    }

    override fun movieDetail(movie: TmdbMovie) {
        onMovieDetail(movie, false)
    }

    override fun tmdbSeriesDetail(tmdb: TmdbMovie) {
        onMovieDetail(tmdb, true)
    }

    override fun seriesDetailByTmdb(tmdb: TmdbMovie) {
        launchIO {
            // Search auto-loads on startup; wait for it to finish before title-matching.
            val state = search.filterIsInstance<SearchState.Success>().first()
            val match = SearchStateMachine.matchTmdbTitle(state.allItems, tmdb)

            withMainContext {
                if (match != null) {
                    onMedium(match, language.value)
                } else {
                    onMovieDetail(tmdb, true)
                }
            }
        }
    }

    override fun retryMovieHome() {
        launchIO {
            tmdbStateMachine.dispatchIgnoreCollect(TmdbMovieHomeAction.Retry)
        }
    }

    override fun retrySeriesHome() {
        launchIO {
            tmdbSeriesStateMachine.dispatchIgnoreCollect(TmdbMovieHomeAction.Retry)
        }
    }

    private var movieSearchJob: Job? = null

    override fun searchMovies(query: String) {
        movieSearchJob?.cancel()
        movieSearchJob = ioScope().launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            val lang = settings.language.firstOrNull()?.toTmdbLocale() ?: "de-DE"
            movieStateMachine.dispatchIgnoreCollect(MovieAction.Search(query, lang))
        }
    }
}

private const val SEARCH_DEBOUNCE_MILLIS = 1_000L
