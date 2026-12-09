package dev.neuefolge.burningseriesvibe.network.state

import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

sealed interface TmdbMovieHomeState {

    data object Loading : TmdbMovieHomeState

    data class Success(
        val trending: ImmutableList<TmdbMovie>,
        val topRated: ImmutableList<TmdbMovie>,
        val popular: ImmutableList<TmdbMovie>
    ) : TmdbMovieHomeState

    data class Failure(val throwable: Throwable?) : TmdbMovieHomeState
}

sealed interface TmdbMovieHomeAction {
    data object Retry : TmdbMovieHomeAction
    data class Load(val language: String) : TmdbMovieHomeAction
}
