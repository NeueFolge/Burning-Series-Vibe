package dev.neuefolge.burningseriesvibe.model

data class SubtitleTrack(
    val language: String,
    val fileId: Int,
    val release: String
)

data class ResolvedSubtitle(
    val track: SubtitleTrack,
    val url: String
)
