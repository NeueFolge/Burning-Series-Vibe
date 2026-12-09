package dev.neuefolge.burningseriesvibe.other

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dev.neuefolge.burningseriesvibe.settings.model.Language

actual fun applyAppLocale(language: Language?) {
    val tags = language?.let { LocaleListCompat.forLanguageTags(it.toLocaleTag()) }
        ?: LocaleListCompat.getEmptyLocaleList()
    AppCompatDelegate.setApplicationLocales(tags)
}
