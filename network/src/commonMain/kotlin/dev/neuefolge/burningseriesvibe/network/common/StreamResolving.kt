package dev.neuefolge.burningseriesvibe.network.common

import dev.neuefolge.burningseriesvibe.model.DirectLink
import dev.datlag.skeo.Skeo
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient

suspend fun resolveStreamUrls(url: String, client: HttpClient, streamClient: HttpClient?): Set<String> {
    val primary = suspendCatching {
        Skeo.resolveStreams(url, streamClient ?: client)
    }.getOrNull().orEmpty()
    return primary.ifEmpty {
        if (streamClient != null) {
            suspendCatching { Skeo.resolveStreams(url, client) }.getOrNull().orEmpty()
        } else {
            emptySet()
        }
    }
}

fun Collection<String>.toDirectLinks(): List<DirectLink> {
    return Skeo.filterNotSample(this)
        .map { DirectLink(it) }
        .map { it.copy(url = it.url.replace("&amp;", "&")) }
}
