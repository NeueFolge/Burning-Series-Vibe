package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.season_placeholder
import dev.neuefolge.burningseriesvibe.other.CountryImage
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.MediumComponent
import dev.datlag.tooling.compose.platform.PlatformButton
import dev.datlag.tooling.compose.platform.PlatformButtonScale
import dev.datlag.tooling.compose.platform.PlatformText
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal actual fun SeasonLanguageSection(
    component: MediumComponent,
    modifier: Modifier
) {
    FlowRow(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2
    ) {
        val selectedSeason by component.seriesSeason.collectAsStateWithLifecycle(null)
        val seasonList by component.seriesSeasonList.collectAsStateWithLifecycle(persistentListOf())
        val selectedLanguage by component.seriesLanguage.collectAsStateWithLifecycle(null)
        val languageList by component.seriesLanguageList.collectAsStateWithLifecycle(persistentListOf())

        var showSeasonMenu by remember { mutableStateOf(false) }
        var showLanguageMenu by remember { mutableStateOf(false) }

        AnimatedVisibility(
            modifier = Modifier.weight(1F),
            visible = selectedSeason != null
        ) {
            selectedSeason?.let { season ->
                Box {
                    PlatformButton(
                        onClick = { showSeasonMenu = true },
                        enabled = seasonList.size > 1,
                        scale = PlatformButtonScale.default(focusedScale = 1.02f)
                    ) {
                        PlatformText(
                            text = season.title.toIntOrNull()?.let {
                                stringResource(Res.string.season_placeholder, it)
                            } ?: season.title
                        )
                    }
                    DropdownMenu(
                        expanded = showSeasonMenu,
                        onDismissRequest = { showSeasonMenu = false }
                    ) {
                        seasonList.forEach { s ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = s.title.toIntOrNull()?.let {
                                            stringResource(Res.string.season_placeholder, it)
                                        } ?: s.title
                                    )
                                },
                                onClick = {
                                    component.season(s)
                                    showSeasonMenu = false
                                },
                                enabled = selectedSeason != s
                            )
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            modifier = Modifier.weight(1F),
            visible = selectedLanguage != null
        ) {
            selectedLanguage?.let { lang ->
                Box {
                    PlatformButton(
                        onClick = { showLanguageMenu = true },
                        enabled = languageList.size > 1,
                        scale = PlatformButtonScale.default(focusedScale = 1.02f)
                    ) {
                        CountryImage.showFlags(
                            code = lang.value,
                            iconSize = ButtonDefaults.IconSize,
                            showBorder = true
                        )
                        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                        PlatformText(text = lang.title)
                    }
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        languageList.forEach { l ->
                            DropdownMenuItem(
                                text = { Text(text = l.title) },
                                onClick = {
                                    component.language(l)
                                    showLanguageMenu = false
                                },
                                enabled = selectedLanguage != l
                            )
                        }
                    }
                }
            }
        }
    }
}
