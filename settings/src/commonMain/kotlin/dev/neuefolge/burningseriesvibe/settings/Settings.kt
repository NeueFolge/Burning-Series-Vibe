package dev.neuefolge.burningseriesvibe.settings

import dev.neuefolge.burningseriesvibe.settings.model.AppSettings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import kotlinx.coroutines.flow.Flow

data object Settings {

    interface PlatformAppSettings {
        val all: Flow<AppSettings>
        val language: Flow<Language?>
        val startCounter: Flow<Int>
        val subtitleLanguage: Flow<String?>

        /** OpenSubtitles login (user to password), device local, never synced. */
        val openSubtitlesCredentials: Flow<Pair<String, String>?>

        suspend fun updateAll(value: AppSettings)
        suspend fun setLanguage(language: Language)
        suspend fun increaseStartCounter()
        suspend fun setSubtitleLanguage(language: String?)
        suspend fun setOpenSubtitlesCredentials(user: String?, pass: String?)
    }
}