package dev.neuefolge.burningseriesvibe.network.state

import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class ResolvedStream(
    val source: String,
    val host: String?,
    val link: DirectLink
)

data class ManualEmbed(
    val source: String,
    val host: String?,
    val url: String
)

sealed interface MovieStreamState {

    data object None : MovieStreamState

    data class Searching(val title: String, val sources: List<String>) : MovieStreamState

    data class Success(
        val streams: ImmutableList<ResolvedStream>,
        val manualEmbeds: ImmutableList<ManualEmbed> = persistentListOf()
    ) : MovieStreamState

    data class Failure(
        val hasAnyMatch: Boolean,
        val manualSites: ImmutableList<ManualEmbed> = persistentListOf()
    ) : MovieStreamState
}

sealed interface MovieStreamAction {
    data class LoadAll(val title: String, val sources: List<String>) : MovieStreamAction
    data object Clear : MovieStreamAction
}
