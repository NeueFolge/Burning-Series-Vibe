package dev.neuefolge.burningseriesvibe.ui.navigation.screen.video

import dev.neuefolge.burningseriesvibe.database.Episode
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.model.ResolvedSubtitle
import dev.neuefolge.burningseriesvibe.model.SubtitleTrack
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface VideoComponent : Component {

    val series: Series
    val episode: Series.Episode
    val streams: ImmutableCollection<DirectLink>
    val startingPos: Long
    val startingLength: Long

    val nextEpisode: Flow<EpisodeState>

    val subtitleTracks: StateFlow<ImmutableList<SubtitleTrack>>
    val selectedSubtitle: StateFlow<ResolvedSubtitle?>
    val subtitleLoggedIn: StateFlow<Boolean>
    val subtitleOffset: StateFlow<Long>

    fun back()
    fun length(value: Long)
    fun progress(value: Long)
    fun ended()
    fun next(episode: Series.Episode, streams: ImmutableCollection<DirectLink>)
    fun selectSubtitle(track: SubtitleTrack?)
    fun changeSubtitleOffset(deltaMs: Long)
    fun loginSubtitles(user: String, pass: String, onResult: (Boolean) -> Unit)
}