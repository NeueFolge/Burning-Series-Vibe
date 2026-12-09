package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.network.common.resolveStreamUrls
import dev.neuefolge.burningseriesvibe.network.common.toDirectLinks
import dev.neuefolge.burningseriesvibe.network.state.SaveAction
import dev.neuefolge.burningseriesvibe.network.state.SaveState
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class SaveStateMachine(
    private val client: HttpClient,
    private val streamClient: HttpClient?,
    private val firebaseAuth: FirebaseFactory.Auth?,
    private val fireStore: FirebaseFactory.Store?,
    private val crashlytics: FirebaseFactory.Crashlytics?
) : FlowReduxStateMachine<SaveState, SaveAction>(
    initialState = SaveState.None
) {

    init {
        spec {
            inState<SaveState> {
                onEnterEffect {
                    if (firebaseAuth?.isSignedIn != true) {
                        suspendCatching { firebaseAuth?.signInAnonymously() }
                    }
                }
                on<SaveAction.Clear> { _, state ->
                    state.override { SaveState.None }
                }
            }
            inState<SaveState.None> {
                on<SaveAction.Save> { action, state ->
                    state.override { SaveState.Saving(action.episodeHref, action.data) }
                }
            }
            inState<SaveState.Saving> {
                onEnter { state ->
                    val firebaseSaved = suspendCatching {
                        fireStore?.addStream(
                            data = state.snapshot.data.fireStore
                        )
                    }.getOrNull() ?: false

                    val seriesResult = suspendCatching {
                        state.snapshot.episodeHref?.let { href ->
                            SerienStream.series(client, href) ?: BurningSeries.series(client, href)
                        }
                    }
                    val series = seriesResult.getOrNull()

                    val episode = state.snapshot.episodeHref?.let { href ->
                        series?.episodes?.firstOrNull {
                            it.href == href
                        } ?: series?.episodes?.firstOrNull {
                            it.href.equals(href, ignoreCase = true)
                        }
                    }

                    val hosterUrl = state.snapshot.data.url
                    val streams = resolveStreamUrls(hosterUrl, client, streamClient)
                        .toDirectLinks()
                        .let(TestVideo::filter)

                    state.override {
                        if (firebaseSaved) {
                            SaveState.Success(series, episode, streams)
                        } else {
                            SaveState.Error(seriesResult.exceptionOrNull(), series, episode, streams)
                        }
                    }
                }
            }
            inState<SaveState.Success> {
                on<SaveAction.Save> { action, state ->
                    state.override { SaveState.Saving(action.episodeHref, action.data) }
                }
            }
            inState<SaveState.Error> {
                onEnterEffect {
                    crashlytics?.log(it.throwable)
                }
                on<SaveAction.Save> { action, state ->
                    state.override { SaveState.Saving(action.episodeHref, action.data) }
                }
            }
        }
    }
}