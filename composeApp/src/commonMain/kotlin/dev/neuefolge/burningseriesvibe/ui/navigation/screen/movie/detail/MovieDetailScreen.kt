package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.neuefolge.burningseriesvibe.common.bottomShadowBrush
import dev.neuefolge.burningseriesvibe.network.MovieSources
import dev.neuefolge.burningseriesvibe.network.state.MovieStreamState
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.custom.MediaShape
import dev.neuefolge.burningseriesvibe.ui.custom.RatingPill
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.shapes
import dev.datlag.tooling.compose.platform.typography
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.back
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.add_to_favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.remove_from_favorites
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.not_available_in_language
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.select_language_for_streams
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.searching_streams
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.found_streams
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.unknown_host
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.activate_manually
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.no_stream_found
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search_no_streams
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(component: MovieDetailScreenComponent) {
    val movieStreamState by component.movieStreamState.collectAsStateWithLifecycle()
    val enrichedTmdb by component.enrichedTmdb.collectAsStateWithLifecycle()
    val isFavorite by component.isFavorite.collectAsStateWithLifecycle()
    val selectedLanguage by component.selectedLanguage.collectAsStateWithLifecycle()
    val isUnavailableInLanguage by component.isUnavailableInLanguage.collectAsStateWithLifecycle()

    val effectivePosterUrl = enrichedTmdb?.posterUrl ?: component.displayPosterUrl
    val effectiveBackdropUrl = enrichedTmdb?.backdropUrl ?: component.displayBackdropUrl
    val effectiveOverview = enrichedTmdb?.overview?.ifBlank { null } ?: component.displayOverview
    val effectiveRating = enrichedTmdb?.voteAverage?.takeIf { it > 0.0 } ?: component.displayRating
    val effectiveYear = enrichedTmdb?.displayDate?.take(4)?.toIntOrNull() ?: component.displayYear
    val effectiveGenres by component.displayGenres.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = component::back) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = stringResource(Res.string.back),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = component::toggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) stringResource(Res.string.remove_from_favorites) else stringResource(Res.string.add_to_favorites),
                            tint = if (isFavorite) Platform.colorScheme().primary else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = padding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MovieHero(
                    backdropUrl = effectiveBackdropUrl,
                    posterUrl = effectivePosterUrl,
                    title = component.displayTitle,
                    year = effectiveYear,
                    rating = effectiveRating,
                    topInset = padding.calculateTopPadding()
                )
            }

            if (effectiveGenres.isNotEmpty()) {
                item {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        effectiveGenres.forEach { genre ->
                            SuggestionChip(
                                onClick = {},
                                label = { Text(genre, style = Platform.typography().labelSmall) }
                            )
                        }
                    }
                }
            }

            if (component.isSeries) {
                item {
                    Text(
                        text = stringResource(Res.string.search_no_streams),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        style = Platform.typography().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        component.availableLanguages.forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage == lang,
                                onClick = { component.selectLanguage(lang) },
                                label = {
                                    Text(
                                        text = when (lang) {
                                            is Language.German.Default -> "Deutsch"
                                            is Language.English -> "English"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

            if (isUnavailableInLanguage) {
                item {
                    Text(
                        text = stringResource(Res.string.not_available_in_language),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        style = Platform.typography().bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    PlaySection(
                        streamState = movieStreamState,
                        selectedLanguage = selectedLanguage,
                        onClear = component::clearStream,
                        onPlay = component::playStream,
                        onActivate = component::activateMovie
                    )
                }
            }
            }

            effectiveOverview?.let { overview ->
                item {
                    Text(
                        text = overview,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        style = Platform.typography().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Full-bleed backdrop (falls back to the poster if no wide artwork exists) with the poster
 * overlapping bottom-left and title/year/rating sitting in the fully-opaque part of the scrim,
 * so text stays legible without any per-image contrast calculation.
 */
@Composable
private fun MovieHero(
    backdropUrl: String?,
    posterUrl: String?,
    title: String,
    year: Int?,
    rating: Double?,
    topInset: androidx.compose.ui.unit.Dp
) {
    val heroImage = backdropUrl ?: posterUrl

    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
        heroImage?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .bottomShadowBrush(Platform.colorScheme().background, alpha = 0.95F)
        )

        rating?.let {
            RatingPill(
                rating = it,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topInset + 8.dp, end = 16.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (backdropUrl != null && posterUrl != null) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(96.dp)
                        .aspectRatio(0.68F)
                        .clip(MediaShape.poster)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = Platform.typography().titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Platform.colorScheme().onBackground
                )
                year?.let {
                    Text(
                        text = it.toString(),
                        style = Platform.typography().bodyMedium,
                        color = Platform.colorScheme().onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualActivateButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label)
    }
}

@Composable
private fun PlaySection(
    streamState: MovieStreamState,
    selectedLanguage: Language?,
    onClear: () -> Unit,
    onPlay: (DirectLink) -> Unit,
    onActivate: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        when (streamState) {
            is MovieStreamState.None -> {
                if (selectedLanguage == null) {
                    Text(
                        text = stringResource(Res.string.select_language_for_streams),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is MovieStreamState.Searching -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(Res.string.searching_streams),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is MovieStreamState.Success -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (streamState.streams.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.found_streams),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        streamState.streams.forEach { stream ->
                            Button(
                                onClick = { onPlay(stream.link) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize)
                                )
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text("${stream.host ?: stringResource(Res.string.unknown_host)} · ${MovieSources.displayName(stream.source)}")
                            }
                        }
                    }
                    if (streamState.manualEmbeds.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.activate_manually),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        streamState.manualEmbeds.forEach { embed ->
                            ManualActivateButton(
                                label = "${embed.host ?: MovieSources.displayName(embed.source)} · ${MovieSources.displayName(embed.source)}",
                                onClick = { onActivate(embed.url) }
                            )
                        }
                    }
                }
            }
            is MovieStreamState.Failure -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (!streamState.hasAnyMatch && selectedLanguage is Language.English) {
                            "Not available in this language"
                        } else {
                            stringResource(Res.string.no_stream_found)
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                    if (streamState.manualSites.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.activate_manually),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        streamState.manualSites.forEach { site ->
                            ManualActivateButton(
                                label = MovieSources.displayName(site.source),
                                onClick = { onActivate(site.url) }
                            )
                        }
                    }
                    FilledTonalButton(onClick = onClear) {
                        Text(stringResource(Res.string.back))
                    }
                }
            }
        }
    }
}
