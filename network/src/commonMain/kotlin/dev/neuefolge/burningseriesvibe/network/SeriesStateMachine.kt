package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.network.state.SeriesAction
import dev.neuefolge.burningseriesvibe.network.state.SeriesState
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class SeriesStateMachine(
    private val client: HttpClient,
    private val crashlytics: FirebaseFactory.Crashlytics?,
) : FlowReduxStateMachine<SeriesState, SeriesAction>(
    initialState = SeriesState.Loading
) {

    var currentState: SeriesState = SeriesState.Loading
        private set

    private val seriesHref: MutableStateFlow<String?> = MutableStateFlow(null)

    init {
        spec {
            inState<SeriesState> {
                onEnterEffect {
                    currentState = it
                }
                collectWhileInState(seriesHref) { href, state ->
                    if (href.isNullOrBlank()) {
                        return@collectWhileInState state.override { SeriesState.Loading }
                    }

                    val result = suspendCatching {
                        SerienStream.series(client, href) ?: BurningSeries.series(client, href)
                    }

                    state.override { SeriesState.fromResult(result) }
                }
            }
            inState<SeriesState.Failure> {
                onEnterEffect {
                    crashlytics?.log(it.throwable)
                }
                onActionEffect<SeriesAction.Retry> { _, _ ->
                    val previous = seriesHref.getAndUpdate { null }
                    seriesHref.update { previous }
                }
            }
        }
    }

    fun href(value: String) {
        seriesHref.update { value }
    }
}