package dev.neuefolge.burningseriesvibe.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DirectLink(
    @SerialName("url") val url: String,
    @SerialName("headers") val headers: Map<String, String> = emptyMap(),
    @SerialName("provider") val provider: String? = null
)
