package com.bithz.data.sources

import com.bithz.data.innertube.StreamResolver
import com.bithz.data.model.Song
import com.bithz.playback.StreamContainer
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.exceptions.SoundCloudGoPlusContentException
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfoItem

/**
 * Built-in SoundCloud music source powered by NewPipeExtractor's
 * [ServiceList.SoundCloud] (already bundled with the app).
 *
 * Returns real playable/downloadable audio for non-Go+ tracks: prefers
 * progressive HTTP MP3/Opus/M4A streams and falls back to HLS when a track
 * only exposes HLS playlists.
 */
class SoundCloudSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.SOUNDCLOUD
    override val displayName: String
        get() = config.label.ifBlank { SourceKind.SOUNDCLOUD.label }

    override suspend fun health(): SourceHealth = SourceHealth.Ok()

    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
        target: TrackMatcher.Target?,
    ): List<Song> {
        if (query.isBlank()) return emptyList()
        return try {
            StreamResolver.ensureNewPipeReady()
            val extractor = ServiceList.SoundCloud.getSearchExtractor(
                query,
                listOf("tracks"),
                "",
            )
            extractor.fetchPage()
            val items = extractor.initialPage.items
                .filterIsInstance<StreamInfoItem>()
                .take(limit)

            items.mapNotNull { item ->
                val url = item.url?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val durationSec = item.duration.takeIf { it > 0L }?.toInt()
                val thumb = item.thumbnails.filter { !it.url.isNullOrBlank() }.maxByOrNull { it.width }?.url
                Song(
                    videoId = SourceRegistry.trackKey(config.id, url),
                    title = item.name.orEmpty().trim(),
                    artist = item.uploaderName.orEmpty().trim(),
                    thumbnailUrl = thumb,
                    durationText = durationSec?.let { "%d:%02d".format(it / 60, it % 60) },
                    sourceQuality = "HIGH",
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Throwable) {
            emptyList()
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        if (trackId.isBlank()) return null
        return try {
            StreamResolver.ensureNewPipeReady()
            val extractor = ServiceList.SoundCloud.getStreamExtractor(trackId)
            try {
                extractor.fetchPage()
            } catch (_: SoundCloudGoPlusContentException) {
                return null
            }
            val audioStreams = extractor.audioStreams
            val durationSec = extractor.length.takeIf { it > 0L }?.toInt()

            val progressive = audioStreams
                .filter { it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP && !it.content.isNullOrBlank() }
                .maxByOrNull { it.averageBitrate }
            if (progressive != null) {
                return toSourceStream(progressive, durationSec)
            }

            val hls = audioStreams
                .filter { it.deliveryMethod == DeliveryMethod.HLS && !it.content.isNullOrBlank() }
                .maxByOrNull { it.averageBitrate }
            if (hls != null) {
                val url = hls.content
                StreamContainer.declare(url, "hls")
                return SourceStream(
                    url = url,
                    format = StreamFormat(
                        codec = "m3u8",
                        kbps = hls.averageBitrate.takeIf { it > 0 } ?: 128,
                    ),
                    durationSec = durationSec,
                )
            }

            val hlsUrl = extractor.hlsUrl
            if (!hlsUrl.isNullOrBlank()) {
                StreamContainer.declare(hlsUrl, "hls")
                return SourceStream(
                    url = hlsUrl,
                    format = StreamFormat(codec = "m3u8", kbps = 128),
                    durationSec = durationSec,
                )
            }
            null
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Throwable) {
            null
        }
    }

    private fun toSourceStream(stream: AudioStream, durationSec: Int?): SourceStream {
        val ext = stream.format?.suffix?.lowercase(java.util.Locale.ROOT).orEmpty()
        val codec = when {
            ext == "mp3" -> "mp3"
            ext == "opus" || ext == "ogg" -> "opus"
            ext == "m4a" || ext == "mp4" -> "mp4"
            else -> "mp3"
        }
        return SourceStream(
            url = stream.content,
            format = StreamFormat(
                codec = codec,
                kbps = stream.averageBitrate.takeIf { it > 0 } ?: 128,
            ),
            durationSec = durationSec,
        )
    }
}
