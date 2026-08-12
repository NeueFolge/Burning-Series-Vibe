package dev.datlag.burningseries.network.state

import dev.datlag.burningseries.model.Movie
import dev.datlag.burningseries.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

sealed interface MovieStreamState {

    data object None : MovieStreamState

    sealed interface MovieHolder : MovieStreamState {
        val movie: Movie
    }

    data class SearchingByTitle(val title: String) : MovieStreamState

    data class SearchingByTitleFromSource(
        val title: String,
        val source: String
    ) : MovieStreamState

    data class Loading(override val movie: Movie) : MovieHolder

    data class Success(
        override val movie: Movie,
        val streams: ImmutableCollection<DirectLink>
    ) : MovieHolder

    data class Failure(
        val movie: Movie?,
        internal val throwable: Throwable?,
        val embedUrls: ImmutableList<String> = persistentListOf()
    ) : MovieStreamState
}

sealed interface MovieStreamAction {
    data class Load(val movie: Movie) : MovieStreamAction
    data class LoadByTitle(val title: String) : MovieStreamAction
    data class LoadFromSource(val title: String, val source: String) : MovieStreamAction
    data object Clear : MovieStreamAction
    data class Retry(val movie: Movie) : MovieStreamAction
}
