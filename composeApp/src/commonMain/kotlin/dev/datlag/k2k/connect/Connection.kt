package dev.datlag.k2k.connect

import dev.datlag.k2k.Host
import kotlinx.coroutines.CoroutineScope

interface Connection {
    fun receive(listener: suspend (ByteArray) -> Unit)
    suspend fun sendNow(byteArray: ByteArray, host: Host) {}
    fun close() {}

    class Builder {
        fun setPort(port: Int) {}
    }
}

fun CoroutineScope.connection(block: Connection.Builder.() -> Unit): Connection {
    Connection.Builder().block()
    return object : Connection {
        override fun receive(listener: suspend (ByteArray) -> Unit) {}
        override suspend fun sendNow(byteArray: ByteArray, host: Host) {}
    }
}
