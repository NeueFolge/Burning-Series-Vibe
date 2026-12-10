package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import dev.neuefolge.burningseriesvibe.database.BurningSeries
import dev.neuefolge.burningseriesvibe.database.common.saveActivatedHoster
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.model.HosterScraping
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.network.SaveStateMachine
import dev.neuefolge.burningseriesvibe.network.common.dispatchIgnoreCollect
import dev.neuefolge.burningseriesvibe.network.state.SaveAction
import dev.neuefolge.burningseriesvibe.network.state.SaveState
import dev.neuefolge.burningseriesvibe.ui.navigation.DialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate.dialog.error.ErrorDialogComponent
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate.dialog.success.SuccessDialog
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate.dialog.success.SuccessDialogComponent
import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.datlag.tooling.compose.ioDispatcher
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.ioScope
import dev.datlag.tooling.scopeCatching
import io.github.aakira.napier.Napier
import kotlinx.collections.immutable.ImmutableCollection
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json
import org.kodein.di.DI
import org.kodein.di.instance

class ActivateScreenComponent(
    componentContext: ComponentContext,
    override val di: DI,
    private val series: Series,
    override val episode: Series.Episode,
    override val cachedEmbedUrl: String? = null,
    override val languageValue: String? = null,
    override val autoWatch: Boolean = false,
    private val onBack: () -> Unit,
    private val onWatch: (Series, Series.Episode, ImmutableCollection<DirectLink>) -> Unit
) : ActivateComponent, ComponentContext by componentContext {

    private val json by instance<Json>()
    private val database by instance<BurningSeries>()
    private val savedData: MutableSet<String> = mutableSetOf()
    private val saveStateMachine by instance<SaveStateMachine>()
    @Volatile private var streamCapturedFromPlayer = false
    @Volatile private var embedSaved = false

    override val saveState: StateFlow<SaveState> = saveStateMachine.state.flowOn(
        context = ioDispatcher()
    ).stateIn(
        scope = ioScope(),
        started = SharingStarted.WhileSubscribed(),
        initialValue = SaveState.None
    )

    private val dialogNavigation = SlotNavigation<DialogConfig>()
    override val dialog: Value<ChildSlot<DialogConfig, DialogComponent>> = childSlot(
        source = dialogNavigation,
        serializer = DialogConfig.serializer()
    ) { config, context ->
        when (config) {
            is DialogConfig.Success -> SuccessDialogComponent(
                componentContext = context,
                di = di,
                stream = config.stream,
                onDismiss = dialogNavigation::dismiss,
                onBack = {
                    dialogNavigation.dismiss {
                        back()
                    }
                },
                onWatch = { stream ->
                    dialogNavigation.dismiss {
                        onWatch(config.series ?: series, config.episode ?: episode, stream)
                    }
                }
            )
            is DialogConfig.Error -> ErrorDialogComponent(
                componentContext = context,
                di = di,
                stream = config.stream,
                onDismiss = dialogNavigation::dismiss,
                onBack = {
                    dialogNavigation.dismiss {
                        back()
                    }
                },
                onWatch = { stream ->
                    dialogNavigation.dismiss {
                        onWatch(config.series ?: series, config.episode ?: episode, stream)
                    }
                }
            )
        }
    }

    @Composable
    override fun render() {
        onRender {
            ActivateScreen(this)
        }
    }

    override fun back() {
        onBack()
    }

    override fun onStreamFound(url: String, headers: Map<String, String>) {
        if (streamCapturedFromPlayer) return

        val cleanUrl = url.replace("&amp;", "&")
        val stream = persistentListOf(DirectLink(cleanUrl, headers))
        if (autoWatch) {
            streamCapturedFromPlayer = true
            launchMain { onWatch(series, episode, stream) }
        } else {
            success(series = series, episode = episode, stream = stream)
        }
    }

    /**
     * SerienStream hides the hoster behind a captcha-gated redirect, so the iframe src is useless for caching.
     * The hoster page the player iframe actually loads is what gets cached locally and shared via Firestore.
     */
    override fun onEmbedFound(url: String) {
        if (embedSaved || streamCapturedFromPlayer || cachedEmbedUrl != null) return
        val href = episode.hoster.firstOrNull { it.href.contains("staffel-") && it.href.contains("episode-") }?.href ?: return
        embedSaved = true

        val key = BSUtil.languageKey(href, languageValue)
        Napier.d("onEmbedFound href=$key url=$url", tag = "EpisodeCache")
        launchIO {
            database.saveActivatedHoster(key, url)
            saveStateMachine.dispatchIgnoreCollect(SaveAction.Save(href, HosterScraping(href = key, url = url, embed = true)))
        }
    }

    override fun onScraped(episodeHref: String?, data: String?) {
        val trimmed = data?.trim()?.ifBlank { null } ?: return
        if (!trimmed.equals("null", true) && !trimmed.equals("undefined", true)) {
            val converted = scopeCatching {
                json.decodeFromString<HosterScraping>(trimmed)
            }.getOrNull()

            if (converted != null) {
                val key = BSUtil.languageKey(converted.href, languageValue)
                val keyed = converted.copy(href = key)
                Napier.d("onScraped href=$key url=${converted.url}", tag = "EpisodeCache")
                if (!savedData.contains(key)) {
                    launchIO {
                        database.saveActivatedHoster(key, converted.url)
                        if (!streamCapturedFromPlayer) {
                            saveStateMachine.dispatchIgnoreCollect(SaveAction.Save(episodeHref, keyed))
                        }
                    }
                }

                savedData.add(key)
            } else {
                Napier.w("onScraped parse failed raw=$trimmed", tag = "EpisodeCache")
            }
        }
    }

    override fun success(
        series: Series?,
        episode: Series.Episode?,
        stream: ImmutableCollection<DirectLink>
    ) {
        if (streamCapturedFromPlayer) return
        streamCapturedFromPlayer = true
        launchMain {
            dialogNavigation.activate(DialogConfig.Success(series, episode, stream))
        }
    }

    override fun error(
        series: Series?,
        episode: Series.Episode?,
        stream: ImmutableCollection<DirectLink>
    ) {
        launchIO {
            saveStateMachine.dispatchIgnoreCollect(SaveAction.Clear)
            withMainContext {
                dialogNavigation.activate(DialogConfig.Error(series, episode, stream))
            }
        }
    }
}