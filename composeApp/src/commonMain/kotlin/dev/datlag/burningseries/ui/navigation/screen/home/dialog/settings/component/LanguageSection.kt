package dev.datlag.burningseries.ui.navigation.screen.home.dialog.settings.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.datlag.burningseries.settings.model.Language
import kotlinx.coroutines.flow.Flow

@Composable
expect fun LanguageSection(
    languageFlow: Flow<Language?>,
    modifier: Modifier = Modifier,
    onSelect: (Language) -> Unit
)