package dev.datlag.burningseries.settings

import dev.datlag.burningseries.settings.model.AppSettings
import dev.datlag.burningseries.settings.model.Language
import kotlinx.coroutines.flow.Flow

data object Settings {

    interface PlatformAppSettings {
        val all: Flow<AppSettings>
        val language: Flow<Language?>
        val startCounter: Flow<Int>
        val subtitleLanguage: Flow<String?>

        suspend fun updateAll(value: AppSettings)
        suspend fun setLanguage(language: Language)
        suspend fun increaseStartCounter()
        suspend fun setSubtitleLanguage(language: String?)
    }
}