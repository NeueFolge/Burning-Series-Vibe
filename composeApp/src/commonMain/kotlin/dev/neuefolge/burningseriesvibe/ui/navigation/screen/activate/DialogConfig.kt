package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.serialization.Serializable

@Serializable
sealed interface DialogConfig {

    @Serializable
    data class Success(
        val series: Series?,
        val episode: Series.Episode?,
        val stream: ImmutableCollection<DirectLink>
    ) : DialogConfig

    @Serializable
    data class Error(
        val series: Series?,
        val episode: Series.Episode?,
        val stream: ImmutableCollection<DirectLink>
    ) : DialogConfig
}