package com.bithz.data.sources

import com.bithz.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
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
 * Built-in Invidious API source. Discovers live HTTPS+API instances from
 * `https://api.invidious.io/instances.json` (cached 30 min) and falls back
 * across them for both search and full-track adaptive audio streams.
 */
class InvidiousSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.INVIDIOUS
    override val displayName: String
        get() = config.label.ifBlank { SourceKind.INVIDIOUS.label }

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
            for (base in activeInstances().take(4)) {
                val songs = try {
                    val req = Request.Builder()
                        .url("$base/api/v1/search?q=$encoded&type=video")
                        .header("Accept", "application/json")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        val arr = json.parseToJsonElement(body).jsonArray
                        arr.take(limit).mapNotNull { el ->
                            val obj = el as? JsonObject ?: return@mapNotNull null
                            val id = obj["videoId"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                                ?: return@mapNotNull null
                            val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                            if (title.isBlank()) return@mapNotNull null
                            val artist = obj["author"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                            val durationSec = obj["lengthSeconds"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
                            val thumbs = obj["videoThumbnails"] as? JsonArray
                            val thumb = (thumbs?.firstOrNull() as? JsonObject)
                                ?.get("url")?.jsonPrimitive?.contentOrNull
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
            for (base in activeInstances().take(4)) {
                val result = try {
                    val req = Request.Builder()
                        .url("$base/api/v1/videos/$encodedId")
                        .header("Accept", "application/json")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use null
                        val root = json.parseToJsonElement(body).jsonObject
                        val durationSec = root["lengthSeconds"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
                        val formats = root["adaptiveFormats"]?.jsonArray ?: return@use null
                        var bestUrl: String? = null
                        var bestBitrate = 0
                        var bestCodec = "mp4"
                        for (el in formats) {
                            val obj = el as? JsonObject ?: continue
                            val type = obj["type"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                            if (!type.startsWith("audio/")) continue
                            val url = obj["url"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: continue
                            val bitrate = obj["bitrate"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
                            val container = obj["container"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                            if (bitrate >= bestBitrate) {
                                bestBitrate = bitrate
                                bestUrl = url
                                bestCodec = when {
                                    "m4a" in container || "mp4" in type -> "mp4"
                                    "opus" in type || "webm" in container -> "opus"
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

    private fun activeInstances(): List<String> {
        val now = System.currentTimeMillis()
        val cached = cachedInstances
        if (cached.isNotEmpty() && now - cachedAtMs < CACHE_TTL_MS) return cached
        val fetched = try {
            val req = Request.Builder()
                .url("https://api.invidious.io/instances.json")
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val arr = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonArray
                arr.mapNotNull { entry ->
                    val pair = entry as? JsonArray ?: return@mapNotNull null
                    val meta = pair.getOrNull(1) as? JsonObject ?: return@mapNotNull null
                    val type = meta["type"]?.jsonPrimitive?.contentOrNull
                    val api = meta["api"]?.jsonPrimitive?.booleanOrNull == true
                    val uri = meta["uri"]?.jsonPrimitive?.contentOrNull?.trimEnd('/')
                    if (type == "https" && api && !uri.isNullOrBlank()) uri else null
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Throwable) {
            emptyList()
        }
        val result = fetched.ifEmpty { FALLBACK_INSTANCES }
        cachedInstances = result
        cachedAtMs = now
        return result
    }

    companion object {
        private const val CACHE_TTL_MS = 30L * 60L * 1000L
        @Volatile private var cachedInstances: List<String> = emptyList()
        @Volatile private var cachedAtMs: Long = 0L
        private val FALLBACK_INSTANCES = listOf(
            "https://inv.nadeko.net",
            "https://invidious.nerdvpn.de",
        )
        private val json = Json { ignoreUnknownKeys = true }
        private val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }
}
