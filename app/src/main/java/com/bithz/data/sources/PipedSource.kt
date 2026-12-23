package com.bithz.data.sources

import com.bithz.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Built-in Piped API source using public federated instances with automatic
 * failover. Useful as a YouTube fallback when direct InnerTube is throttled.
 */
class PipedSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.PIPED
    override val displayName: String
        get() = config.label.ifBlank { SourceKind.PIPED.label }

    override suspend fun health(): SourceHealth = SourceHealth.Ok()

    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
        target: TrackMatcher.Target?,
    ): List<Song> {
        if (query.isBlank()) return emptyList()
        return withContext(Dispatchers.IO) {
            val encoded = URLEncoder.encode(query, "UTF-8")
            for (base in instances()) {
                val songs = try {
                    val req = Request.Builder()
                        .url("$base/search?q=$encoded&filter=music_songs")
                        .header("Accept", "application/json")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        val root = json.parseToJsonElement(body).jsonObject
                        val items = root["items"]?.jsonArray ?: return@use emptyList()
                        items.take(limit).mapNotNull { el ->
                            val obj = el as? JsonObject ?: return@mapNotNull null
                            val rawUrl = obj["url"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                            val id = rawUrl.substringAfter("v=", "").substringBefore("&")
                                .takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                            if (title.isBlank()) return@mapNotNull null
                            val artist = obj["uploaderName"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                            val durationSec = obj["duration"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
                            val thumb = obj["thumbnail"]?.jsonPrimitive?.contentOrNull
                            Song(
                                videoId = SourceRegistry.trackKey(config.id, id),
                                title = title,
                                artist = artist,
                                thumbnailUrl = thumb,
                                durationText = durationSec?.let { "%d:%02d".format(it / 60, it % 60) },
                                sourceQuality = "HIGH",
                            )
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    emptyList()
                }
                if (songs.isNotEmpty()) return@withContext songs
            }
            emptyList()
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        if (trackId.isBlank()) return null
        return withContext(Dispatchers.IO) {
            val encodedId = URLEncoder.encode(trackId, "UTF-8")
            for (base in instances()) {
                val result = try {
                    val req = Request.Builder()
                        .url("$base/streams/$encodedId")
                        .header("Accept", "application/json")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use null
                        val root = json.parseToJsonElement(body).jsonObject
                        val durationSec = root["duration"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
                        val audioStreams = root["audioStreams"]?.jsonArray ?: return@use null
                        var bestUrl: String? = null
                        var bestBitrate = 0
                        var bestCodec = "mp4"
                        for (el in audioStreams) {
                            val obj = el as? JsonObject ?: continue
                            val url = obj["url"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: continue
                            val bitrate = obj["bitrate"]?.jsonPrimitive?.intOrNull ?: 0
                            val mime = obj["mimeType"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                            val format = obj["format"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                            if (bitrate >= bestBitrate) {
                                bestBitrate = bitrate
                                bestUrl = url
                                bestCodec = when {
                                    "m4a" in format || "mp4" in mime -> "mp4"
                                    "opus" in mime || "webm" in format -> "opus"
                                    else -> "mp4"
                                }
                            }
                        }
                        bestUrl?.let {
                            SourceStream(
                                url = it,
                                format = StreamFormat(
                                    codec = bestCodec,
                                    kbps = (bestBitrate / 1000).takeIf { k -> k > 0 } ?: 128,
                                    kbpsInferred = bestBitrate <= 0,
                                ),
                                durationSec = durationSec,
                            )
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    null
                }
                if (result != null) return@withContext result
            }
            null
        }
    }

    private fun instances(): List<String> = DEFAULT_INSTANCES

    companion object {
        private val DEFAULT_INSTANCES = listOf(
            "https://pipedapi.kavin.rocks",
            "https://pipedapi.leptons.xyz",
            "https://api.piped.private.coffee",
        )
        private val json = Json { ignoreUnknownKeys = true }
        private val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }
}
