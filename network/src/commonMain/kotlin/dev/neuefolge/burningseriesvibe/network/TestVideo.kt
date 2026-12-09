package dev.neuefolge.burningseriesvibe.network

import dev.neuefolge.burningseriesvibe.model.DirectLink
import io.ktor.http.parseUrl
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toImmutableSet

data object TestVideo {

    private val testVideoHosts = setOf(
        "test-videos.co.uk",
        "test-streams.mux.dev",
        "bbb3d.renderfarming.net"
    )

    fun filter(list: Collection<DirectLink>): ImmutableSet<DirectLink> {
        return list.filterNot { link ->
            val url = parseUrl(link.url) ?: return@filterNot false

            testVideoHosts.any {
                it.equals(url.host, ignoreCase = true)
            }
        }.toImmutableSet()
    }
}