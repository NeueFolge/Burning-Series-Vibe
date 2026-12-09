package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.maxkeppeker.sheets.core.models.base.Header
import com.maxkeppeker.sheets.core.models.base.IconSource
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.option.OptionDialog
import com.maxkeppeler.sheets.option.models.DisplayMode
import com.maxkeppeler.sheets.option.models.Option
import com.maxkeppeler.sheets.option.models.OptionConfig
import com.maxkeppeler.sheets.option.models.OptionSelection
import dev.neuefolge.burningseriesvibe.common.icon
import dev.neuefolge.burningseriesvibe.common.isConnectedOrConnecting
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.cast
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.MediumComponent
import dev.datlag.kast.ConnectionState
import dev.datlag.kast.Kast
import dev.datlag.kast.UnselectReason
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.datlag.tooling.setFrom
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun CastButton(component: MediumComponent) {
    val kastDevices by Kast.allAvailableDevices.collectAsStateWithLifecycle()
    val k2kastDevices by K2Kast.devices.collectAsStateWithLifecycle()
    val combinedDevices = remember(kastDevices, k2kastDevices) {
        setFrom(
            k2kastDevices.map(MediumComponent.Device::K2K),
            kastDevices.map(MediumComponent.Device::Chrome)
        )
    }

    val kastState by Kast.connectionState.collectAsStateWithLifecycle()
    val k2kastConnected = remember(k2kastDevices) { k2kastDevices.any { it.selected } }
    val kastDialog = rememberUseCaseState()

    OptionDialog(
        state = kastDialog,
        selection = OptionSelection.Single(
            options = combinedDevices.map { device ->
                Option(
                    icon = IconSource(
                        imageVector = device.icon
                    ),
                    titleText = device.name,
                    selected = device.selected
                )
            },
            onSelectOption = { option, _ ->
                val device = combinedDevices.toList()[option]
                device.select()
            }
        ),
        config = OptionConfig(
            mode = DisplayMode.LIST
        ),
        header = Header.Default(
            icon = IconSource(
                imageVector = Icons.Rounded.Cast
            ),
            title = stringResource(Res.string.cast)
        ),
    )

    when {
        kastState is ConnectionState.CONNECTING || kastState is ConnectionState.CONNECTED -> {
            IconButton(
                onClick = {
                    Kast.unselect(UnselectReason.disconnected)
                }
            ) {
                Icon(
                    imageVector = kastState.icon,
                    contentDescription = null
                )
            }
        }
        k2kastConnected -> {
            IconButton(
                onClick = {
                    K2Kast.disconnect()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.CastConnected,
                    contentDescription = null
                )
            }
        }
        else -> {
            IconButton(
                onClick = {
                    kastDialog.show()
                }
            ) {
                Icon(
                    imageVector = kastState.icon,
                    contentDescription = null
                )
            }
        }
    }
}
