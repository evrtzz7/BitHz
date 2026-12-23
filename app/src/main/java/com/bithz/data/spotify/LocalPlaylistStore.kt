package com.bithz.data.spotify

import android.content.Context
import android.content.SharedPreferences
import com.bithz.data.model.Song
import com.bithz.playback.smart.MixStyle
import com.bithz.playback.smart.MixEffectMode
import com.bithz.playback.smart.MixEqMode
import com.bithz.playback.smart.MixVolumeCurve
import com.bithz.playback.smart.TrackTransitionConfig
import com.bithz.playback.smart.PlaylistMixConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class LocalPlaylist(
    val id: String,
    val title: String,
    val songs: List<Song>,
    val mixConfig: PlaylistMixConfig? = null,
) {
    val browseId: String get() = "local:playlist:$id"
}

object LocalPlaylistStore {
    private const val PREF_NAME = "bitchord_local_playlists"
    private const val KEY_PLAYLISTS = "playlists_json"
    private const val KEY_EXTERNAL_MIX = "external_mix_json"

    private lateinit var prefs: SharedPreferences

    @Volatile
    var activePlaybackPlaylistId: String? = null

    private val _playlists = MutableStateFlow<List<LocalPlaylist>>(emptyList())
    val playlists = _playlists.asStateFlow()

    private val _externalMixConfigs = MutableStateFlow<Map<String, PlaylistMixConfig>>(emptyMap())
    val externalMixConfigs = _externalMixConfigs.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        load()
    }

    private fun load() {
        if (!this::prefs.isInitialized) return
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return
        runCatching {
            val list = mutableListOf<LocalPlaylist>()
            val jsonArray = JSONArray(raw)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getString("id")
                val title = obj.getString("title")
                val songsArray = obj.getJSONArray("songs")
                val songs = mutableListOf<Song>()
                for (j in 0 until songsArray.length()) {
                    val sObj = songsArray.getJSONObject(j)
                    val song = Song(
                        videoId = sObj.optString("videoId", ""),
                        title = sObj.optString("title", ""),
                        artist = sObj.optString("artist", ""),
                        thumbnailUrl = sObj.optString("thumbnailUrl", null).takeIf { !it.isNullOrBlank() && it != "null" },
                        durationText = sObj.optString("durationText", null).takeIf { !it.isNullOrBlank() && it != "null" },
                        artistId = sObj.optString("artistId", null).takeIf { !it.isNullOrBlank() && it != "null" },
                        albumId = sObj.optString("albumId", null).takeIf { !it.isNullOrBlank() && it != "null" },
                        albumName = sObj.optString("albumName", null).takeIf { !it.isNullOrBlank() && it != "null" },
                        isVideo = sObj.optBoolean("isVideo", false),
                    )
                    songs.add(song)
                }
                val mixConfig = obj.optJSONObject("mixConfig")?.let { decodeMixConfig(it) }
                list.add(LocalPlaylist(id, title, songs, mixConfig))
            }
            _playlists.value = list
        }
        val rawMix = prefs.getString(KEY_EXTERNAL_MIX, null) ?: return
        runCatching {
            val map = mutableMapOf<String, PlaylistMixConfig>()
            val obj = JSONObject(rawMix)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val m = obj.optJSONObject(key) ?: continue
                map[key] = decodeMixConfig(m)
            }
            _externalMixConfigs.value = map
        }
    }

    fun savePlaylist(title: String, songs: List<Song>): LocalPlaylist {
        val id = "sp_local_" + System.currentTimeMillis()
        val playlist = LocalPlaylist(id = id, title = title, songs = songs)
        val updated = listOf(playlist) + _playlists.value.filterNot { it.id == id }
        _playlists.value = updated
        persist(updated)
        return playlist
    }

    fun deletePlaylist(id: String) {
        val updated = _playlists.value.filterNot { it.id == id || it.browseId == id || it.id == id.removePrefix("local:playlist:") }
        _playlists.value = updated
        persist(updated)
    }

    fun renamePlaylist(id: String, newTitle: String) {
        val cleanId = id.removePrefix("local:playlist:").removePrefix("VL")
        val updated = _playlists.value.map {
            if (it.id == cleanId || it.id == id || it.browseId == id) {
                it.copy(title = newTitle)
            } else it
        }
        _playlists.value = updated
        persist(updated)
    }

    /**
     * Takes one row of [song] out of the playlist at [browseId]. The first
     * copy, when the playlist holds it twice: rows here carry no per-row id
     * to say which copy was picked, and they play the same either way.
     */
    fun removeSong(browseId: String, song: Song) {
        val updated = _playlists.value.map { playlist ->
            if (playlist.browseId != browseId) return@map playlist
            val index = playlist.songs.indexOfFirst { it.videoId == song.videoId }
            if (index < 0) playlist else playlist.copy(songs = playlist.songs.filterIndexed { i, _ -> i != index })
        }
        _playlists.value = updated
        persist(updated)
    }

    /** Puts [song] at the end of the playlist at [browseId], unless it is there already. */
    fun addSong(browseId: String, song: Song) {
        val target = getPlaylist(browseId)?.id ?: return
        val updated = _playlists.value.map { playlist ->
            if (playlist.id != target || playlist.songs.any { it.videoId == song.videoId }) {
                playlist
            } else {
                playlist.copy(songs = playlist.songs + song)
            }
        }
        _playlists.value = updated
        persist(updated)
    }

    fun updateMixConfig(id: String, config: PlaylistMixConfig?) {
        val cleanId = id.removePrefix("local:playlist:").removePrefix("VL")
        val localMatch = _playlists.value.any { it.id == cleanId || it.id == id || it.browseId == id }
        if (localMatch) {
            val updated = _playlists.value.map {
                if (it.id == cleanId || it.id == id || it.browseId == id) {
                    it.copy(mixConfig = config)
                } else it
            }
            _playlists.value = updated
            persist(updated)
        } else {
            val nextMap = _externalMixConfigs.value.toMutableMap()
            if (config == null) nextMap.remove(id) else nextMap[id] = config
            _externalMixConfigs.value = nextMap
            persistExternalMix(nextMap)
        }
    }

    fun getMixConfig(id: String?): PlaylistMixConfig? {
        if (id.isNullOrBlank()) return null
        return (getPlaylist(id)?.mixConfig ?: _externalMixConfigs.value[id])?.takeIf { it.enabled }
    }

    fun getRawMixConfig(id: String?): PlaylistMixConfig? {
        if (id.isNullOrBlank()) return null
        return getPlaylist(id)?.mixConfig ?: _externalMixConfigs.value[id]
    }

    private fun persistExternalMix(map: Map<String, PlaylistMixConfig>) {
        if (!this::prefs.isInitialized) return
        runCatching {
            val obj = JSONObject()
            for ((key, m) in map) {
                obj.put(key, encodeMixConfig(m))
            }
            prefs.edit().putString(KEY_EXTERNAL_MIX, obj.toString()).apply()
        }
    }

    fun getPlaylist(id: String): LocalPlaylist? {
        val cleanId = id.removePrefix("local:playlist:").removePrefix("VL")
        return _playlists.value.firstOrNull { it.id == cleanId || it.id == id || it.browseId == id }
    }

    private fun persist(list: List<LocalPlaylist>) {
        if (!this::prefs.isInitialized) return
        runCatching {
            val jsonArray = JSONArray()
            for (playlist in list) {
                val pObj = JSONObject()
                pObj.put("id", playlist.id)
                pObj.put("title", playlist.title)
                val songsArray = JSONArray()
                for (song in playlist.songs) {
                    val sObj = JSONObject()
                    sObj.put("videoId", song.videoId)
                    sObj.put("title", song.title)
                    sObj.put("artist", song.artist)
                    sObj.put("thumbnailUrl", song.thumbnailUrl)
                    sObj.put("durationText", song.durationText)
                    sObj.put("artistId", song.artistId)
                    sObj.put("albumId", song.albumId)
                    sObj.put("albumName", song.albumName)
                    sObj.put("isVideo", song.isVideo)
                    songsArray.put(sObj)
                }
                pObj.put("songs", songsArray)
                playlist.mixConfig?.let { pObj.put("mixConfig", encodeMixConfig(it)) }
                jsonArray.put(pObj)
            }
            prefs.edit().putString(KEY_PLAYLISTS, jsonArray.toString()).apply()
        }
    }

    private fun decodeMixConfig(m: JSONObject): PlaylistMixConfig {
        val parsedStyle = MixStyle.fromStorageKey(m.optString("style", "auto"))
        val tObj = m.optJSONObject("transitions")
        val transitions = mutableMapOf<String, TrackTransitionConfig>()
        if (tObj != null) {
            val tKeys = tObj.keys()
            while (tKeys.hasNext()) {
                val tk = tKeys.next()
                val to = tObj.optJSONObject(tk) ?: continue
                transitions[tk] = TrackTransitionConfig(
                    style = MixStyle.fromStorageKey(to.optString("style", "auto")),
                    barsLength = to.optInt("barsLength", 4).coerceIn(0, 16),
                    volumeCurve = MixVolumeCurve.fromStorageKey(to.optString("volumeCurve", "smooth")),
                    eqMode = MixEqMode.fromStorageKey(to.optString("eqMode", "none")),
                    effectMode = MixEffectMode.fromStorageKey(to.optString("effectMode", "low_pass")),
                )
            }
        }
        return PlaylistMixConfig(
            enabled = m.optBoolean("enabled", false),
            style = parsedStyle,
            durationSeconds = m.optInt("durationSeconds", parsedStyle.defaultDurationSeconds).coerceIn(0, 12),
            barsLength = m.optInt("barsLength", parsedStyle.defaultBars).coerceIn(0, 16),
            volumeCurve = MixVolumeCurve.fromStorageKey(m.optString("volumeCurve", "smooth")),
            bassSwap = m.optBoolean("bassSwap", true),
            beatMatch = m.optBoolean("beatMatch", true),
            keyMatch = m.optBoolean("keyMatch", true),
            filterSweep = m.optBoolean("filterSweep", true),
            transitions = transitions,
        )
    }

    private fun encodeMixConfig(m: PlaylistMixConfig): JSONObject {
        val mObj = JSONObject()
        mObj.put("enabled", m.enabled)
        mObj.put("style", m.style.storageKey)
        mObj.put("durationSeconds", m.durationSeconds.coerceIn(0, 12))
        mObj.put("barsLength", m.barsLength.coerceIn(0, 16))
        mObj.put("volumeCurve", m.volumeCurve.storageKey)
        mObj.put("bassSwap", m.bassSwap)
        mObj.put("beatMatch", m.beatMatch)
        mObj.put("keyMatch", m.keyMatch)
        mObj.put("filterSweep", m.filterSweep)
        if (m.transitions.isNotEmpty()) {
            val tObj = JSONObject()
            for ((tk, tr) in m.transitions) {
                val to = JSONObject()
                to.put("style", tr.style.storageKey)
                to.put("barsLength", tr.barsLength.coerceIn(0, 16))
                to.put("volumeCurve", tr.volumeCurve.storageKey)
                to.put("eqMode", tr.eqMode.storageKey)
                to.put("effectMode", tr.effectMode.storageKey)
                tObj.put(tk, to)
            }
            mObj.put("transitions", tObj)
        }
        return mObj
    }
}
