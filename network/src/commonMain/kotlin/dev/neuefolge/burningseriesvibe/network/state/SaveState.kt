package dev.neuefolge.burningseriesvibe.network.state

import dev.neuefolge.burningseriesvibe.model.HosterScraping
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection

sealed interface SaveState {
    data object None : SaveState
    data class Saving(val episodeHref: String?, val data: HosterScraping) : SaveState
    data class Success(
        val series: Series?,
        val episode: Series.Episode?,
        val stream: ImmutableCollection<DirectLink>
    ) : SaveState
    data class Error(
        internal val throwable: Throwable?,
        val series: Series?,
        val episode: Series.Episode?,
        val stream: ImmutableCollection<DirectLink>
    ) : SaveState
}

sealed interface SaveAction {
    data object Clear : SaveAction
    data class Save(val episodeHref: String?, val data: HosterScraping) : SaveAction
}