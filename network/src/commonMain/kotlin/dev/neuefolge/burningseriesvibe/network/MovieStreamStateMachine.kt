package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.network.state.ManualEmbed
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamAction
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamState
import dev.neuefolge.burningseriesvibe.network.state.ResolvedStream
import dev.datlag.tooling.async.suspendCatching
import dev.neuefolge.burningseriesvibe.model.DirectLink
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
                    val manualSites = ALL_MOVIE_SITES
                        .filter { it.source in state.snapshot.sources }
                        .map { ManualEmbed(it.source, null, it.browseUrl(title)) }
                        .toImmutableList()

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
                        return@onEnter state.override {
                            MovieStreamState.Failure(hasAnyMatch = false, manualSites = manualSites)
                        }
                    }

                    val outcomes = coroutineScope {
                        movieMatches.map { (scraper, movie) ->
                            async {
                                val embedUrls = suspendCatching { scraper.streams(client, movie.id) }
                                    .getOrElse { emptyList() }
                                embedUrls.map { url ->
                                    async { resolveEmbed(client, scraper.source, url) }
                                }.awaitAll()
                            }
                        }.awaitAll().flatten()
                    }

                    val allResolved = outcomes.flatMap { it.streams }.distinctBy { it.link.url }
                    val allManual = outcomes.mapNotNull { it.manual }

                    state.override {
                        if (allResolved.isNotEmpty() || allManual.isNotEmpty()) {
                            MovieStreamState.Success(allResolved.toImmutableList(), allManual.toImmutableList())
                        } else {
                            MovieStreamState.Failure(hasAnyMatch = true, manualSites = manualSites)
                        }
                    }
                }
            }
        }
    }

    private data class EmbedOutcome(val streams: List<ResolvedStream>, val manual: ManualEmbed?)

    private suspend fun resolveEmbed(client: HttpClient, source: String, url: String): EmbedOutcome {
        val host = suspendCatching { KtorUrl(url).host.removePrefix("www.") }.getOrNull()
        val resolved = suspendCatching { Skeo.resolveStreams(url, client) }.getOrElse { emptyList() }
        return if (resolved.isEmpty()) {
            EmbedOutcome(emptyList(), ManualEmbed(source, host, url))
        } else {
            EmbedOutcome(
                streams = resolved.map { ResolvedStream(source, host, DirectLink(it, provider = host)) },
                manual = null
            )
        }
    }
}
