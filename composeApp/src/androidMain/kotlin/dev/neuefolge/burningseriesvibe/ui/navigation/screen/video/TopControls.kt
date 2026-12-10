package dev.neuefolge.burningseriesvibe.ui.navigation.screen.video

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionOff
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.maxkeppeker.sheets.core.models.base.Header
import com.maxkeppeker.sheets.core.models.base.IconSource
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.option.OptionDialog
import com.maxkeppeler.sheets.option.models.DisplayMode
import com.maxkeppeler.sheets.option.models.Option
import com.maxkeppeler.sheets.option.models.OptionConfig
import com.maxkeppeler.sheets.option.models.OptionSelection
import dev.neuefolge.burningseriesvibe.common.icon
import dev.neuefolge.burningseriesvibe.common.rememberIsTv
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.cast
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.subtitles
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.subtitles_off
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.subtitles_login_failed
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.subtitles_login_info
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.username
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.subtitles_delay
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.password
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.login
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.cancel
import dev.neuefolge.burningseriesvibe.model.SubtitleTrack
import dev.neuefolge.burningseriesvibe.other.K2Kast
import dev.datlag.kast.ConnectionState
import dev.datlag.kast.DeviceType
import dev.datlag.kast.Kast
import dev.datlag.kast.UnselectReason
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.PlatformIcon
import dev.datlag.tooling.compose.platform.PlatformIconButton
import dev.datlag.tooling.compose.platform.PlatformText
import dev.datlag.tooling.compose.platform.ProvideNonTvContentColor
import dev.datlag.tooling.compose.platform.typography
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopControls(
    isVisible: Boolean,
    mainTitle: String,
    subTitle: String?,
    playerWrapper: PlayerWrapper,
    subtitleTracks: ImmutableList<SubtitleTrack>,
    selectedSubtitle: SubtitleTrack?,
    onSelectSubtitle: (SubtitleTrack?) -> Unit,
    subtitleLoggedIn: Boolean,
    subtitleOffset: Long,
    onSubtitleOffsetChange: (Long) -> Unit,
    onSubtitleLogin: (String, String, (Boolean) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
) {
    val isFinished by playerWrapper.isFinished.collectAsStateWithLifecycle()

    AnimatedVisibility(
        modifier = modifier.safeDrawingPadding(),
        visible = isVisible || isFinished,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.75F),
                            1f to Color.Transparent
                        )
                    )
            )
            TopAppBar(
                navigationIcon = {
                    ProvideNonTvContentColor {
                        PlatformIconButton(
                            onClick = onBack
                        ) {
                            PlatformIcon(
                                imageVector = Icons.Rounded.ArrowBackIosNew,
                                contentDescription = null
                            )
                        }
                    }
                },
                title = {
                    ProvideNonTvContentColor {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                        ) {
                            PlatformText(
                                text = mainTitle,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                            subTitle?.ifBlank { null }?.let { sub ->
                                PlatformText(
                                    text = sub,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1,
                                    style = Platform.typography().labelMedium
                                )
                            }
                        }
                    }
                },
                actions = {
                    var showSubtitles by remember { mutableStateOf(false) }
                    if (showSubtitles) {
                        SubtitleSelectDialog(
                            tracks = subtitleTracks,
                            selected = selectedSubtitle,
                            onSelect = onSelectSubtitle,
                            offset = subtitleOffset,
                            onOffsetChange = onSubtitleOffsetChange,
                            onDismiss = {
                                showSubtitles = false
                                playerWrapper.showControls()
                            }
                        )
                    }

                    var showLogin by remember { mutableStateOf(false) }
                    if (showLogin) {
                        OpenSubtitlesLoginDialog(
                            onLogin = onSubtitleLogin,
                            onDismiss = { loggedIn ->
                                showLogin = false
                                if (loggedIn) {
                                    showSubtitles = true
                                } else {
                                    playerWrapper.showControls()
                                }
                            }
                        )
                    }

                    IconButton(
                        onClick = {
                            if (subtitleLoggedIn) {
                                showSubtitles = true
                            } else {
                                showLogin = true
                            }
                            playerWrapper.showControlsFor5Min()
                        }
                    ) {
                        Icon(
                            imageVector = if (selectedSubtitle != null) Icons.Rounded.ClosedCaption else Icons.Rounded.ClosedCaptionOff,
                            contentDescription = stringResource(Res.string.subtitles)
                        )
                    }

                    if (!Platform.rememberIsTv()) {
                        val connectionState by Kast.connectionState.collectAsStateWithLifecycle()
                        val allAvailableDevices by Kast.allAvailableDevices.collectAsStateWithLifecycle()
                        val connectDialog = rememberUseCaseState(
                            onCloseRequest = {
                                playerWrapper.showControls()
                            },
                            onDismissRequest = {
                                Kast.Android.passiveDiscovery()
                                if (connectionState !is ConnectionState.CONNECTED) {
                                    playerWrapper.player.play()
                                }
                                playerWrapper.showControls()
                            },
                            onFinishedRequest = {
                                playerWrapper.showControls()
                            }
                        )

                        OptionDialog(
                            state = connectDialog,
                            selection = OptionSelection.Single(
                                options = allAvailableDevices.map { device ->
                                    Option(
                                        icon = IconSource(
                                            imageVector = when (device.type) {
                                                is DeviceType.TV -> Icons.Rounded.Tv
                                                is DeviceType.SPEAKER -> Icons.Rounded.Speaker
                                                else -> Icons.Rounded.Devices
                                            }
                                        ),
                                        titleText = device.name,
                                        selected = device.isSelected
                                    )
                                },
                                onSelectOption = { option, _ ->
                                    val device = allAvailableDevices.toList()[option]

                                    if (device.isSelected) {
                                        Kast.unselect(UnselectReason.disconnected)
                                        Kast.Android.passiveDiscovery()
                                    } else {
                                        K2Kast.disconnect()
                                        Kast.select(device)
                                    }
                                }
                            ),
                            config = OptionConfig(
                                mode = DisplayMode.LIST
                            ),
                            header = Header.Default(
                                icon = IconSource(
                                    imageVector = Icons.Rounded.Cast
                                ),
                                title = stringResource(Res.string.cast)
                            )
                        )

                        when (connectionState) {
                            is ConnectionState.CONNECTED, is ConnectionState.CONNECTING -> {
                                IconButton(
                                    onClick = {
                                        Kast.unselect(UnselectReason.disconnected)
                                    }
                                ) {
                                    Icon(
                                        imageVector = connectionState.icon,
                                        contentDescription = null
                                    )
                                }
                            }
                            is ConnectionState.DISCONNECTED -> {
                                IconButton(
                                    onClick = {
                                        playerWrapper.player.pause()
                                        Kast.Android.activeDiscovery()
                                        connectDialog.show()
                                        playerWrapper.showControlsFor5Min()
                                    }
                                ) {
                                    Icon(
                                        imageVector = connectionState.icon,
                                        contentDescription = null
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    navigationIconContentColor = Color.White,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun OpenSubtitlesLoginDialog(
    onLogin: (String, String, (Boolean) -> Unit) -> Unit,
    onDismiss: (loggedIn: Boolean) -> Unit
) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss(false) },
        title = { Text(stringResource(Res.string.subtitles)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(Res.string.subtitles_login_info))
                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it; failed = false },
                    label = { Text(stringResource(Res.string.username)) },
                    singleLine = true,
                    isError = failed
                )
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it; failed = false },
                    label = { Text(stringResource(Res.string.password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = failed,
                    supportingText = if (failed) {
                        { Text(stringResource(Res.string.subtitles_login_failed)) }
                    } else {
                        null
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !loading && user.isNotBlank() && pass.isNotBlank(),
                onClick = {
                    loading = true
                    onLogin(user.trim(), pass) { success ->
                        loading = false
                        failed = !success
                        if (success) onDismiss(true)
                    }
                }
            ) {
                Text(stringResource(Res.string.login))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss(false) }, enabled = !loading) {
                Text(stringResource(Res.string.cancel))
            }
        }
    )
}

@Composable
private fun SubtitleSelectDialog(
    tracks: ImmutableList<SubtitleTrack>,
    selected: SubtitleTrack?,
    onSelect: (SubtitleTrack?) -> Unit,
    offset: Long,
    onOffsetChange: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.subtitles)) },
        text = {
            Column {
                Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                (listOf<SubtitleTrack?>(null) + tracks).forEach { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = track == selected,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelect(track)
                                    onDismiss()
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = track == selected, onClick = null)
                        Text(
                            text = track?.language ?: stringResource(Res.string.subtitles_off),
                            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                        )
                    }
                }
                }
                if (selected != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { onOffsetChange(-OFFSET_STEP) }) { Text("−") }
                        Text(
                            text = stringResource(Res.string.subtitles_delay) + " " +
                                    (if (offset > 0) "+" else "") + (offset / 1000f) + " s"
                        )
                        TextButton(onClick = { onOffsetChange(OFFSET_STEP) }) { Text("+") }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        }
    )
}

private const val OFFSET_STEP = 500L
