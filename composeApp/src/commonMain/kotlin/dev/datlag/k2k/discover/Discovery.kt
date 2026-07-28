package dev.datlag.k2k.discover

import dev.datlag.k2k.Host
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface Discovery {
    val peers: StateFlow<Set<Host>>
    fun show(name: String, filterMatch: String = "") {}
    fun hide() {}
    fun search(filter: Regex? = null) {}
    fun lose() {}
    fun close() {}

    class Builder {
        fun setShowTimeout(ms: Long) {}
        fun setSearchTimeout(ms: Long) {}
        fun setPort(port: Int) {}
        fun setSearchTimeoutListener(listener: () -> Unit) {}
        fun setHostIsClient(isClient: Boolean) {}
        fun setHostFilter(filter: Regex) {}
    }
}

fun CoroutineScope.discovery(block: Discovery.Builder.() -> Unit): Discovery {
    Discovery.Builder().block()
    return object : Discovery {
        override val peers: StateFlow<Set<Host>> = MutableStateFlow(persistentSetOf())
    }
}
