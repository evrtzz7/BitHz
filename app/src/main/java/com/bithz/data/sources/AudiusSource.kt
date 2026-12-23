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
 * Built-in Audius music source using the free, unauthenticated public
 * discovery API (`https://api.audius.co/v1`). Serves full-length MP3 streams.
 */
class AudiusSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.AUDIUS
    override val displayName: String
        get() = config.label.ifBlank { SourceKind.AUDIUS.label }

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
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = "$API_BASE/tracks/search?query=$encoded&app_name=$APP_NAME"
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@withContext emptyList()
                    val root = json.parseToJsonElement(body).jsonObject
                    val data = root["data"]?.jsonArray ?: return@withContext emptyList()
                    data.take(limit).mapNotNull { el ->
                        val obj = el as? JsonObject ?: return@mapNotNull null
                        val id = obj["id"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                            ?: return@mapNotNull null
                        val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                        if (title.isBlank()) return@mapNotNull null
                        val user = obj["user"] as? JsonObject
                        val artist = user?.get("name")?.jsonPrimitive?.contentOrNull?.trim()
                            ?: user?.get("handle")?.jsonPrimitive?.contentOrNull?.trim()
                            ?: ""
                        val durationSec = obj["duration"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
                        val artwork = obj["artwork"] as? JsonObject
                        val thumb = artwork?.get("480x480")?.jsonPrimitive?.contentOrNull
                            ?: artwork?.get("1000x1000")?.jsonPrimitive?.contentOrNull
                            ?: artwork?.get("150x150")?.jsonPrimitive?.contentOrNull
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
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        if (trackId.isBlank()) return null
        val encodedId = URLEncoder.encode(trackId, "UTF-8")
        val url = "$API_BASE/tracks/$encodedId/stream?app_name=$APP_NAME"
        return SourceStream(
            url = url,
            format = StreamFormat(codec = "mp3", kbps = 320, kbpsInferred = true),
        )
    }

    companion object {
        private const val API_BASE = "https://api.audius.co/v1"
        private const val APP_NAME = "BitHz"
        private val json = Json { ignoreUnknownKeys = true }
        private val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
