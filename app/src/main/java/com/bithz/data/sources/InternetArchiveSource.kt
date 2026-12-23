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
                    if (body.isBlank()) return@withContext emptyList()
                    val docs = json.parseToJsonElement(body).jsonObject["response"]
                        ?.jsonObject?.get("docs")?.jsonArray ?: return@withContext emptyList()
                    docs.mapNotNull { el ->
                        val obj = el as? JsonObject ?: return@mapNotNull null
                        val id = obj["identifier"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                            ?: return@mapNotNull null
                        val titleEl = obj["title"]
                        val title = when (titleEl) {
                            is kotlinx.serialization.json.JsonArray ->
                                titleEl.firstOrNull()?.jsonPrimitive?.contentOrNull.orEmpty()
                            else -> titleEl?.jsonPrimitive?.contentOrNull.orEmpty()
                        }.trim()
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
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Throwable) {
                emptyList()
            }
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        if (trackId.isBlank()) return null
        return withContext(Dispatchers.IO) {
            try {
                val encodedId = URLEncoder.encode(trackId, "UTF-8").replace("+", "%20")
                val req = Request.Builder()
                    .url("https://archive.org/metadata/$encodedId/files")
                    .header("Accept", "application/json")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@withContext null
                    val files = json.parseToJsonElement(body)
                        .jsonObject["result"]?.jsonArray ?: return@withContext null
                    val candidates = files.mapNotNull { it as? JsonObject }.mapNotNull { obj ->
                        val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        val lower = name.lowercase(java.util.Locale.ROOT)
                        when {
                            lower.endsWith(".flac") -> name to 0
                            lower.endsWith(".mp3") && !lower.contains("_64kb") -> name to 1
                            lower.endsWith(".ogg") -> name to 2
                            lower.endsWith(".mp3") -> name to 3
                            else -> null
                        }
                    }
                    val picked = candidates.minByOrNull { it.second }?.first ?: return@withContext null
                    val lower = picked.lowercase(java.util.Locale.ROOT)
                    val (codec, kbps) = when {
                        lower.endsWith(".flac") -> "flac" to null
                        lower.endsWith(".ogg") -> "opus" to 160
                        else -> "mp3" to 192
                    }
                    val filePath = picked.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
                    SourceStream(
                        url = "https://archive.org/download/$encodedId/$filePath",
                        format = StreamFormat(codec = codec, kbps = kbps, kbpsInferred = kbps != null),
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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
