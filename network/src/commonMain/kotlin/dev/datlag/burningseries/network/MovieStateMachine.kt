package dev.datlag.burningseries.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.datlag.burningseries.firebase.FirebaseFactory
import dev.datlag.burningseries.network.state.MovieAction
import dev.datlag.burningseries.network.state.MovieState
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class MovieStateMachine(
    private val client: HttpClient,
    private val crashlytics: FirebaseFactory.Crashlytics?,
) : FlowReduxStateMachine<MovieState, MovieAction>(
    initialState = MovieState.None
) {

    var currentState: MovieState = MovieState.None
        private set

    init {
        spec {
            inState<MovieState> {
                onEnterEffect { currentState = it }
                on<MovieAction.Search> { action, state ->
                    state.override { MovieState.Loading(action.query) }
                }
            }
            inState<MovieState.Loading> {
                onEnter { state ->
                    val query = state.snapshot.query
                    val movies = suspendCatching {
                        coroutineScope {
                            ALL_MOVIE_SCRAPERS.map { scraper ->
                                async {
                                    suspendCatching { scraper.search(client, query) }
                                        .getOrElse { emptyList() }
                                }
                            }.awaitAll()
                        }.flatten()
                    }.getOrElse { emptyList() }

                    state.override {
                        if (movies.isEmpty()) {
                            MovieState.Failure(query, null)
                        } else {
                            MovieState.Success(query, movies.toImmutableList())
                        }
                    }
                }
            }
            inState<MovieState.Failure> {
                onEnterEffect { crashlytics?.log(it.throwable) }
                on<MovieAction.Retry> { _, state ->
                    state.override { MovieState.Loading(state.snapshot.query) }
                }
            }
        }
    }
}
