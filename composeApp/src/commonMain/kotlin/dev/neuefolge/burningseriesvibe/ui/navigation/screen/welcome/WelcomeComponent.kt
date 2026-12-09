package dev.neuefolge.burningseriesvibe.ui.navigation.screen.welcome

import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.neuefolge.burningseriesvibe.ui.navigation.Component

interface WelcomeComponent : Component {

    fun start(language: Language)
}