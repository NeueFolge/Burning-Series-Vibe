package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.haze
import dev.neuefolge.burningseriesvibe.LocalHaze
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.all_time_favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.recommendations
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.trending
import dev.neuefolge.burningseriesvibe.network.state.TmdbMovieHomeState
import dev.neuefolge.burningseriesvibe.ui.custom.MediaSize
import dev.neuefolge.burningseriesvibe.ui.custom.mediaRail
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.component.HomeCard
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.HomeComponent
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.rememberIsTv
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
internal fun CompactScreen(
    padding: PaddingValues,
    component: HomeComponent
) {
    val favorites by component.favorites.collectAsStateWithLifecycle()
    val tmdbSeriesFavorites by component.tmdbSeriesFavorites.collectAsStateWithLifecycle()
    val seriesHomeState by component.seriesHome.collectAsStateWithLifecycle()
    val linksSupported by Platform.linksSupported.collectAsStateWithLifecycle()
    val isDesktopOrTv = Platform.isDesktop || Platform.rememberIsTv()

    val posterModifier = Modifier.width(MediaSize.posterWidth).height(MediaSize.posterHeight)
    val favoritesTitle = stringResource(Res.string.favorites)
    val trendingTitle = stringResource(Res.string.trending)
    val allTimeFavoritesTitle = stringResource(Res.string.all_time_favorites)
    val recommendationsTitle = stringResource(Res.string.recommendations)

    LazyColumn(
        modifier = Modifier.fillMaxSize().haze(state = LocalHaze.current),
        contentPadding = padding
    ) {
        if (!linksSupported && !isDesktopOrTv) {
            LinkSupportSection(PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp))
        }

        mediaRail(
            key = "favorites",
            title = favoritesTitle,
            items = favorites.toImmutableList(),
            itemKey = { it.href }
        ) {
            HomeCard(series = it, modifier = posterModifier, onClick = component::details)
        }

        mediaRail(
            key = "favorites-tmdb-series",
            title = favoritesTitle,
            items = tmdbSeriesFavorites.toImmutableList(),
            itemKey = { "tmdb-series-${it.id}" }
        ) {
            HomeCard(movie = it, modifier = posterModifier, onClick = { series -> component.tmdbSeriesDetail(series) })
        }

        val seriesSuccess = seriesHomeState as? TmdbMovieHomeState.Success
        if (seriesSuccess != null) {
            mediaRail(
                key = "trending-series",
                title = trendingTitle,
                items = seriesSuccess.trending,
                itemKey = { it.id }
            ) {
                HomeCard(movie = it, modifier = posterModifier, onClick = { series -> component.seriesDetailByTmdb(series) })
            }
            mediaRail(
                key = "top-rated-series",
                title = allTimeFavoritesTitle,
                items = seriesSuccess.topRated,
                itemKey = { it.id }
            ) {
                HomeCard(movie = it, modifier = posterModifier, onClick = { series -> component.seriesDetailByTmdb(series) })
            }
            mediaRail(
                key = "popular-series",
                title = recommendationsTitle,
                items = seriesSuccess.popular,
                itemKey = { it.id }
            ) {
                HomeCard(movie = it, modifier = posterModifier, onClick = { series -> component.seriesDetailByTmdb(series) })
            }
        }
    }
}
