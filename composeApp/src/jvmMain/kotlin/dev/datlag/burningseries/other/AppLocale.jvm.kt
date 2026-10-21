package dev.datlag.burningseries.other

import dev.datlag.burningseries.settings.model.Language
import java.util.Locale

actual fun applyAppLocale(language: Language?) {
    language?.let { Locale.setDefault(Locale.forLanguageTag(it.toLocaleTag())) }
}
