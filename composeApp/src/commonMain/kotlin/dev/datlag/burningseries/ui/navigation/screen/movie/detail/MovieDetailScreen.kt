package dev.datlag.burningseries.ui.navigation.screen.movie.detail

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
import dev.datlag.burningseries.common.bottomShadowBrush
import dev.datlag.burningseries.model.DirectLink
import dev.datlag.burningseries.network.MovieSources
import dev.datlag.burningseries.network.state.MovieStreamState
import dev.datlag.burningseries.settings.model.Language
import dev.datlag.burningseries.ui.custom.MediaShape
import dev.datlag.burningseries.ui.custom.RatingPill
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.toImmutableList
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.shapes
import dev.datlag.tooling.compose.platform.typography
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(component: MovieDetailScreenComponent) {
    val movieStreamState by component.movieStreamState.collectAsStateWithLifecycle()
    val enrichedTmdb by component.enrichedTmdb.collectAsStateWithLifecycle()
    val isFavorite by component.isFavorite.collectAsStateWithLifecycle()
    val selectedLanguage by component.selectedLanguage.collectAsStateWithLifecycle()
    val selectedSource by component.selectedSource.collectAsStateWithLifecycle()
    val availableSources by component.availableSources.collectAsStateWithLifecycle()
    val isUnavailableInLanguage by component.isUnavailableInLanguage.collectAsStateWithLifecycle()

    val effectivePosterUrl = enrichedTmdb?.posterUrl ?: component.displayPosterUrl
    val effectiveBackdropUrl = enrichedTmdb?.backdropUrl ?: component.displayBackdropUrl
    val effectiveOverview = enrichedTmdb?.overview?.ifBlank { null } ?: component.displayOverview
    val effectiveRating = enrichedTmdb?.voteAverage?.takeIf { it > 0.0 } ?: component.displayRating
    val effectiveYear = enrichedTmdb?.displayDate?.take(4)?.toIntOrNull() ?: component.displayYear
    val effectiveGenres = enrichedTmdb?.genreIds
        ?.mapNotNull { MovieDetailScreenComponent.genreName(it) }
        ?.takeIf { it.isNotEmpty() }
        ?: component.displayGenres

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = component::back) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = component::toggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Aus Favoriten entfernen" else "Zu Favoriten hinzufügen",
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
                                        is Language.German.Subtitle -> "Deutsch (UT)"
                                        is Language.English -> "English"
                                        is Language.JapaneseSubtitle -> "日本語"
                                    }
                                )
                            }
                        )
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableSources.forEach { src ->
                        FilterChip(
                            selected = selectedSource == src,
                            onClick = { component.selectSource(src) },
                            label = { Text(MovieSources.displayName(src)) }
                        )
                    }
                }
            }

            if (isUnavailableInLanguage) {
                item {
                    Text(
                        text = "Not available in this language",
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
                        onPlay = component::play,
                        onClear = component::clearStream,
                        onWatch = component::watchMovie,
                        onActivate = component::activateMovie
                    )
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
private fun PlaySection(
    streamState: MovieStreamState,
    selectedLanguage: Language?,
    onPlay: () -> Unit,
    onClear: () -> Unit,
    onWatch: (ImmutableCollection<DirectLink>) -> Unit,
    onActivate: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        when (streamState) {
            is MovieStreamState.None -> {
                Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Abspielen")
                }
            }
            is MovieStreamState.SearchingByTitle,
            is MovieStreamState.SearchingByTitleFromSource,
            is MovieStreamState.Loading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = when (streamState) {
                            is MovieStreamState.SearchingByTitle,
                            is MovieStreamState.SearchingByTitleFromSource -> "Suche Stream..."
                            else -> "Lade Stream..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is MovieStreamState.Success -> {
                val streamsByProvider = streamState.streams
                    .groupBy { it.provider ?: "Unbekannt" }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Anbieter wählen:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    streamsByProvider.forEach { (providerName, streams) ->
                        Button(
                            onClick = { onWatch(streams.toImmutableList()) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(providerName)
                        }
                    }
                    FilledTonalButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
                        Text("Abbrechen")
                    }
                }
            }
            is MovieStreamState.Failure -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (streamState.embedUrls.isNotEmpty()) {
                        Text(
                            text = "Stream kann nicht automatisch geladen werden. Manuell aktivieren:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        streamState.embedUrls.forEach { embedUrl ->
                            val host = embedUrl
                                .substringAfter("://")
                                .substringBefore("/")
                                .removePrefix("www.")
                                .ifBlank { embedUrl }
                            Button(
                                onClick = { onActivate(embedUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize)
                                )
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text(host)
                            }
                        }
                    } else {
                        val moviePageUrl = streamState.movie?.id?.takeIf { it.startsWith("http") }
                        if (moviePageUrl != null) {
                            Text(
                                text = "Stream kann nicht automatisch geladen werden. Manuell aktivieren:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val pageHost = moviePageUrl
                                .substringAfter("://")
                                .substringBefore("/")
                                .removePrefix("www.")
                                .ifBlank { moviePageUrl }
                            Button(
                                onClick = { onActivate(moviePageUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize)
                                )
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text(pageHost)
                            }
                        } else {
                            Text(
                                text = when {
                                    streamState.movie == null && selectedLanguage is Language.English ->
                                        "Not available in this language"
                                    streamState.movie == null ->
                                        "Kein Stream gefunden"
                                    else ->
                                        "Stream konnte nicht geladen werden"
                                },
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    FilledTonalButton(onClick = onClear) {
                        Text("Zurück")
                    }
                }
            }
        }
    }
}
