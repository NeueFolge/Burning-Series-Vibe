package dev.neuefolge.burningseriesvibe.network.state

import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import kotlinx.collections.immutable.ImmutableList

sealed interface MovieState {

    val isLoading: Boolean
        get() = this is Loading

    data object None : MovieState

    data class Loading(val query: String, val language: String = "de-DE") : MovieState

    sealed interface PostLoading : MovieState

    data class Success(
        val query: String,
        val movies: ImmutableList<TmdbMovie>
    ) : PostLoading

    data class Failure(
        val query: String,
        val language: String = "de-DE",
        internal val throwable: Throwable?
    ) : PostLoading
}

sealed interface MovieAction {
    data class Search(val query: String, val language: String = "de-DE") : MovieAction
    data object Retry : MovieAction
}
