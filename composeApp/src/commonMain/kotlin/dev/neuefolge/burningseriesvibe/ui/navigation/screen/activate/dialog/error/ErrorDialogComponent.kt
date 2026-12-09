package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate.dialog.error

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection
import org.kodein.di.DI

class ErrorDialogComponent(
    componentContext: ComponentContext,
    override val di: DI,
    override val stream: ImmutableCollection<DirectLink>,
    private val onDismiss: () -> Unit,
    private val onBack: () -> Unit,
    private val onWatch: (ImmutableCollection<DirectLink>) -> Unit
) : ErrorComponent, ComponentContext by componentContext {

    @Composable
    override fun render() {
        onRender {
            ErrorDialog(this)
        }
    }

    override fun dismiss() {
        onDismiss()
    }

    override fun back() {
        onBack()
    }

    override fun watch(stream: ImmutableCollection<DirectLink>) {
        onWatch(stream)
    }
}