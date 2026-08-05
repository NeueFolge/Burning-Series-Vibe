package dev.datlag.burningseries.ui.navigation.screen.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.haze
import dev.datlag.burningseries.LocalHaze
import dev.datlag.burningseries.composeapp.generated.resources.Res
import dev.datlag.burningseries.composeapp.generated.resources.favorites
import dev.datlag.burningseries.network.state.TmdbMovieHomeState
import dev.datlag.burningseries.ui.custom.HorizontalScrollbar
import dev.datlag.burningseries.ui.custom.localScrollbarStyle
import dev.datlag.burningseries.ui.custom.rememberScrollbarAdapter
import dev.datlag.burningseries.ui.navigation.screen.component.HomeCard
import dev.datlag.burningseries.ui.navigation.screen.home.HomeComponent
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.typography
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MovieHomeContent(
    state: TmdbMovieHomeState,
    padding: PaddingValues,
    component: HomeComponent
) {
    val headerPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)
    val movieFavorites = component.movieFavorites.collectAsStateWithLifecycle().value

    when (state) {
        is TmdbMovieHomeState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is TmdbMovieHomeState.Failure -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Filme konnten nicht geladen werden")
                    IconButton(onClick = component::retryMovieHome) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Wiederholen")
                    }
                }
            }
        }
        is TmdbMovieHomeState.Success -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().haze(state = LocalHaze.current),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = padding
            ) {
                if (movieFavorites.isNotEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.padding(headerPadding),
                            text = stringResource(Res.string.favorites),
                            style = dev.datlag.tooling.Platform.typography().headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        Column(
                            modifier = Modifier.fillParentMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LazyRow(
                                state = rowState,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(items = movieFavorites.toImmutableList(), key = { it.id }) {
                                    HomeCard(
                                        movie = it,
                                        modifier = Modifier.width(200.dp).height(280.dp),
                                        onClick = { movie -> component.movieDetail(movie) }
                                    )
                                }
                            }
                            HorizontalScrollbar(
                                adapter = rememberScrollbarAdapter(rowState),
                                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                                style = localScrollbarStyle().copy(
                                    unhoverColor = dev.datlag.tooling.Platform.colorScheme().secondary,
                                    hoverColor = dev.datlag.tooling.Platform.colorScheme().primary
                                )
                            )
                        }
                    }
                }

                if (state.trending.isNotEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.padding(headerPadding),
                            text = "Trending",
                            style = dev.datlag.tooling.Platform.typography().headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        Column(
                            modifier = Modifier.fillParentMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LazyRow(
                                state = rowState,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(items = state.trending, key = { it.id }) {
                                    HomeCard(
                                        movie = it,
                                        modifier = Modifier.width(200.dp).height(280.dp),
                                        onClick = { movie -> component.movieDetail(movie) }
                                    )
                                }
                            }
                            HorizontalScrollbar(
                                adapter = rememberScrollbarAdapter(rowState),
                                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                                style = localScrollbarStyle().copy(
                                    unhoverColor = dev.datlag.tooling.Platform.colorScheme().secondary,
                                    hoverColor = dev.datlag.tooling.Platform.colorScheme().primary
                                )
                            )
                        }
                    }
                }

                if (state.topRated.isNotEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.padding(headerPadding),
                            text = "Allzeit-Favoriten",
                            style = dev.datlag.tooling.Platform.typography().headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        Column(
                            modifier = Modifier.fillParentMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LazyRow(
                                state = rowState,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(items = state.topRated, key = { it.id }) {
                                    HomeCard(
                                        movie = it,
                                        modifier = Modifier.width(200.dp).height(280.dp),
                                        onClick = { movie -> component.movieDetail(movie) }
                                    )
                                }
                            }
                            HorizontalScrollbar(
                                adapter = rememberScrollbarAdapter(rowState),
                                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                                style = localScrollbarStyle().copy(
                                    unhoverColor = dev.datlag.tooling.Platform.colorScheme().secondary,
                                    hoverColor = dev.datlag.tooling.Platform.colorScheme().primary
                                )
                            )
                        }
                    }
                }

                if (state.popular.isNotEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.padding(headerPadding),
                            text = "Empfehlungen",
                            style = dev.datlag.tooling.Platform.typography().headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        val rowState = rememberLazyListState()
                        Column(
                            modifier = Modifier.fillParentMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LazyRow(
                                state = rowState,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(items = state.popular, key = { it.id }) {
                                    HomeCard(
                                        movie = it,
                                        modifier = Modifier.width(200.dp).height(280.dp),
                                        onClick = { movie -> component.movieDetail(movie) }
                                    )
                                }
                            }
                            HorizontalScrollbar(
                                adapter = rememberScrollbarAdapter(rowState),
                                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                                style = localScrollbarStyle().copy(
                                    unhoverColor = dev.datlag.tooling.Platform.colorScheme().secondary,
                                    hoverColor = dev.datlag.tooling.Platform.colorScheme().primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
