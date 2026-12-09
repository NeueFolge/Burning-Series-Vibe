package dev.neuefolge.burningseriesvibe.ui.navigation.screen.movie

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.neuefolge.burningseriesvibe.network.state.MovieState
import dev.neuefolge.burningseriesvibe.ui.custom.MediaSize
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.component.HomeCard
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.back
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.movies
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.retry
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.search_movies_placeholder
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.enter_movie_title
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.no_movies_found
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.movies_error
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieScreen(component: MovieComponent) {
    val movieState by component.movieState.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.movies)) },
                navigationIcon = {
                    IconButton(onClick = component::back) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(Res.string.search_movies_placeholder)) },
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        if (query.isNotBlank()) {
                            component.search(query)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(Res.string.search)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = movieState) {
                    is MovieState.None -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(Res.string.enter_movie_title),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is MovieState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is MovieState.Success -> {
                        if (state.movies.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.no_movies_found),
                                modifier = Modifier.align(Alignment.Center),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = MediaSize.posterWidth),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.movies, key = { it.id }) { movie ->
                                    HomeCard(
                                        movie = movie,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
                                        onClick = { component.movieDetail(it) }
                                    )
                                }
                            }
                        }
                    }
                    is MovieState.Failure -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(stringResource(Res.string.movies_error))
                            IconButton(
                                onClick = { component.search(state.query) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(Res.string.retry)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
