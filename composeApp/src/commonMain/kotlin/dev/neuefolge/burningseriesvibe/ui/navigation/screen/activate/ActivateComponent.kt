package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.network.state.SaveState
import dev.neuefolge.burningseriesvibe.ui.navigation.Component
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.coroutines.flow.StateFlow

interface ActivateComponent : Component {
    val episode: Series.Episode
    val cachedEmbedUrl: String?
    val languageValue: String?
    val autoWatch: Boolean
    val saveState: StateFlow<SaveState>

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>>

    fun back()
    fun onScraped(episodeHref: String?, data: String?)
    fun onStreamFound(url: String, headers: Map<String, String> = emptyMap())
    fun onEmbedFound(url: String)
    fun success(
        series: Series?,
        episode: Series.Episode?,
        stream: ImmutableCollection<DirectLink>
    )
    fun error(
        series: Series?,
        episode: Series.Episode?,
        stream: ImmutableCollection<DirectLink>
    )
}