package dev.datlag.burningseries.github.model

import dev.datlag.burningseries.github.compareVersions
import dev.datlag.burningseries.github.toVersionOrNull
import dev.datlag.burningseries.model.serializer.SerializableImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class GitHubRelease(
    @SerialName("html_url") val url: String? = null,
    @SerialName("tag_name") val tagName: String,
    @SerialName("name") val title: String? = null,
    @SerialName("draft") val isDraft: Boolean = false,
    @SerialName("prerelease") val isPrerelease: Boolean = false,
    @SerialName("assets") val assets: SerializableImmutableSet<Asset> = persistentSetOf()
) {

    @Transient
    val androidAsset = assets.maxByOrNull { it.apkIdentifier }?.takeIf { it.hasAnyApkIdentifier }

    fun asUpdateOrNull(currentVersion: String?): GitHubRelease? {
        val current = currentVersion?.toVersionOrNull() ?: return null
        val latest = tagName.toVersionOrNull() ?: return null

        return if (compareVersions(latest, current) > 0) this else null
    }
}
