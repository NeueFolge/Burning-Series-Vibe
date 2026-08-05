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
class TmdbSeriesHomeStateMachine(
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
                    val trending = suspendCatching { TMDB.trendingSeries(client, apiKey) }.getOrNull().orEmpty()
                    val topRated = suspendCatching { TMDB.topRatedSeries(client, apiKey) }.getOrNull().orEmpty()
                    val popular = suspendCatching { TMDB.popularSeries(client, apiKey) }.getOrNull().orEmpty()

                    state.override {
                        if (trending.isEmpty() && topRated.isEmpty() && popular.isEmpty()) {
                            TmdbMovieHomeState.Failure(null)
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
