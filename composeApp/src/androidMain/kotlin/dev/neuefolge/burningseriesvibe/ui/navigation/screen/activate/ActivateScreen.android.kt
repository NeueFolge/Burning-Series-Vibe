package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import android.net.Uri
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.kevinnzou.web.WebView
import com.kevinnzou.web.rememberWebViewState
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.finding_stream
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.network.MovieSources
import dev.neuefolge.burningseriesvibe.network.state.SaveState
import dev.datlag.tooling.compose.launchIO
import dev.datlag.tooling.compose.withMainContext
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalResourceApi::class)
@Composable
actual fun ActivateScreen(component: ActivateComponent) {
    val dialogState by component.dialog.subscribeAsState()

    dialogState.child?.instance?.render()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Toolbar(component)
        }
    ) { padding ->
        val saveState by component.saveState.collectAsStateWithLifecycle()
        val isSaving = saveState is SaveState.Saving

        LaunchedEffect(saveState) {
            when (val s = saveState) {
                is SaveState.Success -> if (s.stream.isNotEmpty()) {
                    component.success(s.series, s.episode, s.stream)
                }
                is SaveState.Error -> if (s.stream.isNotEmpty()) {
                    component.error(s.series, s.episode, s.stream)
                }
                else -> {}
            }
        }

        val ssHoster = remember(component.episode) {
            component.episode.hoster.firstOrNull { it.href.contains("staffel-") && it.href.contains("episode-") }
        }
        val url = remember(component.cachedEmbedUrl, ssHoster) {
            component.cachedEmbedUrl ?: if (ssHoster != null) {
                "${BSUtil.PROTOCOL_HTTPS}${BSUtil.HOST_SERIENSTREAM_TO}/${ssHoster.href}"
            } else {
                BSUtil.getBurningSeriesLink(component.episode.href)
            }
        }
        val allowedHosts = remember(component.cachedEmbedUrl, ssHoster) {
            when {
                component.cachedEmbedUrl != null -> persistentSetOf()
                ssHoster != null -> persistentSetOf(BSUtil.HOST_SERIENSTREAM_TO)
                else -> persistentSetOf(BSUtil.HOST_BS_TO)
            }
        }
        val captureHosters = remember(component.cachedEmbedUrl, component.autoWatch) {
            if (component.autoWatch) {
                MovieSources.HOSTER_DOMAINS + listOfNotNull(component.cachedEmbedUrl?.let { Uri.parse(it).host })
            } else {
                null
            }
        }
        val state = rememberWebViewState(url)
        val scope = rememberCoroutineScope()

        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedVisibility(
                visible = isSaving,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        text = stringResource(Res.string.finding_stream),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            WebView(
                state = state,
                modifier = Modifier.fillMaxSize(),
                captureBackPresses = true,
                client = WebViewClient(
                    allowedHosts = allowedHosts,
                    captureFromHosters = captureHosters,
                    onStreamFound = component::onStreamFound,
                    onEmbedFound = component::onEmbedFound
                ),
                onCreated = {
                    it.settings.allowFileAccess = false
                    it.settings.javaScriptEnabled = true
                    it.settings.javaScriptCanOpenWindowsAutomatically = false
                    it.settings.mediaPlaybackRequiresUserGesture = true
                    it.settings.domStorageEnabled = true
                    // Match the Chrome UA used by STREAM_CLIENT so hoster bot-detection
                    // (VOE/Cloudflare) doesn't fingerprint the WebView marker and block the page.
                    it.settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/137.0.0.0 Mobile Safari/537.36"

                    scope.launchIO {
                        val lang = component.languageValue?.let { "window.__bsvLang = \"$it\";" }.orEmpty()
                        it.scrape(
                            js = lang + String(Res.readBytes("files/scrape_hoster_android.js")),
                            onScraped = component::onScraped
                        )
                    }
                }
            )
        }
    }
}

private suspend fun WebView.scrape(js: String?, onScraped: (String?, String?) -> Unit) {
    while (currentCoroutineContext().isActive && !js.isNullOrBlank()) {
        delay(1000)
        withMainContext {
            val episodeHref = BSUtil.matchingUrl(
                this@scrape.url,
                this@scrape.originalUrl
            )

            this@scrape.evaluateJavascript(js) { result ->
                val episode = episodeHref ?: BSUtil.matchingUrl(
                    this@scrape.url,
                    this@scrape.originalUrl
                )
                onScraped(episode, result)
            }
        }
    }
}