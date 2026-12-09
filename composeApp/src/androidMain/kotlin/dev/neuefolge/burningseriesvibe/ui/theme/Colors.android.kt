package dev.neuefolge.burningseriesvibe.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

// Brand palette wins over wallpaper-based dynamic color: a streaming surface has to stay cinematic
// dark and keep the red accent meaning "play" on every device.
@Composable
actual fun Colors.dynamicDark(): ColorScheme = getDarkScheme()

@Composable
actual fun Colors.dynamicLight(): ColorScheme = getLightScheme()
