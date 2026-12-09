package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.release

import dev.neuefolge.burningseriesvibe.github.model.GitHubRelease
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent

interface ReleaseComponent : DialogComponent {
    val release: GitHubRelease
}