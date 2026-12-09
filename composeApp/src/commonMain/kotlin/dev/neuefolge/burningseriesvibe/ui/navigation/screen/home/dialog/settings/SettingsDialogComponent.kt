package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.settings

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.other.applyAppLocale
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withMainContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import org.kodein.di.DI
import org.kodein.di.instance

class SettingsDialogComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val onDismiss: () -> Unit,
    private val onAbout: () -> Unit
) : SettingsComponent, ComponentContext by componentContext {

    private val settings by instance<Settings.PlatformAppSettings>()
    override val language: Flow<Language?> = settings.language.flowOn(ioDispatcher())

    @Composable
    override fun render() {
        onRender {
            SettingsDialog(this)
        }
    }

    override fun dismiss() {
        onDismiss()
    }

    override fun setLanguage(language: Language) {
        launchIO {
            settings.setLanguage(language)
            withMainContext {
                applyAppLocale(language)
            }
        }
    }

    override fun about() {
        onAbout()
    }
}