package dev.datlag.burningseries.ui.navigation.screen.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.datlag.burningseries.common.bottomShadowBrush
import dev.datlag.burningseries.common.onPrimary
import dev.datlag.burningseries.common.primary
import dev.datlag.burningseries.model.Home
import dev.datlag.burningseries.model.SeriesData
import dev.datlag.burningseries.model.TmdbMovie
import dev.datlag.burningseries.ui.custom.MediaShape
import dev.datlag.burningseries.ui.custom.RatingPill
import dev.datlag.burningseries.ui.theme.SchemeTheme
import dev.datlag.burningseries.ui.theme.rememberSchemeThemeDominantColorState
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.PlatformCard
import dev.datlag.tooling.compose.platform.PlatformText
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.typography

@Composable
fun HomeCard(
    episode: Home.Episode,
    modifier: Modifier = Modifier,
    onClick: (Home.Episode) -> Unit
) {
    SchemeTheme(
        key = episode
    ) { updater ->
        PlatformCard(
            onClick = {
                onClick(episode)
            },
            modifier = modifier.clip(MediaShape.poster)
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                val colorState = rememberSchemeThemeDominantColorState(
                    key = episode.source,
                    applyMinContrast = true,
                    minContrastBackgroundColor = Platform.colorScheme().surfaceVariant,
                )

                AsyncImage(
                    model = episode.coverHref,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = episode.title,
                    contentScale = ContentScale.Crop,
                    onSuccess = { state ->
                        updater?.update(state.painter)
                    }
                )

                LanguageChip(
                    flag = episode.flags.firstOrNull(),
                    modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .bottomShadowBrush(colorState.primary)
                        .padding(12.dp)
                        .padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    PlatformText(
                        text = episode.mainTitle,
                        style = Platform.typography().titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        color = colorState.onPrimary
                    )
                    episode.subTitle?.let { sub ->
                        PlatformText(
                            text = sub,
                            style = Platform.typography().bodySmall,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            color = colorState.onPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCard(
    movie: TmdbMovie,
    modifier: Modifier = Modifier,
    onClick: (TmdbMovie) -> Unit
) {
    SchemeTheme(key = movie) { updater ->
        PlatformCard(
            modifier = modifier.clip(MediaShape.poster),
            onClick = { onClick(movie) }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val colorState = rememberSchemeThemeDominantColorState(
                    key = movie.posterUrl,
                    applyMinContrast = true,
                    minContrastBackgroundColor = Platform.colorScheme().surfaceVariant,
                )

                AsyncImage(
                    model = movie.posterUrl ?: movie.backdropUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = movie.displayTitle,
                    contentScale = ContentScale.Crop,
                    onSuccess = { state -> updater?.update(state.painter) }
                )

                if (movie.voteAverage > 0.0) {
                    RatingPill(
                        rating = movie.voteAverage,
                        modifier = Modifier.padding(8.dp).align(Alignment.TopStart)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .bottomShadowBrush(colorState.primary)
                        .padding(12.dp)
                        .padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    PlatformText(
                        text = movie.displayTitle,
                        style = Platform.typography().titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        color = colorState.onPrimary
                    )
                    if (movie.displayDate.isNotBlank()) {
                        PlatformText(
                            text = movie.displayDate.take(4),
                            style = Platform.typography().bodySmall,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            color = colorState.onPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCard(
    series: SeriesData,
    modifier: Modifier = Modifier,
    onClick: (SeriesData) -> Unit
) {
    SchemeTheme(
        key = series
    ) { updater ->
        PlatformCard(
            modifier = modifier.clip(MediaShape.poster),
            onClick = {
                onClick(series)
            }
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                val colorState = rememberSchemeThemeDominantColorState(
                    key = series.source,
                    applyMinContrast = true,
                    minContrastBackgroundColor = Platform.colorScheme().surfaceVariant,
                )

                AsyncImage(
                    model = series.coverHref,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = series.title,
                    contentScale = ContentScale.Crop,
                    onSuccess = { state ->
                        updater?.update(state.painter)
                    }
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .bottomShadowBrush(colorState.primary)
                        .padding(12.dp)
                        .padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    PlatformText(
                        text = series.mainTitle,
                        style = Platform.typography().titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        color = colorState.onPrimary
                    )
                    series.subTitle?.let { sub ->
                        PlatformText(
                            text = sub,
                            style = Platform.typography().bodySmall,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            color = colorState.onPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
