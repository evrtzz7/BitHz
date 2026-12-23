package com.bithz.data.spotify

import android.content.Context
import com.bithz.data.DebugLog as Log
import com.bithz.data.model.SPOTIFY_MISSING_PREFIX
import com.bithz.data.model.SPOTIFY_PENDING_PREFIX
import com.bithz.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Persistent on-disk cache mapping a Spotify track ID to its resolved
 * multi-source [Song] (with a real playable/downloadable videoId).
 *
 * Ensures that:
 * - Opening a Spotify playlist never re-matches already-seen tracks.
 * - Updating a Spotify playlist only resolves newly added tracks.
 * - Tapping "Baixar tudo" on a fresh install can reuse resolved IDs
 *   across sessions and restarts.
 */
object SpotifyMatchCache {
    private const val TAG = "SpotifyMatchCache"
    private const val FILE_NAME = "spotify_matches.json"
    private const val CACHE_VERSION = 2
    private const val FLUSH_DEBOUNCE_MS = 600L

    private val lock = Any()
    private val cache = HashMap<String, Song>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val flushScheduled = AtomicBoolean(false)

    @Volatile
    private var file: File? = null

    @Volatile
    private var loaded = false

    fun init(context: Context) {
        ensureLoaded(context)
    }

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(lock) {
            if (loaded) return
            val target = File(context.applicationContext.filesDir, FILE_NAME)
            file = target
            if (target.exists()) {
                runCatching {
                    val text = target.readText(Charsets.UTF_8)
                    if (text.isNotBlank()) {
                        val root = JSONObject(text)
                        if (root.optInt("version", 0) != CACHE_VERSION) {
                            runCatching { target.delete() }
                            loaded = true
                            return@synchronized
                        }
                        val entries = root.optJSONObject("entries") ?: JSONObject()
                        val keys = entries.keys()
                        while (keys.hasNext()) {
                            val id = keys.next()
                            val obj = entries.optJSONObject(id) ?: continue
                            val videoId = obj.optString("videoId").trim()
                            if (videoId.isEmpty() ||
                                videoId.startsWith(SPOTIFY_PENDING_PREFIX) ||
                                videoId.startsWith(SPOTIFY_MISSING_PREFIX)
                            ) continue
                            cache[id] = Song(
                                videoId = videoId,
                                title = obj.optString("title"),
                                artist = obj.optString("artist"),
                                thumbnailUrl = obj.optString("thumbnailUrl").takeIf { it.isNotBlank() },
                                durationText = obj.optString("durationText").takeIf { it.isNotBlank() },
                                albumName = obj.optString("albumName").takeIf { it.isNotBlank() },
                            )
                        }
                    }
                }.onFailure {
                    Log.w(TAG, "failed to load match cache: ${it.message}")
                }
            }
            loaded = true
        }
    }

    fun get(spotifyTrackId: String): Song? {
        if (spotifyTrackId.isBlank()) return null
        return synchronized(lock) { cache[spotifyTrackId] }
    }

    fun put(spotifyTrackId: String, song: Song) {
        if (spotifyTrackId.isBlank()) return
        val vid = song.videoId
        if (vid.isBlank() || vid.startsWith(SPOTIFY_PENDING_PREFIX) || vid.startsWith(SPOTIFY_MISSING_PREFIX)) {
            return
        }
        synchronized(lock) {
            cache[spotifyTrackId] = song
        }
        scheduleFlush()
    }

    fun clear() {
        val target: File?
        synchronized(lock) {
            cache.clear()
            target = file
        }
        if (target != null) {
            scope.launch {
                runCatching { target.delete() }
            }
        }
    }

    private fun scheduleFlush() {
        if (!flushScheduled.compareAndSet(false, true)) return
        scope.launch {
            delay(FLUSH_DEBOUNCE_MS)
            flushScheduled.set(false)
            flushNow()
        }
    }

    private fun flushNow() {
        val target = file ?: return
        val snapshot: Map<String, Song> = synchronized(lock) { HashMap(cache) }
        runCatching {
            val entries = JSONObject()
            for ((id, song) in snapshot) {
                val obj = JSONObject().apply {
                    put("videoId", song.videoId)
                    put("title", song.title)
                    put("artist", song.artist)
                    if (!song.thumbnailUrl.isNullOrBlank()) put("thumbnailUrl", song.thumbnailUrl)
                    if (!song.durationText.isNullOrBlank()) put("durationText", song.durationText)
                    if (!song.albumName.isNullOrBlank()) put("albumName", song.albumName)
                }
                entries.put(id, obj)
            }
            val root = JSONObject().apply {
                put("version", CACHE_VERSION)
                put("entries", entries)
            }
            val tmp = File(target.parentFile, "$FILE_NAME.tmp")
            tmp.writeText(root.toString(), Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.writeText(root.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }.onFailure {
            Log.w(TAG, "failed to flush match cache: ${it.message}")
        }
    }
}
