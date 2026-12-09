package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.qrcode

import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import kotlinx.coroutines.flow.StateFlow

interface QrCodeComponent : DialogComponent {
    val identifier: String
    val syncedSettings: StateFlow<Boolean>
}