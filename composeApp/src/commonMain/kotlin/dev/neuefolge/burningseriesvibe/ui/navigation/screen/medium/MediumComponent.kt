package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import dev.neuefolge.burningseriesvibe.database.CombinedEpisode
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
import dev.neuefolge.burningseriesvibe.network.state.SeriesState
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.datlag.kast.Device
import dev.datlag.kast.DeviceType
import dev.datlag.kast.Kast
import dev.datlag.kast.UnselectReason
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.settings.model.Language
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MediumComponent : Component {
    val seriesData: SeriesData
    val initialIsAnime: Boolean

    val seriesState: StateFlow<SeriesState>
    val seriesTitle: Flow<String>
    val seriesSubTitle: Flow<String?>
    val seriesCover: Flow<String?>
    val seriesInfo: Flow<ImmutableCollection<Series.Info>>
    val seriesSeason: Flow<Series.Season?>
    val seriesSeasonList: Flow<ImmutableCollection<Series.Season>>
    val seriesLanguage: Flow<Series.Language?>
    val seriesLanguageList: Flow<ImmutableCollection<Series.Language>>
    val seriesDescription: Flow<String>
    val appLanguage: StateFlow<Language?>
    val seriesIsAnime: Flow<Boolean>
    val combinedEpisodes: Flow<ImmutableCollection<CombinedEpisode>>
    val nextCombinedEpisode: Flow<CombinedEpisode?>
    val episodeStills: StateFlow<Map<String, String?>>

    val episodeState: StateFlow<EpisodeState>
    val randomEpisodeLoading: StateFlow<Boolean>

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>>

    val isFavorite: StateFlow<Boolean>

    val focus: Focus

    fun back()
    fun season(value: Series.Season)
    fun language(value: Series.Language)
    fun episode(episode: Series.Episode)
    fun randomEpisode()
    fun episode(combinedEpisode: CombinedEpisode) = episode(combinedEpisode.default)
    fun watched(series: Series, episode: Series.Episode)
    fun watched(series: Series, combinedEpisode: CombinedEpisode) = watched(series, combinedEpisode.default)
    fun unwatched(series: Series, episode: Series.Episode)
    fun unwatched(series: Series, combinedEpisode: CombinedEpisode) = unwatched(series, combinedEpisode.default)
    fun activate(series: Series, episode: Series.Episode)
    fun activate(series: Series, episode: CombinedEpisode) = activate(series, episode.default)
    fun tryLocalCacheOrActivate(series: Series, episode: Series.Episode)
    fun tryLocalCacheOrActivate(series: Series, episode: CombinedEpisode) = tryLocalCacheOrActivate(series, episode.default)
    fun setFavorite(series: Series)
    fun unsetFavorite(series: Series)
    fun watch(
        series: Series,
        episode: Series.Episode,
        streams: ImmutableCollection<DirectLink>
    )

    data class Focus(
        val seasonAndLanguageButtons: FocusRequester,
        val floatingActionButton: FocusRequester,
        val descriptionExtender: FocusRequester
    ) {
        companion object {
            @OptIn(ExperimentalComposeUiApi::class)
            fun create(): Focus {
                val (sl, fab, desc) = FocusRequester.createRefs()

                return Focus(
                    seasonAndLanguageButtons = sl,
                    floatingActionButton = fab,
                    descriptionExtender = desc
                )
            }
        }
    }

    sealed interface Device {
        val icon: ImageVector
        val name: String
        val selected: Boolean

        fun select()

        data class Chrome(
            private val device: dev.datlag.kast.Device,
            override val icon: ImageVector = when (device.type) {
                is DeviceType.TV -> Icons.Rounded.Tv
                is DeviceType.SPEAKER -> Icons.Rounded.Speaker
                else -> Icons.Rounded.Devices
            },
            override val name: String = device.name,
            override val selected: Boolean = device.isSelected
        ) : Device {
            override fun select() {
                if (selected) {
                    Kast.unselect(UnselectReason.disconnected)
                } else {
                    K2Kast.disconnect()
                    Kast.select(device)
                }
            }
        }

        data class K2K(
            private val device: K2Kast.Device,
            override val icon: ImageVector = Icons.Rounded.Warning,
            override val name: String = "${device.name} (Experimental)",
            override val selected: Boolean = device.selected
        ) : Device {
            override fun select() {
                if (selected) {
                    K2Kast.disconnect()
                } else {
                    Kast.unselect(UnselectReason.disconnected)
                    K2Kast.connect(device)
                }
            }
        }
    }
}