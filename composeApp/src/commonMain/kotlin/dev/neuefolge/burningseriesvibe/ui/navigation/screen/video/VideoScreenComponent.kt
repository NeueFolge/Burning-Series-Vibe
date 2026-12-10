package dev.neuefolge.burningseriesvibe.ui.navigation.screen.video

import androidx.compose.runtime.Composable
import app.cash.sqldelight.coroutines.asFlow
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.database.BurningSeries
import dev.neuefolge.burningseriesvibe.database.Episode
import dev.neuefolge.burningseriesvibe.database.common.episodeLengthOneShot
import dev.neuefolge.burningseriesvibe.database.common.episodeProgress
import dev.neuefolge.burningseriesvibe.database.common.episodeProgressOneShot
import dev.neuefolge.burningseriesvibe.database.common.insertEpisodeOrIgnore
import dev.neuefolge.burningseriesvibe.database.common.updateLength
import dev.neuefolge.burningseriesvibe.database.common.updateProgress
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.network.EpisodeStateMachine
import dev.neuefolge.burningseriesvibe.BuildKonfig
import dev.neuefolge.burningseriesvibe.Sekret
import dev.neuefolge.burningseriesvibe.network.OpenSubtitles
import dev.neuefolge.burningseriesvibe.network.TMDB
import io.ktor.client.HttpClient
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import dev.neuefolge.burningseriesvibe.network.common.dispatchIgnoreCollect
import dev.neuefolge.burningseriesvibe.network.state.EpisodeAction
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.model.ResolvedSubtitle
import dev.neuefolge.burningseriesvibe.model.SubtitleTrack
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withMainContext
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import org.kodein.di.DI
import org.kodein.di.instance
import kotlin.math.max

class VideoScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    override val series: Series,
    override val episode: Series.Episode,
    override val streams: ImmutableCollection<DirectLink>,
    private val onBack: () -> Unit,
    private val onNext: (Series.Episode, ImmutableCollection<DirectLink>) -> Unit
) : VideoComponent, ComponentContext by componentContext {

    private val database by instance<BurningSeries>()
    override val startingPos: Long = max(database.episodeProgressOneShot(episode), 0L)
    override val startingLength: Long = max(database.episodeLengthOneShot(episode), 0L)

    private val episodeState by instance<EpisodeStateMachine>()
    override val nextEpisode: Flow<EpisodeState> = episodeState.state.flowOn(
        context = ioDispatcher()
    )

    private val openSubtitles by instance<OpenSubtitles>()
    private val appSettings by instance<Settings.PlatformAppSettings>()
    private val httpClient by instance<HttpClient>()
    private val subtitleDownloadCache = mutableMapOf<Int, String>()
    private val vttCache = mutableMapOf<Int, String>()

    private val _subtitleOffset = MutableStateFlow(0L)
    override val subtitleOffset: StateFlow<Long> = _subtitleOffset

    private val _subtitleTracks = MutableStateFlow<ImmutableList<SubtitleTrack>>(persistentListOf())
    override val subtitleTracks: StateFlow<ImmutableList<SubtitleTrack>> = _subtitleTracks

    private val _selectedSubtitle = MutableStateFlow<ResolvedSubtitle?>(null)
    override val selectedSubtitle: StateFlow<ResolvedSubtitle?> = _selectedSubtitle

    private val _subtitleLoggedIn = MutableStateFlow(false)
    override val subtitleLoggedIn: StateFlow<Boolean> = _subtitleLoggedIn

    init {
        database.insertEpisodeOrIgnore(
            episode = episode,
            series = series,
        )

        launchIO {
            _subtitleLoggedIn.value = runCatching { appSettings.openSubtitlesCredentials.first() }.getOrNull() != null

            val tmdbId = runCatching {
                val key = Sekret.tmdbApiKey(BuildKonfig.packageName).orEmpty()
                TMDB.resolveTvId(httpClient, key, series.mainTitle)
            }.getOrNull()

            val tracks = runCatching {
                openSubtitles.search(
                    query = series.mainTitle,
                    // the episode href always carries its own season, series.currentSeason may fall back to the first one
                    season = episode.season ?: series.season ?: series.currentSeason?.value,
                    episode = episode.convertedNumber,
                    tmdbId = tmdbId
                )
            }.getOrNull() ?: emptyList()

            _subtitleTracks.value = tracks.toImmutableList()
        }
    }

    override val handlesPIP: Boolean = true
    override val enablePIP: Boolean = true

    @Composable
    override fun render() {
        onRenderWithScheme(series) {
            VideoScreen(this)
        }
    }

    override fun back() {
        onBack()
    }

    override fun ended() {
        var episodeIndex = series.episodes.indexOf(episode)
        if (episodeIndex == -1) {
            episodeIndex = series.episodes.indexOfFirst { it.href == episode.href }
        }

        if (episodeIndex > -1) {
            val nextEpisode = series.episodes.toList().getOrNull(episodeIndex + 1)

            if (nextEpisode != null) {
                launchIO {
                    episodeState.dispatchIgnoreCollect(EpisodeAction.LoadNonSuccess(nextEpisode))
                }
            }
        }
    }

    override fun length(value: Long) {
        if (value > 0) {
            database.updateLength(value, episode)
        }
    }

    override fun progress(value: Long) {
        if (value > 0) {
            database.updateProgress(value, episode)
        }
    }

    override fun selectSubtitle(track: SubtitleTrack?) {
        if (track == null) {
            _selectedSubtitle.value = null
            return
        }

        launchIO {
            val url = subtitleDownloadCache[track.fileId] ?: download(track.fileId)

            if (url != null) {
                subtitleDownloadCache[track.fileId] = url
                _selectedSubtitle.value = ResolvedSubtitle(track, withOffset(track, url, _subtitleOffset.value) ?: url)
            }
        }
    }

    override fun changeSubtitleOffset(deltaMs: Long) {
        val track = _selectedSubtitle.value?.track ?: return
        _subtitleOffset.value += deltaMs

        launchIO {
            val url = subtitleDownloadCache[track.fileId] ?: return@launchIO
            withOffset(track, url, _subtitleOffset.value)?.let {
                _selectedSubtitle.value = ResolvedSubtitle(track, it)
            }
        }
    }

    // Offset 0 keeps the original link (needed for casting), otherwise the shifted file is inlined as data URI.
    @OptIn(ExperimentalEncodingApi::class)
    private suspend fun withOffset(track: SubtitleTrack, url: String, offsetMs: Long): String? {
        if (offsetMs == 0L) {
            return url
        }
        val vtt = vttCache[track.fileId] ?: openSubtitles.fetch(url)?.also { vttCache[track.fileId] = it } ?: return null
        return "data:text/vtt;base64," + Base64.encode(OpenSubtitles.shiftVtt(vtt, offsetMs).encodeToByteArray())
    }

    override fun loginSubtitles(user: String, pass: String, onResult: (Boolean) -> Unit) {
        launchIO {
            val success = runCatching { openSubtitles.login(user, pass) }.getOrDefault(false)
            if (success) {
                appSettings.setOpenSubtitlesCredentials(user, pass)
            }
            _subtitleLoggedIn.value = success || _subtitleLoggedIn.value
            withMainContext {
                onResult(success)
            }
        }
    }

    // First try uses the cached token, then (re-)login with the stored credentials and retry once.
    private suspend fun download(fileId: Int): String? {
        runCatching { openSubtitles.download(fileId) }.getOrNull()?.let { return it }

        val (user, pass) = runCatching { appSettings.openSubtitlesCredentials.first() }.getOrNull() ?: return null
        val loggedIn = runCatching { openSubtitles.login(user, pass) }.getOrNull() ?: return null // null = network error
        if (!loggedIn) {
            // stored credentials no longer valid, ask again
            appSettings.setOpenSubtitlesCredentials(null, null)
            _subtitleLoggedIn.value = false
            return null
        }
        return runCatching { openSubtitles.download(fileId) }.getOrNull()
    }

    override fun next(episode: Series.Episode, streams: ImmutableCollection<DirectLink>) {
        launchIO {
            episodeState.dispatchIgnoreCollect(EpisodeAction.Clear)
            withMainContext {
                onNext(episode, streams)
            }
        }
    }
}