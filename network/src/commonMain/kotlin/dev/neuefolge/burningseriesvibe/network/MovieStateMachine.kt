package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.network.state.MovieAction
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class MovieStateMachine(
    private val client: HttpClient,
    private val apiKey: String,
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
                    state.override { MovieState.Loading(action.query, action.language) }
                }
            }
            inState<MovieState.Loading> {
                onEnter { state ->
                    val query = state.snapshot.query
                    val result = suspendCatching {
                        TMDB.searchMovies(client, apiKey, query, state.snapshot.language)
                    }
                    val movies = result.getOrElse { emptyList() }

                    state.override {
                        if (movies.isEmpty()) {
                            MovieState.Failure(query, state.snapshot.language, result.exceptionOrNull())
                        } else {
                            MovieState.Success(query, movies.toImmutableList())
                        }
                    }
                }
            }
            inState<MovieState.Failure> {
                onEnterEffect { crashlytics?.log(it.throwable) }
                on<MovieAction.Retry> { _, state ->
                    state.override { MovieState.Loading(state.snapshot.query, state.snapshot.language) }
                }
            }
        }
    }
}
