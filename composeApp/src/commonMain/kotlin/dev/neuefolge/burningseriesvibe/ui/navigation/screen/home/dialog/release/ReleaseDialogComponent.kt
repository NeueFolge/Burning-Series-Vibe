package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.dialog.release

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.github.model.GitHubRelease
import org.kodein.di.DI

class ReleaseDialogComponent(
    componentContext: ComponentContext,
    override val di: DI,
    override val release: GitHubRelease,
    private val onDismiss: () -> Unit
) : ReleaseComponent, ComponentContext by componentContext {

    @Composable
    override fun render() {
        onRender {
            ReleaseDialog(this)
        }
    }

    override fun dismiss() {
        onDismiss()
    }
}