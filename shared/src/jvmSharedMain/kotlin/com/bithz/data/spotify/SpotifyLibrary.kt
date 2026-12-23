package com.bithz.data.spotify

import com.bithz.data.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** A Spotify playlist's page id in the detail stack: this plus the playlist id (or [SpotifyLibrary.LIKED_ID]). */
const val SPOTIFY_PAGE_PREFIX = "spotify:playlist:"

data class SpotifyPlaylist(
    val id: String,
    val name: String,
    val owner: String?,
    val imageUrl: String?,
)

data class SpotifyTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Int,
    val imageUrl: String?,
)

object SpotifyLibrary {
    /** The web player's bearer, and its client token when there is one. */
    class Tokens(val bearer: String, val clientToken: String?)

    /**
     * Where the tokens come from: the phone mints them in a WebView, the desktop in JavaFX's.
     * Null tokens mean signed out or expired.
     */
    fun interface Auth {
        suspend fun tokens(): Tokens?
    }

    /** Installed by each application at start-up; until then every call fails as signed out. */
    @Volatile
    var auth: Auth? = null

    /** Optional callback invoked when Spotify returns 401/403 so callers can invalidate cached tokens and retry once. */
    @Volatile
    var onAuthExpired: (() -> Unit)? = null

    private const val WEB_API = "https://api.spotify.com/v1"

    private const val GQL = "https://api-partner.spotify.com/pathfinder/v2/query"
    private const val LIBRARY = "973e511ca44261fda7eebac8b653155e7caee3675abb4fb110cc1b8c78b091c3"
    private const val PLAYLIST = "346811f856fb0b7e4f6c59f8ebea78dd081c6e2fb01b77c954b26259d5fc6763"
    /** The pseudo-playlist id for the Liked Songs collection, which has no playlist uri. */
    const val LIKED_ID = "liked"
    /** Spotify's own Liked Songs artwork, the purple heart; the collection has no cover of its own. */
    private const val LIKED_COVER = "https://misc.scdn.co/liked-songs/liked-songs-640.png"
    private const val LIKED = "087278b20b743578a6262c2b0b4bcd20d879c503cc359a2285baf083ef944240"
    /** The phone's canvas client sent this one; kept so its requests look unchanged. */
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/122.0.0.0 Safari/537.36"
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val mediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile private var cachedPlaylists: List<SpotifyPlaylist>? = null

    fun cachedPlaylists(): List<SpotifyPlaylist>? = cachedPlaylists

    fun clearCache() {
        cachedPlaylists = null
    }

    /** Every playlist in the library, however many pages it takes. */
    suspend fun playlists(forceRefresh: Boolean = false): List<SpotifyPlaylist> = withContext(Dispatchers.IO) {
        if (!forceRefresh) cachedPlaylists?.let { return@withContext it }
        val headers = authHeaders()
        val collected = mutableListOf<SpotifyPlaylist>()
        var offset = 0
        while (true) {
            val (items, total, raw) = playlistPage(headers, offset)
            collected += items
            offset += raw
            if (raw == 0 || offset >= total) break
        }
        // Liked Songs is not a playlist to Spotify's library query, so it is
        // always offered first rather than depending on it turning up there.
        (listOf(SpotifyPlaylist(id = LIKED_ID, name = "Liked Songs", owner = null, imageUrl = LIKED_COVER)) + collected)
            .also { cachedPlaylists = it }
    }

    /**
     * Every track of a playlist, however long. [onPage] gets the running list
     * after each page, so a thousand-song playlist fills in as it loads
     * rather than appearing all at once at the end.
     */
    suspend fun tracks(
        playlistId: String,
        onPage: (List<SpotifyTrack>) -> Unit = {},
    ): List<SpotifyTrack> = withContext(Dispatchers.IO) {
        val headers = authHeaders()
        val collected = mutableListOf<SpotifyTrack>()
        var offset = 0
        while (true) {
            val (items, total, raw) = if (playlistId == LIKED_ID) {
                likedPage(headers, offset)
            } else {
                trackPage(headers, playlistId, offset)
            }
            collected += items
            offset += raw
            onPage(collected.toList())
            if (raw == 0 || offset >= total) break
        }
        collected
    }

    private fun playlistPage(headers: Map<String, String>, offset: Int): Triple<List<SpotifyPlaylist>, Int, Int> {
        val variables = buildJsonObject {
            putJsonArray("filters") { add("Playlists") }
            put("order", null as String?)
            put("textFilter", "")
            putJsonArray("features") {
                add("LIKED_SONGS")
                add("YOUR_EPISODES_V2")
                add("PRERELEASES")
                add("EVENTS")
            }
            put("limit", 50)
            put("offset", offset)
            put("flatten", true)
            putJsonArray("expandedFolders") {}
            put("folderUri", null as String?)
            put("includeFoldersWhenFlattening", false)
        }
        return parsePlaylistPage(gql("libraryV3", LIBRARY, variables, headers))
    }

    private fun trackPage(
        headers: Map<String, String>,
        playlistId: String,
        offset: Int,
    ): Triple<List<SpotifyTrack>, Int, Int> {
        val variables = buildJsonObject {
            put("uri", "spotify:playlist:$playlistId")
            put("offset", offset)
            put("limit", 100)
            put("enableWatchFeedEntrypoint", false)
        }
        return parseTrackPage(gql("fetchPlaylist", PLAYLIST, variables, headers))
    }

    /**
     * The playlist's cover at its largest. The library list only carries a
     * thumbnail, which looks soft once it fills a playlist page's header, so
     * the page asks for the real image after it opens.
     */
    suspend fun cover(playlistId: String): String? = withContext(Dispatchers.IO) {
        if (playlistId == LIKED_ID) return@withContext LIKED_COVER
        val variables = buildJsonObject {
            put("uri", "spotify:playlist:$playlistId")
            put("offset", 0)
            put("limit", 1)
            put("enableWatchFeedEntrypoint", false)
        }
        val root = gql("fetchPlaylist", PLAYLIST, variables, authHeaders())
        largestSource(root.obj("data")?.obj("playlistV2")?.obj("images"))
    }

    private fun likedPage(headers: Map<String, String>, offset: Int): Triple<List<SpotifyTrack>, Int, Int> {
        val variables = buildJsonObject {
            put("offset", offset)
            put("limit", 100)
        }
        return parseLikedPage(gql("fetchLibraryTracks", LIKED, variables, headers))
    }

    private suspend fun authHeaders(): Map<String, String> {
        val tokens = auth?.tokens()
            ?: throw IllegalStateException("Spotify sign-in expired")
        return buildMap {
            put("Authorization", "Bearer ${tokens.bearer}")
            put("Accept", "application/json")
            put("app-platform", "WebPlayer")
            put("Origin", "https://open.spotify.com")
            put("Referer", "https://open.spotify.com/")
            put("User-Agent", USER_AGENT)
            tokens.clientToken?.let { put("Client-Token", it) }
        }
    }

    private fun gql(operation: String, hash: String, variables: JsonObject, headers: Map<String, String>): JsonObject {
        val body = buildJsonObject {
            put("variables", variables)
            put("operationName", operation)
            putJsonObject("extensions") {
                putJsonObject("persistedQuery") {
                    put("version", 1)
                    put("sha256Hash", hash)
                }
            }
        }
        val request = Request.Builder()
            .url(GQL)
            .post(body.toString().toRequestBody(mediaType))
            .apply { headers.forEach { (name, value) -> header(name, value) } }
            .build()
        val text = Http.client.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("Spotify $operation failed (${response.code})")
            }
            payload
        }
        val root = json.parseToJsonElement(text).jsonObject
        val error = root.arr("errors")?.firstOrNull()?.jsonObject?.str("message")
        if (!error.isNullOrBlank()) throw IllegalStateException(error)
        return root
    }
    // ---- Spotify Web API 2026 Playlist & Liked Songs write routes ----------

    /** Creates a playlist for the signed-in Spotify account via POST /v1/me/playlists. */
    suspend fun createPlaylist(
        name: String,
        description: String = "",
        public: Boolean = false,
        collaborative: Boolean = false,
    ): SpotifyPlaylist = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "O nome da playlist não pode ficar vazio." }
        val payload = buildJsonObject {
            put("name", trimmed)
            put("description", description.trim())
            put("public", public)
            put("collaborative", collaborative)
        }.toString()
        val responseText = restRequest(
            method = "POST",
            url = "$WEB_API/me/playlists",
            bodyBytes = payload.toByteArray(Charsets.UTF_8),
            contentType = "application/json; charset=utf-8",
        )
        clearCache()
        val obj = json.parseToJsonElement(responseText).jsonObject
        SpotifyPlaylist(
            id = obj.str("id").orEmpty(),
            name = obj.str("name") ?: trimmed,
            owner = obj.obj("owner")?.str("display_name"),
            imageUrl = largestSource(obj.obj("images")),
        )
    }

    /** Updates playlist name, description, privacy or collaborative flag via PUT /v1/playlists/{id}. */
    suspend fun updatePlaylist(
        playlistId: String,
        name: String? = null,
        description: String? = null,
        public: Boolean? = null,
        collaborative: Boolean? = null,
    ) = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            name?.trim()?.takeIf { it.isNotEmpty() }?.let { put("name", it) }
            description?.let { put("description", it.trim()) }
            public?.let { put("public", it) }
            collaborative?.let { put("collaborative", it) }
        }.toString()
        restRequest(
            method = "PUT",
            url = "$WEB_API/playlists/$playlistId",
            bodyBytes = payload.toByteArray(Charsets.UTF_8),
            contentType = "application/json; charset=utf-8",
        )
        clearCache()
    }

    /** Uploads a raw Base64 JPEG (<= 256 KB, no JSON wrapper) via PUT /v1/playlists/{id}/images. */
    suspend fun uploadPlaylistCover(playlistId: String, jpegBase64: String) = withContext(Dispatchers.IO) {
        val clean = jpegBase64.trim()
        require(clean.isNotEmpty()) { "Imagem vazia." }
        restRequest(
            method = "PUT",
            url = "$WEB_API/playlists/$playlistId/images",
            bodyBytes = clean.toByteArray(Charsets.US_ASCII),
            contentType = "image/jpeg",
        )
        clearCache()
    }

    /** Adds up to 100 tracks per chunk via POST /v1/playlists/{id}/items. */
    suspend fun addTracks(playlistId: String, trackIds: List<String>, position: Int? = null) = withContext(Dispatchers.IO) {
        val uris = trackIds.map(::toTrackUri).distinct()
        for (chunk in uris.chunked(100)) {
            val payload = buildJsonObject {
                putJsonArray("uris") { chunk.forEach { add(it) } }
                position?.let { put("position", it) }
            }.toString()
            restRequest(
                method = "POST",
                url = "$WEB_API/playlists/$playlistId/items",
                bodyBytes = payload.toByteArray(Charsets.UTF_8),
                contentType = "application/json; charset=utf-8",
            )
        }
    }

    /** Removes tracks (max 100 per chunk) via DELETE /v1/playlists/{id}/items. */
    suspend fun removeTracks(playlistId: String, trackIds: List<String>, snapshotId: String? = null) = withContext(Dispatchers.IO) {
        val uris = trackIds.map(::toTrackUri)
        for (chunk in uris.chunked(100)) {
            val payload = buildJsonObject {
                putJsonArray("items") {
                    chunk.forEach { uri -> addJsonObject { put("uri", uri) } }
                }
                snapshotId?.takeIf { it.isNotBlank() }?.let { put("snapshot_id", it) }
            }.toString()
            restRequest(
                method = "DELETE",
                url = "$WEB_API/playlists/$playlistId/items",
                bodyBytes = payload.toByteArray(Charsets.UTF_8),
                contentType = "application/json; charset=utf-8",
            )
        }
    }

    /** Reorders tracks in a playlist via PUT /v1/playlists/{id}/items. */
    suspend fun reorderTracks(
        playlistId: String,
        rangeStart: Int,
        insertBefore: Int,
        rangeLength: Int = 1,
        snapshotId: String? = null,
    ) = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("range_start", rangeStart)
            put("insert_before", insertBefore)
            put("range_length", rangeLength)
            snapshotId?.takeIf { it.isNotBlank() }?.let { put("snapshot_id", it) }
        }.toString()
        restRequest(
            method = "PUT",
            url = "$WEB_API/playlists/$playlistId/items",
            bodyBytes = payload.toByteArray(Charsets.UTF_8),
            contentType = "application/json; charset=utf-8",
        )
    }

    /** Adds or removes a track from Liked Songs via PUT/DELETE /v1/me/library?uris=... */
    /** Searches tracks directly on Spotify Web API for the playlist "+ Add" sheet. */
    suspend fun searchTracks(query: String, limit: Int = 20): List<SpotifyTrack> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val encoded = java.net.URLEncoder.encode(trimmed, "UTF-8")
        val capped = limit.coerceIn(1, 30)
        val responseText = restRequest(
            method = "GET",
            url = "$WEB_API/search?q=$encoded&type=track&limit=$capped",
            bodyBytes = null,
            contentType = null,
        )
        val root = json.parseToJsonElement(responseText).jsonObject
        val items = root.obj("tracks")?.arr("items").orEmpty()
        items.mapNotNull { el ->
            val obj = el.jsonObject
            val id = obj.str("id") ?: return@mapNotNull null
            val title = obj.str("name").orEmpty()
            if (title.isBlank()) return@mapNotNull null
            val artist = obj.arr("artists").orEmpty()
                .mapNotNull { it.jsonObject.str("name")?.takeIf(String::isNotBlank) }
                .joinToString(", ")
            val album = obj.obj("album")
            val imageUrl = album?.arr("images")?.firstOrNull()?.jsonObject?.str("url")
            val durationMs = obj.int("duration_ms") ?: 0
            SpotifyTrack(
                id = id,
                title = title,
                artist = artist,
                album = album?.str("name"),
                durationMs = durationMs,
                imageUrl = imageUrl,
            )
        }
    }

    suspend fun setTrackLiked(trackId: String, liked: Boolean) = withContext(Dispatchers.IO) {
        val uri = toTrackUri(trackId)
        val encoded = java.net.URLEncoder.encode(uri, "UTF-8")
        restRequest(
            method = if (liked) "PUT" else "DELETE",
            url = "$WEB_API/me/library?uris=$encoded",
            bodyBytes = if (liked) ByteArray(0) else null,
            contentType = if (liked) "application/json" else null,
        )
    }

    private fun toTrackUri(trackIdOrUri: String): String {
        val trimmed = trackIdOrUri.trim()
        return if (trimmed.startsWith("spotify:track:")) trimmed else "spotify:track:$trimmed"
    }

    private suspend fun restRequest(
        method: String,
        url: String,
        bodyBytes: ByteArray?,
        contentType: String?,
        retried: Boolean = false,
    ): String {
        val headers = authHeaders()
        val requestBody = bodyBytes?.toRequestBody(contentType?.toMediaType())
        val request = Request.Builder()
            .url(url)
            .method(method, requestBody)
            .apply { headers.forEach { (name, value) -> header(name, value) } }
            .build()
        Http.client.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            if ((response.code == 401 || response.code == 403) && !retried) {
                onAuthExpired?.invoke()
                return restRequest(method, url, bodyBytes, contentType, retried = true)
            }
            if (response.code == 429 && !retried) {
                val waitSec = response.header("Retry-After")?.toLongOrNull()?.coerceIn(1L, 4L) ?: 2L
                kotlinx.coroutines.delay(waitSec * 1000L)
                return restRequest(method, url, bodyBytes, contentType, retried = true)
            }
            if (!response.isSuccessful) {
                val hint = when (response.code) {
                    429 -> "Limite temporário do Spotify (429). Aguarde alguns segundos e tente novamente."
                    401, 403 -> "Permissão negada pelo Spotify (${response.code}) para a sessão sp_dc."
                    else -> "Spotify $method falhou (${response.code})"
                }
                throw IllegalStateException(hint)
            }
            return payload
        }
    }
}

/** The playlists kept, the library's total, and how many entries the page held before filtering. */
internal fun parsePlaylistPage(root: JsonObject): Triple<List<SpotifyPlaylist>, Int, Int> {
    val library = root.obj("data")?.obj("me")?.obj("libraryV3")
        ?: throw IllegalStateException("Spotify library response was empty")
    val rawItems = library.arr("items").orEmpty()
    val items = rawItems.mapNotNull { element ->
        val wrapper = element.jsonObject.obj("item") ?: return@mapNotNull null
        val typeName = wrapper.str("__typename").orEmpty()
        if (!typeName.contains("Playlist", ignoreCase = true)) return@mapNotNull null
        val data = wrapper.obj("data") ?: return@mapNotNull null
        if (data.str("__typename") != "Playlist") return@mapNotNull null
        val uri = wrapper.str("_uri") ?: return@mapNotNull null
        val name = data.str("name").orEmpty()
        if (name.isBlank()) return@mapNotNull null
        SpotifyPlaylist(
            id = uri.substringAfterLast(":"),
            name = name,
            owner = data.obj("ownerV2")?.obj("data")?.str("name"),
            imageUrl = coverUrl(data.obj("images")),
        )
    }
    return Triple(items, library.int("totalCount") ?: rawItems.size, rawItems.size)
}

/** The tracks kept, the playlist's total, and how many entries the page held before filtering. */
internal fun parseTrackPage(root: JsonObject): Triple<List<SpotifyTrack>, Int, Int> {
    val content = root.obj("data")?.obj("playlistV2")?.obj("content")
        ?: throw IllegalStateException("Spotify playlist response was empty")
    val rawItems = content.arr("items").orEmpty()
    val items = rawItems.mapNotNull { element ->
        val data = element.jsonObject.obj("itemV2")?.obj("data") ?: return@mapNotNull null
        val title = data.str("name").orEmpty()
        if (title.isBlank()) return@mapNotNull null
        val uri = data.str("uri") ?: data.str("_uri") ?: return@mapNotNull null
        val artist = data.obj("artists")?.arr("items").orEmpty().mapNotNull { artist ->
            artist.jsonObject.obj("profile")?.str("name")?.takeIf { it.isNotBlank() }
        }.joinToString(", ")
        val album = data.obj("albumOfTrack")
        SpotifyTrack(
            id = uri.substringAfterLast(":"),
            title = title,
            artist = artist,
            album = album?.str("name"),
            durationMs = data.obj("duration")?.int("totalMilliseconds") ?: 0,
            imageUrl = album?.obj("coverArt")?.arr("sources")?.lastUrl(),
        )
    }
    return Triple(items, content.int("totalCount") ?: rawItems.size, rawItems.size)
}

/** The Liked Songs page: `me.library.tracks`, each entry wrapping the track under `track`. */
internal fun parseLikedPage(root: JsonObject): Triple<List<SpotifyTrack>, Int, Int> {
    val tracks = root.obj("data")?.obj("me")?.obj("library")?.obj("tracks")
        ?: throw IllegalStateException("Spotify liked songs response was empty")
    val rawItems = tracks.arr("items").orEmpty()
    val items = rawItems.mapNotNull { element ->
        val wrapper = element.jsonObject.obj("track") ?: return@mapNotNull null
        val data = wrapper.obj("data") ?: return@mapNotNull null
        val title = data.str("name").orEmpty()
        if (title.isBlank()) return@mapNotNull null
        val uri = wrapper.str("_uri") ?: data.str("uri") ?: return@mapNotNull null
        val album = data.obj("albumOfTrack")
        SpotifyTrack(
            id = uri.substringAfterLast(":"),
            title = title,
            artist = data.obj("artists")?.arr("items").orEmpty().mapNotNull { artist ->
                artist.jsonObject.obj("profile")?.str("name")?.takeIf { it.isNotBlank() }
            }.joinToString(", "),
            album = album?.str("name"),
            durationMs = (data.obj("trackDuration") ?: data.obj("duration"))?.int("totalMilliseconds") ?: 0,
            imageUrl = album?.obj("coverArt")?.arr("sources")?.lastUrl(),
        )
    }
    return Triple(items, tracks.int("totalCount") ?: rawItems.size, rawItems.size)
}

/**
 * The widest source of an image's first entry. Spotify lists a playlist's
 * sizes in no fixed order — a 60px thumbnail can come last — so the list is
 * read by width rather than by position.
 */
private fun largestSource(images: JsonObject?): String? =
    images?.arr("items")?.firstOrNull()?.jsonObject?.arr("sources")
        ?.mapNotNull { source ->
            val url = source.jsonObject.str("url") ?: return@mapNotNull null
            url to (source.jsonObject.int("width") ?: 0)
        }
        ?.maxByOrNull { it.second }
        ?.first

private fun coverUrl(images: JsonObject?): String? = largestSource(images)

private fun JsonArray.lastUrl(): String? =
    mapNotNull { it.jsonObject.str("url") }.lastOrNull()

private fun JsonObject.obj(key: String): JsonObject? =
    this[key]?.takeIf { it !is JsonNull }?.let { runCatching { it.jsonObject }.getOrNull() }

private fun JsonObject.arr(key: String): JsonArray? =
    this[key]?.takeIf { it !is JsonNull }?.let { runCatching { it.jsonArray }.getOrNull() }

private fun JsonObject.str(key: String): String? =
    this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.contentOrNull

private fun JsonObject.int(key: String): Int? =
    this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.intOrNull
