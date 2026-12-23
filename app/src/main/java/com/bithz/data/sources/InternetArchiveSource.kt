package com.bithz.data.sources

import com.bithz.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Built-in Internet Archive Audio source using the official unauthenticated
 * `archive.org/advancedsearch.php` and `/metadata/{id}` endpoints. Serves full
 * direct MP3/OGG/FLAC files when available.
 */
class InternetArchiveSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.INTERNET_ARCHIVE
    override val displayName: String
        get() = config.label.ifBlank { SourceKind.INTERNET_ARCHIVE.label }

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
                val safeQ = URLEncoder.encode("mediatype:audio AND ($query)", "UTF-8")
                val url = "https://archive.org/advancedsearch.php?q=$safeQ" +
                    "&fl[]=identifier&fl[]=title&fl[]=creator&rows=$limit&output=json"
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string().orEmpty()
                    val docs = json.parseToJsonElement(body).jsonObject["response"]
                        ?.jsonObject?.get("docs")?.jsonArray ?: return@withContext emptyList()
                    docs.mapNotNull { el ->
                        val obj = el as? JsonObject ?: return@mapNotNull null
                        val id = obj["identifier"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                            ?: return@mapNotNull null
                        val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                        if (title.isBlank()) return@mapNotNull null
                        val artistEl = obj["creator"]
                        val artist = when (artistEl) {
                            is kotlinx.serialization.json.JsonArray ->
                                artistEl.firstOrNull()?.jsonPrimitive?.contentOrNull.orEmpty()
                            else -> artistEl?.jsonPrimitive?.contentOrNull.orEmpty()
                        }.trim()
                        Song(
                            videoId = SourceRegistry.trackKey(config.id, id),
                            title = title,
                            artist = artist,
                            thumbnailUrl = "https://archive.org/services/img/$id",
                            sourceQuality = "HIGH",
                        )
                    }
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        if (trackId.isBlank()) return null
        return withContext(Dispatchers.IO) {
            try {
                val encodedId = URLEncoder.encode(trackId, "UTF-8")
                val req = Request.Builder()
                    .url("https://archive.org/metadata/$encodedId/files")
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val files = json.parseToJsonElement(resp.body?.string().orEmpty())
                        .jsonObject["result"]?.jsonArray ?: return@withContext null
                    val picked = files.mapNotNull { it as? JsonObject }.firstOrNull { obj ->
                        val name = obj["name"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                        name.endsWith(".flac") || name.endsWith(".mp3") || name.endsWith(".ogg")
                    } ?: return@withContext null
                    val name = picked["name"]?.jsonPrimitive?.contentOrNull ?: return@withContext null
                    val lower = name.lowercase()
                    val (codec, kbps, lossless) = when {
                        lower.endsWith(".flac") -> Triple("flac", null, true)
                        lower.endsWith(".ogg") -> Triple("opus", 160, false)
                        else -> Triple("mp3", 192, false)
                    }
                    val filePath = name.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
                    SourceStream(
                        url = "https://archive.org/download/$encodedId/$filePath",
                        format = StreamFormat(codec = codec, kbps = kbps, isLossless = lossless),
                    )
                }
            } catch (_: Throwable) {
                null
            }
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }
}
