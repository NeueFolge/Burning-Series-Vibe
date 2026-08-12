package dev.datlag.burningseries.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.datlag.burningseries.firebase.FirebaseFactory
import dev.datlag.burningseries.network.state.MovieStreamAction
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.skeo.Skeo
import io.ktor.client.HttpClient
import io.ktor.http.Url as KtorUrl
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class MovieStreamStateMachine(
    private val client: HttpClient,
    private val crashlytics: FirebaseFactory.Crashlytics?,
) : FlowReduxStateMachine<MovieStreamState, MovieStreamAction>(
    initialState = MovieStreamState.None
) {

    var currentState: MovieStreamState = MovieStreamState.None
        private set

    init {
        spec {
            inState<MovieStreamState> {
                onEnterEffect { currentState = it }
                on<MovieStreamAction.Load> { action, state ->
                    state.override { MovieStreamState.Loading(action.movie) }
                }
                on<MovieStreamAction.LoadByTitle> { action, state ->
                    state.override { MovieStreamState.SearchingByTitle(action.title) }
                }
                on<MovieStreamAction.LoadFromSource> { action, state ->
                    state.override { MovieStreamState.SearchingByTitleFromSource(action.title, action.source) }
                }
                on<MovieStreamAction.Clear> { _, state ->
                    state.override { MovieStreamState.None }
                }
            }
            inState<MovieStreamState.SearchingByTitle> {
                onEnter { state ->
                    val title = state.snapshot.title
                    val movies = suspendCatching {
                        coroutineScope {
                            ALL_MOVIE_SCRAPERS.map { scraper ->
                                async {
                                    suspendCatching { scraper.search(client, title) }
                                        .getOrElse { emptyList() }
                                }
                            }.awaitAll()
                        }.flatten()
                    }.getOrElse { emptyList() }

                    val firstMovie = movies.firstOrNull()
                    state.override {
                        if (firstMovie == null) {
                            MovieStreamState.Failure(null, null)
                        } else {
                            MovieStreamState.Loading(firstMovie)
                        }
                    }
                }
            }
            inState<MovieStreamState.SearchingByTitleFromSource> {
                onEnter { state ->
                    val title = state.snapshot.title
                    val source = state.snapshot.source
                    val scraper = ALL_MOVIE_SCRAPERS.find { it.source == source }
                    if (scraper == null) {
                        return@onEnter state.override { MovieStreamState.Failure(null, null) }
                    }
                    val movies = suspendCatching {
                        scraper.search(client, title)
                    }.getOrElse { emptyList() }
                    val firstMovie = movies.firstOrNull()
                    state.override {
                        if (firstMovie == null) MovieStreamState.Failure(null, null)
                        else MovieStreamState.Loading(firstMovie)
                    }
                }
            }
            inState<MovieStreamState.Loading> {
                onEnter { state ->
                    val movie = state.snapshot.movie
                    val scraper = ALL_MOVIE_SCRAPERS.find { it.source == movie.source } ?: Streamkiste
                    val streamUrls = suspendCatching {
                        scraper.streams(client, movie.id)
                    }.getOrElse { emptyList() }

                    if (streamUrls.isEmpty()) {
                        return@onEnter state.override { MovieStreamState.Failure(movie, null) }
                    }

                    val directLinks = suspendCatching {
                        coroutineScope {
                            streamUrls.map { url ->
                                async {
                                    val host = try { KtorUrl(url).host.removePrefix("www.") } catch (e: Exception) { null }
                                    Skeo.resolveStreams(url, client).map { DirectLink(it, provider = host) }
                                }
                            }.awaitAll()
                        }.flatten()
                    }.getOrElse { emptyList() }

                    state.override {
                        if (directLinks.isEmpty()) {
                            MovieStreamState.Failure(movie, null, streamUrls.toImmutableList())
                        } else {
                            MovieStreamState.Success(movie, directLinks.toImmutableSet())
                        }
                    }
                }
            }
            inState<MovieStreamState.Failure> {
                onEnterEffect { it.throwable?.let { t -> crashlytics?.log(t) } }
                on<MovieStreamAction.Retry> { action, state ->
                    state.override { MovieStreamState.Loading(action.movie) }
                }
            }
        }
    }
}
