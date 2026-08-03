package dev.datlag.burningseries.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.datlag.burningseries.firebase.FirebaseFactory
import dev.datlag.burningseries.network.state.EpisodeAction
import dev.datlag.burningseries.network.state.EpisodeState
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.skeo.Skeo
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeStateMachine(
    private val client: HttpClient,
    private val streamClient: HttpClient?,
    private val firebaseAuth: FirebaseFactory.Auth?,
    private val fireStore: FirebaseFactory.Store?,
    private val crashlytics: FirebaseFactory.Crashlytics?
) : FlowReduxStateMachine<EpisodeState, EpisodeAction>(
    initialState = EpisodeState.None
) {

    private suspend fun resolveStreams(url: String): Set<String> {
        val primary = suspendCatching {
            Skeo.resolveStreams(url, streamClient ?: client)
        }.getOrNull().orEmpty()
        return primary.ifEmpty {
            if (streamClient != null) {
                suspendCatching { Skeo.resolveStreams(url, client) }.getOrNull().orEmpty()
            } else {
                emptySet()
            }
        }
    }

    private fun Collection<String>.toDirectLinks(): List<DirectLink> {
        return Skeo.filterNotSample(this)
            .map { DirectLink(it) }
            .map { it.copy(url = it.url.replace("&amp;", "&")) }
    }

    init {
        spec {
            inState<EpisodeState> {
                onEnterEffect {
                    if (firebaseAuth?.isSignedIn != true) {
                        firebaseAuth?.signInAnonymously()
                    }
                }
                on<EpisodeAction.Load> { action, state ->
                    state.override { EpisodeState.Loading(action.episode) }
                }
                on<EpisodeAction.LoadNonSuccess> { action, state ->
                    if (state.snapshot is EpisodeState.SuccessStream) {
                        state.noChange()
                    } else {
                        state.override { EpisodeState.Loading(action.episode) }
                    }
                }
                on<EpisodeAction.Clear> { _, state ->
                    state.override { EpisodeState.None }
                }
            }
            inState<EpisodeState.Loading> {
                onEnter { state ->
                    val hosterHrefs = state.snapshot.episode.hoster.map { it.href }
                    val ssHrefs = hosterHrefs.filter { it.contains("staffel-") && it.contains("episode-") }

                    if (ssHrefs.isNotEmpty()) {
                        val streams = coroutineScope {
                            ssHrefs.flatMap { SerienStream.streams(client, it) }
                                .map { url -> async { resolveStreams(url) } }
                                .awaitAll()
                        }.flatten().toDirectLinks().let(TestVideo::filter)

                        return@onEnter state.override {
                            if (streams.isEmpty()) {
                                EpisodeState.ErrorStream(throwable = null, episode = state.snapshot.episode)
                            } else {
                                EpisodeState.SuccessStream(episode = state.snapshot.episode, results = streams.toImmutableSet())
                            }
                        }
                    }

                    val firebaseResult = suspendCatching {
                        fireStore?.streams(hosterHrefs)
                    }
                    val lists = firebaseResult.getOrNull()

                    state.override {
                        if (lists.isNullOrEmpty()) {
                            EpisodeState.ErrorHoster(
                                throwable = firebaseResult.exceptionOrNull(),
                                episode = state.snapshot.episode
                            )
                        } else {
                            EpisodeState.SuccessHoster(
                                episode = state.snapshot.episode,
                                results = lists.toImmutableSet()
                            )
                        }
                    }
                }
            }
            inState<EpisodeState.SuccessHoster> {
                onEnter { state ->
                    val streams = coroutineScope {
                        state.snapshot.results.map { hosterUrl ->
                            async { resolveStreams(hosterUrl) }
                        }.awaitAll()
                    }.flatten().toDirectLinks().let(TestVideo::filter)

                    state.override {
                        if (streams.isEmpty()) {
                            EpisodeState.ErrorStream(
                                throwable = null,
                                episode = state.snapshot.episode
                            )
                        } else {
                            EpisodeState.SuccessStream(
                                episode = state.snapshot.episode,
                                results = streams.toImmutableSet()
                            )
                        }
                    }
                }
            }
            inState<EpisodeState.ErrorHoster> {
                onEnterEffect {
                    crashlytics?.log(it.throwable)
                }
                onEnter { state ->
                    val ssHrefs = state.snapshot.episode.hoster
                        .map { it.href }
                        .filter { it.contains("staffel-") && it.contains("episode-") }

                    if (ssHrefs.isEmpty()) return@onEnter state.noChange()

                    val iframeUrls = ssHrefs.flatMap { SerienStream.streams(client, it) }

                    if (iframeUrls.isEmpty()) return@onEnter state.noChange()

                    val streams = coroutineScope {
                        iframeUrls.map { url ->
                            async { resolveStreams(url) }
                        }.awaitAll()
                    }.flatten().toDirectLinks().let(TestVideo::filter)

                    state.override {
                        if (streams.isEmpty()) {
                            EpisodeState.ErrorStream(throwable = null, episode = state.snapshot.episode)
                        } else {
                            EpisodeState.SuccessStream(
                                episode = state.snapshot.episode,
                                results = streams.toImmutableSet()
                            )
                        }
                    }
                }
            }
        }
    }
}