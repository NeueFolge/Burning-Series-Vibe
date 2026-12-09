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
import dev.neuefolge.burningseriesvibe.network.OpenSubtitles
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
    private val subtitleDownloadCache = mutableMapOf<Int, String>()

    private val _subtitleTracks = MutableStateFlow<ImmutableList<SubtitleTrack>>(persistentListOf())
    override val subtitleTracks: StateFlow<ImmutableList<SubtitleTrack>> = _subtitleTracks

    private val _selectedSubtitle = MutableStateFlow<ResolvedSubtitle?>(null)
    override val selectedSubtitle: StateFlow<ResolvedSubtitle?> = _selectedSubtitle

    init {
        database.insertEpisodeOrIgnore(
            episode = episode,
            series = series,
        )

        launchIO {
            val tracks = runCatching {
                openSubtitles.search(
                    query = series.title,
                    season = series.currentSeason?.value,
                    episode = episode.convertedNumber
                )
            }.getOrNull() ?: emptyList()

            _subtitleTracks.value = tracks.toImmutableList()

            val persistedLanguage = runCatching { appSettings.subtitleLanguage.first() }.getOrNull()
            val preselect = if (persistedLanguage != null) {
                tracks.firstOrNull { it.language.equals(persistedLanguage, ignoreCase = true) }
            } else {
                val currentLanguage = runCatching { appSettings.language.first() }.getOrNull()
                    ?.toTmdbLocale()?.take(2)
                currentLanguage?.let { code -> tracks.firstOrNull { it.language.equals(code, ignoreCase = true) } }
            }

            if (preselect != null) {
                selectSubtitle(preselect)
            }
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
            launchIO {
                appSettings.setSubtitleLanguage(null)
            }
            return
        }

        launchIO {
            val url = subtitleDownloadCache[track.fileId] ?: runCatching {
                openSubtitles.download(track.fileId)
            }.getOrNull()

            if (url != null) {
                subtitleDownloadCache[track.fileId] = url
                _selectedSubtitle.value = ResolvedSubtitle(track, url)
                appSettings.setSubtitleLanguage(track.language)
            }
        }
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