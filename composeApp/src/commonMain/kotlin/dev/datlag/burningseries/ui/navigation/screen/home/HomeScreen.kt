package dev.datlag.burningseries.ui.navigation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.datlag.burningseries.other.StateSaver
import dev.datlag.burningseries.ui.custom.AndroidFixWindowSize
import dev.datlag.burningseries.ui.custom.MediaShape
import dev.datlag.burningseries.ui.navigation.screen.home.component.CompactScreen
import dev.datlag.burningseries.ui.navigation.screen.home.component.HomeSearchBar
import dev.datlag.burningseries.ui.navigation.screen.home.component.MovieHomeContent
import dev.datlag.burningseries.ui.navigation.screen.home.component.TvScreen
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.onClick
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.rememberIsTv
import dev.datlag.tooling.compose.platform.typography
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
        val defaultView by StateSaver.defaultHome.collectAsStateWithLifecycle()

        dialogState.child?.instance?.render()

        if (!defaultView && Platform.rememberIsTv()) {
            TvScreen(component)
        } else {
            val selectedTab by component.selectedTab.collectAsStateWithLifecycle()

            Scaffold(
                topBar = {
                    HomeSearchBar(component, selectedTab)
                },
            ) { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = padding.calculateTopPadding())
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomePillTab(
                            label = stringResource(Res.string.series),
                            selected = selectedTab == 0,
                            onClick = { component.selectedTab.value = 0 }
                        )
                        HomePillTab(
                            label = stringResource(Res.string.movies),
                            selected = selectedTab == 1,
                            onClick = { component.selectedTab.value = 1 }
                        )
                    }

                    val contentPadding = PaddingValues(bottom = padding.calculateBottomPadding())

                    when (selectedTab) {
                        0 -> {
                            val state by component.home.collectAsStateWithLifecycle()
                            CompactScreen(
                                state = state,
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

/** Filled/outline pill switch between "Serien" and "Filme" — bigger touch target than a tab underline. */
@Composable
private fun HomePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) Platform.colorScheme().primary else Platform.colorScheme().surfaceVariant
    val contentColor = if (selected) Platform.colorScheme().onPrimary else Platform.colorScheme().onSurfaceVariant

    Text(
        text = label,
        color = contentColor,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        style = Platform.typography().labelLarge,
        modifier = Modifier
            .clip(MediaShape.pill)
            .background(containerColor)
            .onClick(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}
