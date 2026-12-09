package dev.datlag.burningseries.ui.navigation.screen.home

import dev.datlag.burningseries.github.model.GitHubRelease
import kotlinx.serialization.Serializable

@Serializable
sealed class DialogConfig {

    @Serializable
    data object Settings : DialogConfig()

    @Serializable
    data class Release(val release: GitHubRelease) : DialogConfig()

    @Serializable
    data object QrCode : DialogConfig()

    @Serializable
    data class Sync(val id: String) : DialogConfig()

    @Serializable
    data object About : DialogConfig()
}