package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate.dialog.success

import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import kotlinx.collections.immutable.ImmutableCollection

interface SuccessComponent : DialogComponent {
    val stream: ImmutableCollection<DirectLink>

    fun back()
    fun watch(stream: ImmutableCollection<DirectLink>)
}