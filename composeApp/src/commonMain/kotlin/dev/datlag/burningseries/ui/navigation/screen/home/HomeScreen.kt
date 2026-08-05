package dev.datlag.burningseries.ui.navigation.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
            var selectedTab by remember { mutableIntStateOf(0) }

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
                    PrimaryTabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Serien") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Filme") }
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
