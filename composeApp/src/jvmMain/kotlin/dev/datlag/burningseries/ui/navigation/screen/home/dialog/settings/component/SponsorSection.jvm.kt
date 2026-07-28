package dev.datlag.burningseries.ui.navigation.screen.home.dialog.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import dev.datlag.burningseries.composeapp.generated.resources.Res
import dev.datlag.burningseries.composeapp.generated.resources.github
import dev.datlag.burningseries.composeapp.generated.resources.patreon
import dev.datlag.burningseries.composeapp.generated.resources.polar
import dev.datlag.burningseries.composeapp.generated.resources.sponsor
import dev.datlag.burningseries.other.Constants
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.onClick
import dev.datlag.tooling.compose.platform.shapes
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun SponsorSection(modifier: Modifier) {
    val uriHandler = LocalUriHandler.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = modifier
                .defaultMinSize(minHeight = ButtonDefaults.MinHeight)
                .clip(Platform.shapes().medium)
                .onClick { expanded = true },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Savings, contentDescription = null)
            Text(text = stringResource(Res.string.sponsor))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.github)) },
                onClick = {
                    uriHandler.openUri(Constants.Sponsor.GITHUB)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.polar)) },
                onClick = {
                    uriHandler.openUri(Constants.Sponsor.POLAR)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.patreon)) },
                onClick = {
                    uriHandler.openUri(Constants.Sponsor.PATREON)
                    expanded = false
                }
            )
        }
    }
}
