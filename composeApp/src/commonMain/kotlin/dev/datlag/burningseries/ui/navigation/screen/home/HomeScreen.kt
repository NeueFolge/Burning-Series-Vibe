package dev.datlag.burningseries.ui.navigation.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.datlag.burningseries.other.StateSaver
import dev.datlag.burningseries.ui.custom.AndroidFixWindowSize
import dev.datlag.burningseries.ui.navigation.screen.home.component.CompactScreen
import dev.datlag.burningseries.ui.navigation.screen.home.component.HomeSearchBar
import dev.datlag.burningseries.ui.navigation.screen.home.component.MovieHomeContent
import dev.datlag.burningseries.ui.navigation.screen.home.component.TvScreen
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.rememberIsTv
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.datlag.burningseries.composeapp.generated.resources.Res
import dev.datlag.burningseries.composeapp.generated.resources.movies
import dev.datlag.burningseries.composeapp.generated.resources.series
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun HomeScreen(component: HomeComponent) {
    AndroidFixWindowSize {
        val dialogState by component.dialog.subscribeAsState()
        val release by component.release.collectAsStateWithLifecycle(null)
        val displayRelease by component.displayRelease.collectAsStateWithLifecycle()
        val defaultView by StateSaver.defaultHome.collectAsStateWithLifecycle()

        LaunchedEffect(release, displayRelease) {
            if (displayRelease) {
                release?.let(component::release)
            }
        }

        dialogState.child?.instance?.render()

        if (!defaultView && Platform.rememberIsTv()) {
            TvScreen(component)
        } else {
            val selectedTab by component.selectedTab.collectAsStateWithLifecycle()

            Scaffold(
                topBar = {
                    HomeSearchBar(component, selectedTab)
                },
                bottomBar = {
                    HomeBottomBar(
                        selectedTab = selectedTab,
                        onSelect = { component.selectedTab.value = it }
                    )
                },
            ) { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = padding.calculateTopPadding())
                ) {
                    val contentPadding = PaddingValues(bottom = padding.calculateBottomPadding())

                    when (selectedTab) {
                        0 -> {
                            CompactScreen(
                                padding = contentPadding,
                                component = component
                            )
                        }
                        else -> {
                            val movieState by component.movieHome.collectAsStateWithLifecycle()
                            MovieHomeContent(
                                state = movieState,
                                padding = contentPadding,
                                component = component
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBottomBar(
    selectedTab: Int,
    onSelect: (Int) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onSelect(0) },
            icon = { Icon(imageVector = Icons.Rounded.Tv, contentDescription = null) },
            label = { Text(stringResource(Res.string.series)) }
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            icon = { Icon(imageVector = Icons.Rounded.Movie, contentDescription = null) },
            label = { Text(stringResource(Res.string.movies)) }
        )
    }
}
