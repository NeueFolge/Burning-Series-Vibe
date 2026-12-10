package dev.neuefolge.burningseriesvibe.ui.navigation.screen.activate

import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import com.kevinnzou.web.AccompanistWebViewClient
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import dev.neuefolge.burningseriesvibe.network.MovieSources

class WebViewClient(
    private val allowedHosts: ImmutableSet<String> = persistentSetOf(),
    private val captureFromHosters: List<String>? = null,
    private val onStreamFound: ((String, Map<String, String>) -> Unit)? = null,
    private val onEmbedFound: ((String) -> Unit)? = null
) : AccompanistWebViewClient() {

    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
        onEmbedFound?.let { reportEmbed(request, it) }
        val onFound = onStreamFound
        if (onFound != null) {
            val url = request?.url?.toString()
            val host = request?.url?.host
            // Capture video stream URLs from external (non-SS/BS) hosts.
            // shouldInterceptRequest fires for ALL sub-resources including iframe content,
            // so the embedded hoster player's HLS/MP4/CDN requests are caught here.
            if (url != null && host != null && !allowedHosts.contains(host)) {
                // Range header = browser requesting a byte range of a file → almost always video.
                // Catches Doodstream-style CDN URLs (/dl/hash?md5=…) that carry no file extension.
                val headers = request.requestHeaders?.toMap() ?: emptyMap()
                val isRangeRequest = headers["Range"]?.startsWith("bytes=") == true
                val pageHost = headers["Referer"]?.let { Uri.parse(it).host }
                val fromHoster = captureFromHosters == null || captureFromHosters.any { domain ->
                    pageHost != null && (pageHost == domain || pageHost.endsWith(".$domain"))
                }
                if (fromHoster) {
                    when {
                        ".m3u8" in url -> onFound(url, headers)
                        url.endsWith(".mp4") || ".mp4?" in url -> onFound(url, headers)
                        url.endsWith(".ts") || ".ts?" in url -> onFound(url, headers)
                        ".mpd" in url -> onFound(url, headers)
                        isRangeRequest -> onFound(url, headers)
                    }
                }
            }
        }
        return super.shouldInterceptRequest(view, request)
    }

    /**
     * The hoster page loaded inside the player iframe, e.g. https://voe.sx/e/<id>. Hosters redirect to rotating mirror domains,
     * so prefer the Referer's host (the original hoster) over the mirror the request ended up on.
     */
    private fun reportEmbed(request: WebResourceRequest?, onEmbed: (String) -> Unit) {
        if (request == null || request.isForMainFrame) return
        val headers = request.requestHeaders.orEmpty()
        if (headers["Accept"]?.contains("text/html") != true) return

        fun known(host: String?) = host != null && MovieSources.HOSTER_DOMAINS.any { host == it || host.endsWith(".$it") }
        val referer = headers["Referer"]?.let(Uri::parse)
        val origin = when {
            known(referer?.host) -> "${referer?.scheme}://${referer?.host}"
            known(request.url.host) -> "${request.url.scheme}://${request.url.host}"
            else -> return
        }
        val path = request.url.encodedPath?.takeIf { it.length > 1 } ?: return
        onEmbed(origin + path)
    }
}
