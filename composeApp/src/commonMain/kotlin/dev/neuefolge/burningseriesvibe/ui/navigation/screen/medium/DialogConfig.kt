package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium

import dev.neuefolge.burningseriesvibe.model.Series
import kotlinx.serialization.Serializable

@Serializable
sealed interface DialogConfig {

    @Serializable
    data class Activate(
        val series: Series,
        val episode: Series.Episode
    ) : DialogConfig
}
