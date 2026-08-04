package dev.datlag.burningseries.ui.navigation.screen.activate

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import com.kevinnzou.web.AccompanistWebViewClient
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

class WebViewClient(
    private val allowedHosts: ImmutableSet<String> = persistentSetOf(),
    private val onStreamFound: ((String) -> Unit)? = null
) : AccompanistWebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val host = request?.url?.host ?: return super.shouldOverrideUrlLoading(view, request)
        // Only block main-frame navigation away from allowed hosts.
        // Sub-frame (iframe) navigations to hoster pages must be allowed so the
        // hoster player renders inside the WebView — returning false lets them proceed.
        return if (request.isForMainFrame) !allowedHosts.contains(host) else false
    }

    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
        val onFound = onStreamFound
        if (onFound != null) {
            val url = request?.url?.toString()
            val host = request?.url?.host
            // Capture video stream URLs from external (non-SS/BS) hosts.
            // shouldInterceptRequest fires for ALL sub-resources including iframe content,
            // so the embedded hoster player's HLS/MP4 requests are caught here.
            if (url != null && host != null && !allowedHosts.contains(host)) {
                when {
                    ".m3u8" in url -> onFound(url)
                    url.endsWith(".mp4") || ".mp4?" in url -> onFound(url)
                    url.endsWith(".ts") || ".ts?" in url -> onFound(url)
                }
            }
        }
        return super.shouldInterceptRequest(view, request)
    }
}
