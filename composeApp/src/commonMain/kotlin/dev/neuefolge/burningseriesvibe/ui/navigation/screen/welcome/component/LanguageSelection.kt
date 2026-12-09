package dev.neuefolge.burningseriesvibe.ui.navigation.screen.welcome.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import dev.neuefolge.burningseriesvibe.common.flags
import dev.neuefolge.burningseriesvibe.common.title
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.select_default_language_text
import dev.neuefolge.burningseriesvibe.other.CountryImage
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.custom.MediaShape
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.typography
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelection(
    selected: Language?,
    modifier: Modifier = Modifier,
    onSelect: (Language) -> Unit
) {
    var exposed by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = exposed,
        onExpandedChange = { exposed = it }
    ) {
        FilledTonalButton(
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = MediaShape.pill,
            onClick = { exposed = true }
        ) {
            CountryImage.showFlags(
                collection = selected.flags,
                description = stringResource(selected.title),
                iconSize = ButtonDefaults.IconSize,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = stringResource(selected.title))
        }

        ExposedDropdownMenu(
            modifier = Modifier.exposedDropdownSize(false),
            expanded = exposed,
            onDismissRequest = { exposed = false }
        ) {
            DropdownMenuItem(
                enabled = false,
                onClick = { },
                text = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(Res.string.select_default_language_text),
                        style = Platform.typography().labelSmall
                    )
                },
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null
                    )
                }
            )
            Language.all.forEach { lang ->
                DropdownMenuItem(
                    onClick = {
                        onSelect(lang)
                        exposed = false
                    },
                    text = {
                        Text(text = stringResource(lang.title))
                    },
                    leadingIcon = {
                        CountryImage.showFlags(
                            collection = lang.flags,
                            description = stringResource(lang.title),
                            iconSize = ButtonDefaults.IconSize,
                            showBorder = true,
                            shape = CircleShape
                        )
                    },
                    enabled = selected != lang
                )
            }
        }
    }
}