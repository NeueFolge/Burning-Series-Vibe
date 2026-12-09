package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import dev.chrisbanes.haze.HazeState
import dev.neuefolge.burningseriesvibe.BuildKonfig
import dev.neuefolge.burningseriesvibe.LocalHaze
import dev.neuefolge.burningseriesvibe.Sekret
import dev.neuefolge.burningseriesvibe.database.BurningSeries
import dev.neuefolge.burningseriesvibe.database.CombinedEpisode
import dev.neuefolge.burningseriesvibe.database.common.activatedHosterUrls
import dev.neuefolge.burningseriesvibe.database.common.combinedEpisodesForSeries
import dev.neuefolge.burningseriesvibe.database.common.episodeForSeries
import dev.neuefolge.burningseriesvibe.database.common.episodeRefreshingData
import dev.neuefolge.burningseriesvibe.database.common.insertEpisodeOrIgnore
import dev.neuefolge.burningseriesvibe.database.common.isFavorite
import dev.neuefolge.burningseriesvibe.database.common.isFavoriteOneShot
import dev.neuefolge.burningseriesvibe.database.common.setEpisodeUnwatched
import dev.neuefolge.burningseriesvibe.database.common.setEpisodeWatched
import dev.neuefolge.burningseriesvibe.database.common.setSeriesFavorite
import dev.neuefolge.burningseriesvibe.database.common.unsetSeriesFavorite
import dev.neuefolge.burningseriesvibe.database.common.updateSeriesData
import dev.neuefolge.burningseriesvibe.database.common.updateSeriesHref
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.network.BurningSeries as BSNetwork
import dev.neuefolge.burningseriesvibe.network.EpisodeStateMachine
import dev.neuefolge.burningseriesvibe.network.SerienStream
import dev.neuefolge.burningseriesvibe.network.SeriesStateMachine
import dev.neuefolge.burningseriesvibe.network.TMDB
import dev.neuefolge.burningseriesvibe.network.common.dispatchIgnoreCollect
import dev.neuefolge.burningseriesvibe.network.state.EpisodeAction
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
import dev.neuefolge.burningseriesvibe.network.state.SeriesState
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.dialog.activate.ActivateDialogComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.launchIO
import dev.datlag.tooling.compose.withIOContext
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.ioScope
import dev.datlag.tooling.safeCast
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import org.kodein.di.DI
import org.kodein.di.instance
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.flow.transformLatest

class MediumScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val initialSeriesData: SeriesData,
    override val initialIsAnime: Boolean,
    private val initialLanguage: Language?,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit,
    private val onActivate: (Series, Series.Episode, String?, String?) -> Unit
) : MediumComponent, ComponentContext by componentContext {

    private val seriesStateMachine by instance<SeriesStateMachine>()
    override val seriesState: StateFlow<SeriesState> = seriesStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = seriesStateMachine.currentState
    )

    private val successState = seriesState.mapNotNull {
        it.safeCast<SeriesState.Success>().also { success ->
            seriesData = success?.series ?: seriesData
        }
    }

    override var seriesData: SeriesData = initialSeriesData
        private set(value) {
            field = value

            database.updateSeriesData(value)
        }

    override val seriesTitle: Flow<String> = successState.map { it.series.mainTitle }
    override val seriesSubTitle: Flow<String?> = successState.map { it.series.subTitle }
    override val seriesCover: Flow<String?> = successState.map { it.series.coverHref ?: initialSeriesData.coverHref }
    override val seriesInfo: Flow<ImmutableCollection<Series.Info>> = successState.map { it.series.infoWithoutGenre }
    override val seriesSeason: Flow<Series.Season?> = successState.map { it.series.currentSeason }
    override val seriesSeasonList: Flow<ImmutableCollection<Series.Season>> = successState.map { it.series.seasons }
    override val seriesLanguage: Flow<Series.Language?> = successState.map { it.series.currentLanguage }
    override val seriesLanguageList: Flow<ImmutableCollection<Series.Language>> = successState.map { it.series.languages }
    private val tmdbOverview = MutableStateFlow<String?>(null)
    override val seriesDescription: Flow<String> = combine(
        successState.map { it.series.description },
        tmdbOverview
    ) { scraped, overview ->
        overview?.ifBlank { null } ?: scraped
    }
    private val settings by instance<Settings.PlatformAppSettings>()
    override val appLanguage: StateFlow<Language?> = settings.language.flowOn(ioDispatcher()).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = null
    )
    override val seriesIsAnime: Flow<Boolean> = successState.map { it.series.isAnime }
    private val episodes: Flow<ImmutableCollection<Series.Episode>> = successState.map { it.series.episodes }

    private val episodeStateMachine by instance<EpisodeStateMachine>()
    override val episodeState: StateFlow<EpisodeState> = episodeStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = EpisodeState.None
    )

    private val dialogNavigation = SlotNavigation<DialogConfig>()
    override val dialog: Value<ChildSlot<DialogConfig, DialogComponent>> = childSlot(
        source = dialogNavigation,
        serializer = DialogConfig.serializer()
    ) { config, context ->
        when (config) {
            is DialogConfig.Activate -> ActivateDialogComponent(
                componentContext = context,
                di = di,
                onDismiss = dialogNavigation::dismiss,
                onActivate = {
                    dialogNavigation.dismiss {
                        onActivate(
                            config.series,
                            config.episode,
                            null,
                            config.series.currentLanguage?.value
                        )
                    }
                }
            )
        }
    }

    private val database by instance<BurningSeries>()
    override val isFavorite: StateFlow<Boolean> = database.isFavorite(
        seriesData,
        ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = database.isFavoriteOneShot(seriesData)
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    override val combinedEpisodes: Flow<ImmutableCollection<CombinedEpisode>> = episodes.transformLatest { collection ->
        emit(database.combinedEpisodesForSeries(collection, seriesData))

        val allFlows = collection.map { database.episodeRefreshingData(it, currentCoroutineContext()) }
        emitAll(
            combine(allFlows) { all ->
                all.toList().toImmutableSet()
            }
        )
    }

    override val nextCombinedEpisode: Flow<CombinedEpisode?> = combinedEpisodes.map { list ->
        val maxWatchedEpisode = list.mapNotNull { episode ->
            if (episode.progress > 0L) {
                episode
            } else {
                null
            }
        }.maxByOrNull { it.number }

        return@map if (maxWatchedEpisode == null) {
            return@map list.minByOrNull { it.number }
        } else {
            val finished = maxWatchedEpisode.isFinished

            val wantedNumber = if (finished) {
                maxWatchedEpisode.number.plus(1)
            } else {
                return@map maxWatchedEpisode
            }

            list.firstOrNull {
                it.number == wantedNumber
            }
        }
    }


    private val httpClient by instance<HttpClient>()
    private val tmdbApiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: ""

    private val _episodeStills = MutableStateFlow<Map<String, String?>>(emptyMap())
    override val episodeStills: StateFlow<Map<String, String?>> = _episodeStills.asStateFlow()

    private val _randomEpisodeLoading = MutableStateFlow(false)
    override val randomEpisodeLoading: StateFlow<Boolean> = _randomEpisodeLoading.asStateFlow()

    override val focus: MediumComponent.Focus = MediumComponent.Focus.create()

    init {
        val hrefWithLanguage = if (initialLanguage != null) {
            seriesData.toHref(newLanguage = initialLanguage.code)
        } else {
            seriesData.toHref()
        }

        seriesStateMachine.href(hrefWithLanguage)
        // Reset stale episode state from a previous MediumScreen session — the state machine is a
        // singleton and its last state would otherwise trigger unintended activation/watch calls
        // the moment this screen's seriesState first becomes Success.
        launchIO { episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Clear) }
        launchIO { episodes.collectLatest { fetchEpisodeStills(it) } }
        launchIO {
            val locale = settings.language.firstOrNull()?.toTmdbLocale() ?: "de-DE"
            tmdbOverview.value = suspendCatching {
                TMDB.searchSeries(httpClient, tmdbApiKey, seriesData.mainTitle, locale).firstOrNull()?.overview
            }.getOrNull()
        }
    }

    private suspend fun fetchEpisodeStills(list: Collection<Series.Episode>) {
        val season = seriesData.season
        if (season == null || list.isEmpty()) {
            _episodeStills.value = emptyMap()
            return
        }

        val locale = initialLanguage?.toTmdbLocale() ?: "de-DE"
        val tvId = suspendCatching {
            TMDB.resolveTvId(httpClient, tmdbApiKey, seriesData.mainTitle, locale)
        }.getOrNull()
        if (tvId == null) {
            _episodeStills.value = emptyMap()
            return
        }

        _episodeStills.value = coroutineScope {
            list.mapNotNull { episode -> episode.convertedNumber?.let { episode.href to it } }
                .map { (href, number) ->
                    async {
                        href to suspendCatching {
                            TMDB.tvEpisodeStill(httpClient, tmdbApiKey, tvId, season, number, locale)
                        }.getOrNull()
                    }
                }.awaitAll().toMap()
        }
    }

    @Composable
    override fun render() {
        val haze = remember { HazeState() }

        CompositionLocalProvider(
            LocalHaze provides haze
        ) {
            onRenderWithScheme(initialSeriesData) {
                MediumScreen(this, it)
            }
        }
    }

    override fun back() {
        onBack()
    }

    override fun season(value: Series.Season) {
        seriesStateMachine.href(seriesData.toHref(newSeason = value.value))
    }

    override fun language(value: Series.Language) {
        seriesStateMachine.href(seriesData.toHref(newLanguage = value.value))
    }

    override fun episode(episode: Series.Episode) {
        launchIO {
            val device = K2Kast.connectedDevice
            if (device != null) {
                K2Kast.watch(episode, device)
            } else {
                val languageValue = successState.firstOrNull()?.series?.currentLanguage?.value
                episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Load(episode, languageValue))
            }
        }
    }

    override fun randomEpisode() {
        if (!_randomEpisodeLoading.compareAndSet(expect = false, update = true)) return

        launchIO {
            try {
                val series = successState.firstOrNull()?.series ?: return@launchIO
                // Load every season, not just the selected one, so the pick is not limited to it.
                val episodes = if (series.seasons.isEmpty()) {
                    series.episodes
                } else {
                    coroutineScope {
                        series.seasons.map { season ->
                            async {
                                val href = seriesData.toHref(newSeason = season.value)
                                suspendCatching {
                                    SerienStream.series(httpClient, href) ?: BSNetwork.series(httpClient, href)
                                }.getOrNull()?.episodes.orEmpty()
                            }
                        }.awaitAll().flatten()
                    }
                }

                // ponytail: refetches every season per tap, cache per series if it feels slow
                episodes.filter { it.hoster.isNotEmpty() }.randomOrNull()?.let { episode(it) }
            } finally {
                _randomEpisodeLoading.value = false
            }
        }
    }

    override fun watch(
        series: Series,
        episode: Series.Episode,
        streams: ImmutableCollection<DirectLink>
    ) {
        launchIO {
            episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Clear)

            withMainContext {
                onWatch(series, episode, streams)
            }
        }
    }

    override fun activate(series: Series, episode: Series.Episode) {
        launchIO {
            episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Clear)
            withMainContext {
                dialogNavigation.activate(DialogConfig.Activate(series, episode))
            }
        }
    }

    override fun tryLocalCacheOrActivate(series: Series, episode: Series.Episode) {
        launchIO {
            val languageValue = series.currentLanguage?.value
            val hosterHrefs = episode.hoster.map { BSUtil.languageKey(it.href, languageValue) }
            Napier.d("Cache.lookup hrefs=$hosterHrefs", tag = "EpisodeCache")
            val localUrls = database.activatedHosterUrls(hosterHrefs)
            Napier.d("Cache.lookup results=$localUrls", tag = "EpisodeCache")
            if (localUrls.isNotEmpty()) {
                episodeStateMachine.dispatchIgnoreCollect(EpisodeAction.Clear)
                withMainContext {
                    onActivate(series, episode, localUrls.first(), series.currentLanguage?.value)
                }
            } else {
                activate(series, episode)
            }
        }
    }

    override fun setFavorite(series: Series) {
        database.setSeriesFavorite(series)
    }

    override fun unsetFavorite(series: Series) {
        database.unsetSeriesFavorite(series)
    }

    override fun watched(series: Series, episode: Series.Episode) {
        database.insertEpisodeOrIgnore(episode, series)
        database.setEpisodeWatched(episode)
    }

    override fun unwatched(series: Series, episode: Series.Episode) {
        database.insertEpisodeOrIgnore(episode, series)
        database.setEpisodeUnwatched(episode)
    }
}