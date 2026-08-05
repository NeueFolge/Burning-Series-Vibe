package dev.datlag.burningseries.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.datlag.burningseries.firebase.FirebaseFactory
import dev.datlag.burningseries.network.state.TmdbMovieHomeAction
import dev.datlag.burningseries.network.state.TmdbMovieHomeState
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class TmdbMovieHomeStateMachine(
    private val client: HttpClient,
    private val apiKey: String,
    private val crashlytics: FirebaseFactory.Crashlytics?
) : FlowReduxStateMachine<TmdbMovieHomeState, TmdbMovieHomeAction>(
    initialState = TmdbMovieHomeState.Loading
) {

    init {
        spec {
            inState<TmdbMovieHomeState.Loading> {
                onEnter { state ->
                    val result = suspendCatching {
                        coroutineScope {
                            val trending = async { TMDB.trending(client, apiKey) }
                            val topRated = async { TMDB.topRated(client, apiKey) }
                            val popular = async { TMDB.popular(client, apiKey) }
                            Triple(trending.await(), topRated.await(), popular.await())
                        }
                    }
                    state.override {
                        val data = result.getOrNull()
                        if (data == null) {
                            TmdbMovieHomeState.Failure(result.exceptionOrNull())
                        } else {
                            TmdbMovieHomeState.Success(
                                trending = data.first.toImmutableList(),
                                topRated = data.second.toImmutableList(),
                                popular = data.third.toImmutableList()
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
