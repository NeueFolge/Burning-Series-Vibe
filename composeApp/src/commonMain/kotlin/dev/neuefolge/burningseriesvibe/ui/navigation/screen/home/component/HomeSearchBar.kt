package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.neuefolge.burningseriesvibe.common.merge
import dev.neuefolge.burningseriesvibe.common.rememberIsTv
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search_movies
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search_no_streams
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.network.state.SearchState
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.HomeComponent
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.onClick
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.icerock.moko.resources.compose.painterResource
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import dev.neuefolge.burningseriesvibe.MokoRes
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.error
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.loading
import dev.datlag.tooling.compose.platform.PlatformFilterChip
import dev.datlag.tooling.compose.platform.PlatformIcon
import dev.datlag.tooling.compose.platform.PlatformSelectableChipBorder
import dev.datlag.tooling.compose.platform.PlatformText
import kotlinx.collections.immutable.toImmutableSet

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class
)
@Composable
internal fun HomeSearchBar(component: HomeComponent, selectedTab: Int) {
    val isMovieTab = selectedTab == 1
    var query by remember(selectedTab) { mutableStateOf("") }
    val searchState by component.search.collectAsStateWithLifecycle()
    val movieSearchState by component.movieSearchState.collectAsStateWithLifecycle()
    val windowInsets = SearchBarDefaults.windowInsets.asPaddingValues().merge(16.dp)
    var isActive by remember(selectedTab) { mutableStateOf(if (isMovieTab) false else searchState.hasQueryItems) }
    val isDesktopOrTv = Platform.isDesktop || Platform.rememberIsTv()
    val filterSearch = remember { mutableStateListOf<String>() }

    DockedSearchBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(windowInsets),
        query = query,
        onQueryChange = {
            query = it
            if (isMovieTab) {
                if (it.isNotBlank()) component.searchMovies(it)
            } else {
                component.search(query, filterSearch)
            }
        },
        active = isActive,
        enabled = if (isMovieTab) true else searchState.isSuccess,
        onActiveChange = {
            if (it && !isMovieTab) {
                if (searchState.isError) {
                    component.retryLoadingSearch()
                }
            }
            isActive = it
        },
        onSearch = {
            query = it
            if (isMovieTab) {
                if (it.isNotBlank()) component.searchMovies(it)
            } else {
                component.search(it, filterSearch)
            }
        },
        leadingIcon = {
            if (isActive) {
                IconButton(
                    onClick = {
                        isActive = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            } else {
                IconButton(
                    onClick = {
                        if (!isMovieTab) component.search(query, filterSearch)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                }
            }
        },
        placeholder = {
            val text = if (isMovieTab) {
                stringResource(Res.string.search_movies)
            } else {
                stringResource(when {
                    searchState.isLoading -> Res.string.loading
                    searchState.isSuccess -> Res.string.search
                    else -> Res.string.error
                })
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = text,
                textAlign = TextAlign.Center
            )
        },
        trailingIcon = {
            if (isActive) {
                IconButton(
                    onClick = {
                        if (query.isEmpty()) {
                            isActive = false
                        } else {
                            query = ""
                            if (isMovieTab) {
                                // leave movieSearchState as-is; no clear action needed
                            } else {
                                component.search(null, filterSearch)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = null
                    )
                }
            } else {
                val color = LocalContentColor.current.copy(alpha = 1F)

                Row {
                    if (isDesktopOrTv) {
                        IconButton(
                            onClick = {
                                component.showQrCode()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode,
                                contentDescription = null,
                                tint = color
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                component.settings()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = color
                            )
                        }
                    }
                }
            }
        },
        content = {
            val language by component.language.collectAsStateWithLifecycle(null)

            if (isMovieTab) {
                when (val ms = movieSearchState) {
                    is MovieState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is MovieState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            items(ms.movies, key = { it.id }) { movie ->
                                ListItem(
                                    headlineContent = { Text(movie.displayTitle) },
                                    supportingContent = movie.displayDate.take(4).takeIf { it.isNotBlank() }?.let { yr -> { Text(yr) } },
                                    modifier = Modifier.fillParentMaxWidth().clickable {
                                        isActive = false
                                        component.movieDetail(movie)
                                    }
                                )
                            }
                        }
                    }
                    is MovieState.Failure -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(Res.string.error))
                        }
                    }
                    else -> {}
                }
            } else {
                (searchState as? SearchState.Success)?.let { current ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        item {
                            LazyRow(
                                modifier = Modifier.fillParentMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                contentPadding = PaddingValues(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                )
                            ) {
                                items(current.queriedGenres.toList()) {
                                    var isSelected by remember { mutableStateOf(filterSearch.contains(it)) }

                                    PlatformFilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            isSelected = !isSelected

                                            if (isSelected) {
                                                filterSearch.add(it)
                                            } else {
                                                filterSearch.remove(it)
                                            }

                                            component.search(query, filterSearch)
                                        },
                                        leadingIcon = if (isSelected) {
                                            {
                                                PlatformIcon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null
                                                )
                                            }
                                        } else null,
                                        content = {
                                            PlatformText(text = it)
                                        }
                                    )
                                }
                            }
                        }
                        items(current.queriedItems.toImmutableList(), key = { it.href }) {
                            SearchResult(
                                item = it,
                                filterGenres = filterSearch.toImmutableSet(),
                                modifier = Modifier.fillParentMaxWidth(),
                                onClick = { data ->
                                    component.details(data, language)
                                }
                            )
                        }
                        items(current.unmatchedTmdb.toImmutableList(), key = { "tmdb-${it.id}" }) { movie ->
                            ListItem(
                                headlineContent = { Text(movie.displayTitle) },
                                supportingContent = { Text(stringResource(Res.string.search_no_streams)) },
                                modifier = Modifier.fillParentMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    )
}
