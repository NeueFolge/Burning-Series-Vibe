package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.haze
import dev.neuefolge.burningseriesvibe.LocalHaze
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.all_time_favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.recommendations
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.retry
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.movies_load_failed
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.trending
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeState
import dev.neuefolge.burningseriesvibe.ui.custom.MediaSize
import dev.neuefolge.burningseriesvibe.ui.custom.mediaRail
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.component.HomeCard
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.HomeComponent
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MovieHomeContent(
    state: TmdbMovieHomeState,
    padding: PaddingValues,
    component: HomeComponent
) {
    val movieFavorites = component.movieFavorites.collectAsStateWithLifecycle().value
    val posterModifier = Modifier.width(MediaSize.posterWidth).height(MediaSize.posterHeight)
    val favoritesTitle = stringResource(Res.string.favorites)
    val trendingTitle = stringResource(Res.string.trending)
    val allTimeFavoritesTitle = stringResource(Res.string.all_time_favorites)
    val recommendationsTitle = stringResource(Res.string.recommendations)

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
                    Text(stringResource(Res.string.movies_load_failed))
                    IconButton(onClick = component::retryMovieHome) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = stringResource(Res.string.retry))
                    }
                }
            }
        }
        is TmdbMovieHomeState.Success -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().haze(state = LocalHaze.current),
                contentPadding = padding
            ) {
                mediaRail(
                    key = "movie-favorites",
                    title = favoritesTitle,
                    items = movieFavorites.toImmutableList(),
                    itemKey = { it.id }
                ) {
                    HomeCard(movie = it, modifier = posterModifier, onClick = { movie -> component.movieDetail(movie) })
                }
                mediaRail(
                    key = "movie-trending",
                    title = trendingTitle,
                    items = state.trending,
                    itemKey = { it.id }
                ) {
                    HomeCard(movie = it, modifier = posterModifier, onClick = { movie -> component.movieDetail(movie) })
                }
                mediaRail(
                    key = "movie-top-rated",
                    title = allTimeFavoritesTitle,
                    items = state.topRated,
                    itemKey = { it.id }
                ) {
                    HomeCard(movie = it, modifier = posterModifier, onClick = { movie -> component.movieDetail(movie) })
                }
                mediaRail(
                    key = "movie-popular",
                    title = recommendationsTitle,
                    items = state.popular,
                    itemKey = { it.id }
                ) {
                    HomeCard(movie = it, modifier = posterModifier, onClick = { movie -> component.movieDetail(movie) })
                }
            }
        }
    }
}
