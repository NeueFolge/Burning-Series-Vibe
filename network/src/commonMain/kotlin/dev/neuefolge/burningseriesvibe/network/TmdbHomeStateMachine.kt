package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeAction
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeState
import dev.datlag.tooling.async.suspendCatching
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class TmdbHomeStateMachine(
    private val crashlytics: FirebaseFactory.Crashlytics?,
    private val fetchTrending: suspend (language: String) -> List<TmdbMovie>,
    private val fetchTopRated: suspend (language: String) -> List<TmdbMovie>,
    private val fetchPopular: suspend (language: String) -> List<TmdbMovie>
) : FlowReduxStateMachine<TmdbMovieHomeState, TmdbMovieHomeAction>(
    initialState = TmdbMovieHomeState.Loading
) {

    private var currentLanguage: String = "de-DE"

    init {
        spec {
            inState<TmdbMovieHomeState> {
                on<TmdbMovieHomeAction.Load> { action, state ->
                    currentLanguage = action.language
                    state.override { TmdbMovieHomeState.Loading }
                }
            }
            inState<TmdbMovieHomeState.Loading> {
                onEnter { state ->
                    val lang = currentLanguage
                    val trendingResult = suspendCatching { fetchTrending(lang) }
                    val topRatedResult = suspendCatching { fetchTopRated(lang) }
                    val popularResult = suspendCatching { fetchPopular(lang) }
                    val trending = trendingResult.getOrNull().orEmpty()
                    val topRated = topRatedResult.getOrNull().orEmpty()
                    val popular = popularResult.getOrNull().orEmpty()

                    state.override {
                        if (trending.isEmpty() && topRated.isEmpty() && popular.isEmpty()) {
                            val error = trendingResult.exceptionOrNull()
                                ?: topRatedResult.exceptionOrNull()
                                ?: popularResult.exceptionOrNull()
                            TmdbMovieHomeState.Failure(error)
                        } else {
                            TmdbMovieHomeState.Success(
                                trending = trending.toImmutableList(),
                                topRated = topRated.toImmutableList(),
                                popular = popular.toImmutableList()
                            )
                        }
                    }
                }
            }
            inState<TmdbMovieHomeState.Failure> {
                onEnterEffect { crashlytics?.log(it.throwable) }
                on<TmdbMovieHomeAction.Retry> { _, state ->
                    state.override { TmdbMovieHomeState.Loading }
                }
            }
        }
    }
}
