package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.load_to_activate_episode
import dev.neuefolge.burningseriesvibe.network.state.SaveState
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Toolbar(component: ActivateComponent) {
    TopAppBar(
        navigationIcon = {
            IconButton(
                onClick = {
                    component.back()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = null
                )
            }
        },
        title = {
            Text(
                text = stringResource(Res.string.load_to_activate_episode)
            )
        },
        actions = {
            val saveState by component.saveState.collectAsStateWithLifecycle()

            LaunchedEffect(saveState) {
                when (val current = saveState) {
                    is SaveState.Success -> if (current.stream.isNotEmpty()) {
                        component.success(current.series, current.episode, current.stream)
                    }
                    is SaveState.Error -> component.error(current.series, current.episode, current.stream)
                    else -> {}
                }
            }

            val isSaving = saveState is SaveState.Saving

            AnimatedVisibility(
                visible = isSaving,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    )
}