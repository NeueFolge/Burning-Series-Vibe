package dev.neuefolge.burningseriesvibe.settings.model

import androidx.datastore.core.okio.OkioSerializer
import dev.datlag.tooling.async.suspendCatching
import io.github.aakira.napier.Napier
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.protobuf.ProtoNumber
import okio.BufferedSink
import okio.BufferedSource

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class AppSettings(
    @ProtoNumber(1) val language: Language?,
    @ProtoNumber(2) val startCounter: Int = 1,
    @ProtoNumber(3) val subtitleLanguage: String? = null,
    @ProtoNumber(4) val openSubtitlesUser: String? = null,
    @ProtoNumber(5) val openSubtitlesPass: String? = null
) {
    companion object SettingsSerializer : OkioSerializer<AppSettings> {
        override val defaultValue: AppSettings = AppSettings(
            language = null,
        )

        private val protobuf = ProtoBuf.Default

        override suspend fun readFrom(source: BufferedSource): AppSettings {
            return suspendCatching {
                protobuf.decodeFromByteArray<AppSettings>(source.readByteArray())
            }.onFailure {
                Napier.e("Failed to decode AppSettings, falling back to defaults", it)
            }.getOrNull() ?: defaultValue
        }

        override suspend fun writeTo(t: AppSettings, sink: BufferedSink) {
            suspendCatching {
                sink.write(protobuf.encodeToByteArray(t))
                sink.emit()
            }.onFailure {
                Napier.e("Failed to persist AppSettings", it)
            }
        }
    }
}
