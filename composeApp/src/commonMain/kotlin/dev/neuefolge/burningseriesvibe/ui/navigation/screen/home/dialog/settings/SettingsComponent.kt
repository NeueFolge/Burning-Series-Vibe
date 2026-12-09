package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.settings

import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import kotlinx.coroutines.flow.Flow

interface SettingsComponent : DialogComponent {

    val language: Flow<Language?>

    fun setLanguage(language: Language)
    fun about()
}