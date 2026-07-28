package dev.datlag.burningseries.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Movie(
    @SerialName("_id") val id: String,
    @SerialName("title") val title: String? = null,
    @SerialName("year") private val _year: String? = null,
    @SerialName("genres") private val _genres: String? = null
) {
    @Transient
    val year: Int? = _year?.toIntOrNull()

    @Transient
    val genres: List<String> = _genres
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotBlank() }
        ?: emptyList()
}
