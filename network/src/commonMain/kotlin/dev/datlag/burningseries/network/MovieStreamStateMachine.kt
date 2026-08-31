package dev.datlag.burningseries.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.datlag.burningseries.network.state.ManualEmbed
import dev.datlag.burningseries.network.state.MovieStreamAction
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.network.state.ResolvedStream
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.skeo.Skeo
import io.ktor.client.HttpClient
import io.ktor.http.Url as KtorUrl
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class MovieStreamStateMachine(
    private val client: HttpClient,
) : FlowReduxStateMachine<MovieStreamState, MovieStreamAction>(
    initialState = MovieStreamState.None
) {

    var currentState: MovieStreamState = MovieStreamState.None
        private set

    init {
        spec {
            inState<MovieStreamState> {
                onEnterEffect { currentState = it }
                on<MovieStreamAction.LoadAll> { action, state ->
                    state.override { MovieStreamState.Searching(action.title, action.sources) }
                }
                on<MovieStreamAction.Clear> { _, state ->
                    state.override { MovieStreamState.None }
                }
            }
            inState<MovieStreamState.Searching> {
                onEnter { state ->
                    val title = state.snapshot.title
                    val scrapers = ALL_MOVIE_SCRAPERS.filter { it.source in state.snapshot.sources }

                    val movieMatches = coroutineScope {
                        scrapers.map { scraper ->
                            async {
                                val movie = suspendCatching { scraper.search(client, title) }
                                    .getOrElse { emptyList() }
                                    .firstOrNull()
                                movie?.let { scraper to it }
                            }
                        }.awaitAll()
                    }.filterNotNull()

                    if (movieMatches.isEmpty()) {
                        return@onEnter state.override { MovieStreamState.Failure(hasAnyMatch = false) }
                    }

                    val results = coroutineScope {
                        movieMatches.map { (scraper, movie) ->
                            async {
                                val embedUrls = suspendCatching { scraper.streams(client, movie.id) }
                                    .getOrElse { emptyList() }

                                val resolved = coroutineScope {
                                    embedUrls.map { url ->
                                        async {
                                            val host = suspendCatching {
                                                KtorUrl(url).host.removePrefix("www.")
                                            }.getOrNull()
                                            suspendCatching { Skeo.resolveStreams(url, client) }
                                                .getOrElse { emptyList() }
                                                .map { resolvedUrl ->
                                                    ResolvedStream(
                                                        source = scraper.source,
                                                        host = host,
                                                        link = DirectLink(resolvedUrl, provider = host)
                                                    )
                                                }
                                        }
                                    }.awaitAll()
                                }.flatten()

                                val manual = if (resolved.isEmpty()) {
                                    embedUrls.map { ManualEmbed(scraper.source, it) }
                                } else {
                                    emptyList()
                                }

                                resolved to manual
                            }
                        }.awaitAll()
                    }

                    val allResolved = results.flatMap { it.first }
                    val allManual = results.flatMap { it.second }

                    state.override {
                        if (allResolved.isNotEmpty() || allManual.isNotEmpty()) {
                            MovieStreamState.Success(allResolved.toImmutableList(), allManual.toImmutableList())
                        } else {
                            MovieStreamState.Failure(hasAnyMatch = true)
                        }
                    }
                }
            }
        }
    }
}
