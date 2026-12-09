package dev.neuefolge.burningseriesvibe.ui.navigation.screen.home.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import dev.neuefolge.burningseriesvibe.other.DomainVerifier
import dev.datlag.tooling.Platform
import kotlinx.coroutines.flow.StateFlow

actual val Platform.linksSupported: StateFlow<Boolean>
    get() = DomainVerifier.linksSupported

actual fun LazyListScope.LinkSupportSection(
    headerPadding: PaddingValues
) { }