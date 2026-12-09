package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.network.common.resolveStreamUrls
import dev.neuefolge.burningseriesvibe.network.common.toDirectLinks
import dev.neuefolge.burningseriesvibe.network.state.EpisodeAction
import dev.neuefolge.burningseriesvibe.network.state.EpisodeState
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
        return resolveStreamUrls(url, client, streamClient)
    }

    private suspend fun selectLanguageUrls(episodeHref: String, languageValue: String?): List<String> {
        val hosters = SerienStream.hosters(client, episodeHref)
        if (hosters.isEmpty()) return SerienStream.streams(client, episodeHref)

        val preferred = hosters.filter { it.languageValue.equals(languageValue, ignoreCase = true) }
        val chosen = preferred.ifEmpty { hosters.filter { it.languageValue == hosters.first().languageValue } }
        return chosen.map { it.url }
    }

    init {
        spec {
            inState<EpisodeState> {
                onEnterEffect {
                    if (firebaseAuth?.isSignedIn != true) {
                        suspendCatching { firebaseAuth?.signInAnonymously() }
                    }
                }
                on<EpisodeAction.Load> { action, state ->
                    state.override { EpisodeState.Loading(action.episode, action.languageValue) }
                }
                on<EpisodeAction.LoadNonSuccess> { action, state ->
                    if (state.snapshot is EpisodeState.SuccessStream) {
                        state.noChange()
                    } else {
                        state.override { EpisodeState.Loading(action.episode, action.languageValue) }
                    }
                }
                on<EpisodeAction.LoadFromHosterUrls> { action, state ->
                    state.override {
                        EpisodeState.SuccessHoster(action.episode, action.hosterUrls)
                    }
                }
                on<EpisodeAction.Clear> { _, state ->
                    state.override { EpisodeState.None }
                }
            }
            inState<EpisodeState.Loading> {
                onEnter { state ->
                    val hosterHrefs = state.snapshot.episode.hoster.map { it.href }

                    // Always try Firebase first — it may have cached embed URLs from a prior activation.
                    // Skipping it for SS episodes was the original bug: SS pages need JS to render the
                    // player, so server-side scraping always returned empty and Firebase was never consulted.
                    // Stored ids carry the language suffix (see activation save in ActivateScreenComponent), so look up the same keys.
                    val firebaseResult = suspendCatching {
                        fireStore?.streams(hosterHrefs.map { BSUtil.languageKey(it, state.snapshot.languageValue) })
                    }
                    val lists = firebaseResult.getOrNull()

                    if (!lists.isNullOrEmpty()) {
                        return@onEnter state.override {
                            EpisodeState.SuccessHoster(
                                episode = state.snapshot.episode,
                                results = lists.toImmutableSet()
                            )
                        }
                    }

                    // Firebase had nothing — fall back to server-side SS page scraping.
                    // This succeeds when the iframe src is in the static HTML (not JS-rendered).
                    val ssHrefs = hosterHrefs.filter { it.contains("staffel-") && it.contains("episode-") }
                    if (ssHrefs.isNotEmpty()) {
                        val redirectUrls = suspendCatching {
                            ssHrefs.flatMap { href -> selectLanguageUrls(href, state.snapshot.languageValue) }
                        }.getOrElse { emptyList() }
                        if (redirectUrls.isNotEmpty()) {
                            val streams = suspendCatching {
                                coroutineScope {
                                    redirectUrls.map { url -> async { resolveStreams(url) } }.awaitAll()
                                }.flatten().toDirectLinks().let(TestVideo::filter)
                            }.getOrElse { emptyList() }

                            if (streams.isNotEmpty()) {
                                return@onEnter state.override {
                                    EpisodeState.SuccessStream(
                                        episode = state.snapshot.episode,
                                        results = streams.toImmutableSet()
                                    )
                                }
                            }
                        }
                    }

                    state.override {
                        EpisodeState.ErrorHoster(
                            throwable = firebaseResult.exceptionOrNull(),
                            episode = state.snapshot.episode,
                            languageValue = state.snapshot.languageValue
                        )
                    }
                }
            }
            inState<EpisodeState.SuccessHoster> {
                onEnter { state ->
                    val streams = suspendCatching {
                        coroutineScope {
                            state.snapshot.results.map { hosterUrl ->
                                async { resolveStreams(hosterUrl) }
                            }.awaitAll()
                        }.flatten().toDirectLinks().let(TestVideo::filter)
                    }.getOrElse { emptyList() }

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

                    val redirectUrls = suspendCatching {
                        ssHrefs.flatMap { href -> selectLanguageUrls(href, state.snapshot.languageValue) }
                    }.getOrElse { emptyList() }

                    if (redirectUrls.isEmpty()) return@onEnter state.noChange()

                    val streams = suspendCatching {
                        coroutineScope {
                            redirectUrls.map { url ->
                                async { resolveStreams(url) }
                            }.awaitAll()
                        }.flatten().toDirectLinks().let(TestVideo::filter)
                    }.getOrElse { emptyList() }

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