package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.neuefolge.burningseriesvibe.LocalHaze
import dev.neuefolge.burningseriesvibe.common.rememberIsTv
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.MediumComponent
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.PlatformIcon
import dev.datlag.tooling.compose.platform.PlatformIconButton
import dev.datlag.tooling.compose.platform.PlatformText
import dev.datlag.tooling.compose.platform.ProvideNonTvContentColor
import dev.datlag.tooling.compose.platform.ProvideNonTvTextStyle
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.shapes
import dev.datlag.tooling.compose.platform.typography
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
internal fun Toolbar(
    component: MediumComponent,
    series: Series?
) {
    TopAppBar(
        navigationIcon = {
            ProvideNonTvContentColor {
                PlatformIconButton(
                    modifier = Modifier.focusProperties {
                        down = component.focus.seasonAndLanguageButtons
                    },
                    onClick = component::back
                ) {
                    PlatformIcon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = null
                    )
                }
            }
        },
        title = {
            ProvideNonTvContentColor {
                ProvideNonTvTextStyle {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        val seriesTitle by component.seriesTitle.collectAsStateWithLifecycle(component.seriesData.mainTitle)
                        val seriesSubTitle by component.seriesSubTitle.collectAsStateWithLifecycle(component.seriesData.subTitle)

                        PlatformText(
                            text = seriesTitle,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                        seriesSubTitle?.ifBlank { null }?.let { sub ->
                            PlatformText(
                                text = sub,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                                style = Platform.typography().labelMedium
                            )
                        }
                    }
                }
            }
        },
        actions = {
            val isFavorite by component.isFavorite.collectAsStateWithLifecycle()

            if (!Platform.rememberIsTv()) {
                CastButton(component)
            }

            val randomLoading by component.randomEpisodeLoading.collectAsStateWithLifecycle()

            ProvideNonTvContentColor {
                PlatformIconButton(
                    modifier = Modifier.focusProperties {
                        down = component.focus.seasonAndLanguageButtons
                    },
                    onClick = component::randomEpisode
                ) {
                    if (randomLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        PlatformIcon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null
                        )
                    }
                }
            }

            ProvideNonTvContentColor {
                if (isFavorite) {
                    PlatformIconButton(
                        modifier = Modifier.focusProperties {
                            end = component.focus.floatingActionButton
                            down = component.focus.seasonAndLanguageButtons
                        },
                        onClick = {
                            if (series != null) {
                                component.unsetFavorite(series)
                            }
                        }
                    ) {
                        PlatformIcon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = Color.Red
                        )
                    }
                } else {
                    PlatformIconButton(
                        modifier = Modifier.focusProperties {
                            end = component.focus.floatingActionButton
                            down = component.focus.seasonAndLanguageButtons
                        },
                        onClick = {
                            if (series != null) {
                                component.setFavorite(series)
                            }
                        }
                    ) {
                        PlatformIcon(
                            imageVector = Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        ),
        modifier = Modifier.hazeChild(
            state = LocalHaze.current,
            style = HazeMaterials.thin(
                containerColor = Platform.colorScheme().surface
            )
        ).fillMaxWidth()
    )
}