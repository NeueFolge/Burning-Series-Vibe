package dev.neuefolge.burningseriesvibe.ui.navigation.screen.video

import androidx.media3.cast.DefaultMediaItemConverter
import androidx.media3.cast.MediaItemConverter
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaQueueItem
import com.google.android.gms.cast.MediaTrack

class SubtitleMediaItemConverter : MediaItemConverter {

    private val default = DefaultMediaItemConverter()

    override fun toMediaItem(item: MediaQueueItem): MediaItem = default.toMediaItem(item)

    override fun toMediaQueueItem(mediaItem: MediaItem): MediaQueueItem {
        val queueItem = default.toMediaQueueItem(mediaItem)
        val subtitleConfig = mediaItem.localConfiguration?.subtitleConfigurations?.firstOrNull()
        val oldMedia = queueItem.media

        if (subtitleConfig == null || oldMedia == null) {
            return queueItem
        }

        val track = MediaTrack.Builder(SUBTITLE_TRACK_ID, MediaTrack.TYPE_TEXT)
            .setSubtype(MediaTrack.SUBTYPE_SUBTITLES)
            .setContentId(subtitleConfig.uri.toString())
            .setContentType("text/vtt")
            .setLanguage(subtitleConfig.language ?: "und")
            .setName(subtitleConfig.language ?: "Subtitle")
            .build()

        val newMedia = MediaInfo.Builder(oldMedia.contentId, oldMedia.contentType ?: MimeTypes.VIDEO_UNKNOWN)
            .setContentUrl(oldMedia.contentUrl ?: oldMedia.contentId)
            .setStreamType(oldMedia.streamType)
            .setStreamDuration(oldMedia.streamDuration)
            .setMetadata(oldMedia.metadata)
            .setCustomData(oldMedia.customData)
            .setMediaTracks(listOf(track))
            .build()

        return MediaQueueItem.Builder(newMedia)
            .setActiveTrackIds(longArrayOf(SUBTITLE_TRACK_ID))
            .setAutoplay(queueItem.autoplay)
            .build()
    }

    companion object {
        private const val SUBTITLE_TRACK_ID = 1L
    }
}
