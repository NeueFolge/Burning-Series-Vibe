package dev.neuefolge.burningseriesvibe.other

import dev.neuefolge.burningseriesvibe.settings.model.Language
import java.util.Locale

actual fun applyAppLocale(language: Language?) {
    language?.let { Locale.setDefault(Locale.forLanguageTag(it.toLocaleTag())) }
}
