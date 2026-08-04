package dev.datlag.burningseries.ui.navigation.screen.activate

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import com.kevinnzou.web.AccompanistWebViewClient
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

class WebViewClient(
    private val allowedHosts: ImmutableSet<String> = persistentSetOf(),
    private val onStreamFound: ((String, Map<String, String>) -> Unit)? = null
) : AccompanistWebViewClient() {

    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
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
                when {
                    ".m3u8" in url -> onFound(url, headers)
                    url.endsWith(".mp4") || ".mp4?" in url -> onFound(url, headers)
                    url.endsWith(".ts") || ".ts?" in url -> onFound(url, headers)
                    ".mpd" in url -> onFound(url, headers)
                    isRangeRequest -> onFound(url, headers)
                }
            }
        }
        return super.shouldInterceptRequest(view, request)
    }
}
