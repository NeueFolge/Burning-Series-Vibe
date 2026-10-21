package dev.datlag.burningseries.ui.navigation.screen.home.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.haze
import dev.datlag.burningseries.LocalHaze
import dev.datlag.burningseries.composeapp.generated.resources.Res
import dev.datlag.burningseries.composeapp.generated.resources.episodes
import dev.datlag.burningseries.composeapp.generated.resources.favorites
import dev.datlag.burningseries.composeapp.generated.resources.all_time_favorites
import dev.datlag.burningseries.composeapp.generated.resources.recommendations
import dev.datlag.burningseries.composeapp.generated.resources.trending
import dev.datlag.burningseries.composeapp.generated.resources.series
import dev.datlag.burningseries.network.state.HomeState
import dev.datlag.burningseries.network.state.TmdbMovieHomeState
import dev.datlag.burningseries.settings.model.Language
import dev.datlag.burningseries.ui.custom.ErrorContent
import dev.datlag.burningseries.ui.custom.MediaSize
import dev.datlag.burningseries.ui.custom.SectionHeader
import dev.datlag.burningseries.ui.custom.mediaRail
import dev.datlag.burningseries.ui.navigation.screen.component.HomeCard
import dev.datlag.burningseries.ui.navigation.screen.home.HomeComponent
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.rememberIsTv
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
internal fun CompactScreen(
    state: HomeState,
    padding: PaddingValues,
    component: HomeComponent
) {
    val language by component.language.collectAsStateWithLifecycle(null)
    val favorites by component.favorites.collectAsStateWithLifecycle()
    val seriesHomeState by component.seriesHome.collectAsStateWithLifecycle()
    val linksSupported by Platform.linksSupported.collectAsStateWithLifecycle()
    val isDesktopOrTv = Platform.isDesktop || Platform.rememberIsTv()

    val posterModifier = Modifier.width(MediaSize.posterWidth).height(MediaSize.posterHeight)
    val favoritesTitle = stringResource(Res.string.favorites)
    val episodesTitle = stringResource(Res.string.episodes)
    val seriesTitle = stringResource(Res.string.series)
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

        item(key = "episodes-header") {
            SectionHeader(title = episodesTitle)
        }
        item(key = "episodes-content") {
            when {
                state.isLoading -> Loading()
                state.isEpisodeError -> ErrorContent(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontal = true
                )
                else -> {}
            }
        }
        if (state is HomeState.Success) {
            mediaRail(
                key = "episodes",
                title = null,
                items = state.home.episodes
                    .sortedBy { Language.fromString(it.language)?.compareToNullable(language) }
                    .toImmutableList(),
                itemKey = { it.href }
            ) {
                HomeCard(episode = it, modifier = posterModifier, onClick = component::details)
            }
        }

        item(key = "series-header") {
            SectionHeader(title = seriesTitle)
        }
        item(key = "series-content") {
            when {
                state.isLoading -> Loading()
                state.isSeriesError -> ErrorContent(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontal = true
                )
                else -> {}
            }
        }
        if (state is HomeState.Success) {
            mediaRail(
                key = "series",
                title = null,
                items = state.home.series.toImmutableList(),
                itemKey = { it.href }
            ) {
                HomeCard(series = it, modifier = posterModifier, onClick = { data -> component.details(data, language) })
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(
        modifier = Modifier.fillMaxWidth().height(MediaSize.posterHeight),
        contentAlignment = Alignment.Center
    ) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(fraction = 0.2F).clip(CircleShape)
        )
    }
}
