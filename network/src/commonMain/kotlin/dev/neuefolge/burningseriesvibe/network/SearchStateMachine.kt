package dev.neuefolge.burningseriesvibe.network

import com.freeletics.flowredux.dsl.FlowReduxStateMachine
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.model.SearchItem
import dev.neuefolge.burningseriesvibe.model.TmdbMovie
import dev.neuefolge.burningseriesvibe.model.algorithm.JaroWinkler
import dev.neuefolge.burningseriesvibe.network.state.SearchAction
import dev.neuefolge.burningseriesvibe.network.state.SearchState
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.tooling.safeSubSet
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@OptIn(ExperimentalCoroutinesApi::class)
class SearchStateMachine(
    private val client: HttpClient,
    private val apiKey: String,
    private val crashlytics: FirebaseFactory.Crashlytics?
) : FlowReduxStateMachine<SearchState, SearchAction>(
    initialState = currentState
) {

    var currentState: SearchState
        get() = Companion.currentState
        private set(value) {
            Companion.currentState = value
        }

    init {
        spec {
            inState<SearchState> {
                onEnterEffect {
                    currentState = it
                }
            }
            inState<SearchState.Loading> {
                onEnter { state ->
                    val result = suspendCatching {
                        val ssResult = SerienStream.search(client)
                        if (ssResult.isEmpty()) BurningSeries.search(client) else ssResult
                    }

                    state.override {
                        SearchState.fromResult(result)
                    }
                }
            }
            inState<SearchState.Failure> {
                onEnterEffect {
                    crashlytics?.log(it.throwable)
                }
                on<SearchAction.Retry> { _, state ->
                    state.override { SearchState.Loading }
                }
            }
            inState<SearchState.Success> {
                on<SearchAction.Query> { action, state ->
                    val tmdbRaw = if (action.query.isNullOrBlank()) {
                        emptyList()
                    } else {
                        coroutineScope {
                            listOf(action.language, otherLanguage(action.language)).map { lang ->
                                async {
                                    suspendCatching {
                                        TMDB.searchSeries(client, apiKey, action.query, lang)
                                    }.getOrElse { emptyList() }
                                }
                            }.awaitAll().flatten()
                        }
                    }
                    val matchedByTmdb = tmdbRaw.associateWith { matchTmdbTitle(state.snapshot.allItems, it) }
                    val unmatchedTmdb = matchedByTmdb.filterValues { it == null }.keys
                        .distinctBy { it.id }
                        .toImmutableSet()

                    val search = if (action.query.isNullOrBlank()) {
                        state.snapshot.allItems
                    } else {
                        val tmdbMatches = matchedByTmdb.values.filterNotNull()
                            .distinct()
                            .toImmutableSet()

                        if (tmdbMatches.isNotEmpty()) tmdbMatches else coroutineScope {
                            state.snapshot.allItems.map {
                                async {
                                    when {
                                        it.title.equals(action.query, ignoreCase = true) -> it to 1.0
                                        it.mainTitle.equals(action.query, ignoreCase = true) -> it to 0.99
                                        it.subTitle.equals(action.query, ignoreCase = true) -> it to 0.96
                                        it.title.startsWith(action.query, ignoreCase = true) -> it to 0.95
                                        it.title.contains(action.query, ignoreCase = true) -> it to 0.9
                                        else -> it to JaroWinkler.distance(it.title, action.query)
                                    }
                                }
                            }.awaitAll().filter {
                                it.second > 0.85
                            }.sortedByDescending { it.second }.map { it.first }.toImmutableSet()
                        }
                    }

                    val filteredItems = if (action.genres.isEmpty()) {
                        search.safeSubSet(0, 10)
                    } else {
                        search.filter {
                            action.genres.contains(it.genre ?: "")
                        }
                    }

                    state.mutate {
                        copy(
                            queriedItems = filteredItems.toImmutableSet(),
                            unmatchedTmdb = if (action.genres.isEmpty()) unmatchedTmdb else persistentSetOf()
                        )
                    }
                }
            }
        }
    }

    companion object {
        var currentState: SearchState
            get() = StateSaver.searchState
            private set(value) {
                StateSaver.searchState = value
            }

        private fun otherLanguage(language: String): String {
            return if (language.startsWith("en", ignoreCase = true)) "de-DE" else "en-US"
        }

        fun matchTmdbTitle(items: ImmutableSet<SearchItem>, tmdb: TmdbMovie): SearchItem? {
            val candidates = listOf(tmdb.displayTitle, tmdb.originalName, tmdb.originalTitle)
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .distinct()
            if (candidates.isEmpty()) return null

            return candidates.firstNotNullOfOrNull { t ->
                items.find { it.title.trim().lowercase() == t }
                    ?: items.find { item -> item.allTitles.any { it.lowercase().trim() == t } }
            }
        }
    }
}