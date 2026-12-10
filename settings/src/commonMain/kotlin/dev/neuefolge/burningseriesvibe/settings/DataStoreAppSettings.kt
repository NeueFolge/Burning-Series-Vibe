package dev.neuefolge.burningseriesvibe.settings

import androidx.datastore.core.DataStore
import dev.neuefolge.burningseriesvibe.settings.model.AppSettings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreAppSettings(
    private val dataStore: DataStore<AppSettings>,
    // Without a cipher credentials are neither stored nor read, never plaintext.
    private val cipher: SecretCipher? = null
) : Settings.PlatformAppSettings {

    override val all: Flow<AppSettings> = dataStore.data
    override val language: Flow<Language?> = all.map { it.language }
    override val startCounter: Flow<Int> = all.map { it.startCounter }
    override val subtitleLanguage: Flow<String?> = all.map { it.subtitleLanguage }
    override val openSubtitlesCredentials: Flow<Pair<String, String>?> = all.map {
        val user = it.openSubtitlesUser?.let { v -> cipher?.decrypt(v) }
        val pass = it.openSubtitlesPass?.let { v -> cipher?.decrypt(v) }
        if (user != null && pass != null) user to pass else null
    }

    // Don't just override with value as we want to keep startCounter device specific
    override suspend fun updateAll(value: AppSettings) {
        dataStore.updateData {
            it.copy(
                language = value.language
            )
        }
    }

    override suspend fun setLanguage(language: Language) {
        dataStore.updateData {
            it.copy(
                language = language
            )
        }
    }

    override suspend fun setSubtitleLanguage(language: String?) {
        dataStore.updateData {
            it.copy(
                subtitleLanguage = language
            )
        }
    }

    override suspend fun setOpenSubtitlesCredentials(user: String?, pass: String?) {
        val encUser = user?.let { cipher?.encrypt(it) }
        val encPass = pass?.let { cipher?.encrypt(it) }
        if (user != null && pass != null && (encUser == null || encPass == null)) {
            return
        }

        dataStore.updateData {
            it.copy(
                openSubtitlesUser = encUser,
                openSubtitlesPass = encPass
            )
        }
    }

    override suspend fun increaseStartCounter() {
        dataStore.updateData {
            val current = it.startCounter
            it.copy(
                startCounter = if (current == Int.MAX_VALUE) {
                    current
                } else {
                    current + 1
                }
            )
        }
    }
}