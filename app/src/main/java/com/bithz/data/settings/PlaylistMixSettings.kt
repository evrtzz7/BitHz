package com.bithz.data.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Estilo de transição customizável por playlist (inspirado no Mix do Spotify Premium).
 * Leve para Helio G99: apenas parâmetros de planejamento/gain/filtro, sem blur pesado.
 */
@Serializable
enum class PlaylistMixStyle(val labelPtBr: String, val descriptionPtBr: String) {
    AUTO("Automático", "Usa o analisador de batida e estrutura quando disponível"),
    CROSSFADE("Crossfade suave", "Sobrepõe as faixas com curva de potência constante"),
    FILTER_SWEEP("Varredura de filtro", "Passa-baixa/passa-alta suave durante a troca"),
    BLEND("Blend estendido", "Mistura mais longa com equalização de graves"),
}

/**
 * Curva de energia da transição entre faixas da playlist.
 */
@Serializable
enum class PlaylistMixEnergy(val labelPtBr: String) {
    SMOOTH("Suave"),
    BALANCED("Equilibrado"),
    ENERGETIC("Enérgico"),
}

/**
 * Configuração de Mix/AutoMix salva individualmente para uma playlist.
 */
@Serializable
data class PlaylistMixConfig(
    val enabled: Boolean = false,
    val style: PlaylistMixStyle = PlaylistMixStyle.AUTO,
    /** Duração da sobreposição em segundos (2..12). */
    val overlapSeconds: Int = 6,
    /** Segundos antes do final da faixa para iniciar a troca (0 = automático). */
    val transitionPointSeconds: Int = 0,
    val energy: PlaylistMixEnergy = PlaylistMixEnergy.BALANCED,
)

/**
 * Armazena e expõe configurações de Mix/AutoMix por playlist usando SharedPreferences leve.
 * Também mantém [activePlaylistId] para que o [CrossfadeController] aplique a regra
 * automaticamente enquanto a playlist estiver tocando.
 */
object PlaylistMixSettings {
    private const val PREFS_NAME = "bithz_playlist_mix"
    private const val KEY_CONFIGS = "configs_json"

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var prefs: SharedPreferences? = null

    private val _configs = MutableStateFlow<Map<String, PlaylistMixConfig>>(emptyMap())
    val configs: StateFlow<Map<String, PlaylistMixConfig>> = _configs.asStateFlow()

    private val _activePlaylistId = MutableStateFlow<String?>(null)
    val activePlaylistId: StateFlow<String?> = _activePlaylistId.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val raw = sp.getString(KEY_CONFIGS, null)
        if (!raw.isNullOrBlank()) {
            _configs.value = runCatching {
                json.decodeFromString<Map<String, PlaylistMixConfig>>(raw)
            }.getOrDefault(emptyMap())
        }
    }

    fun get(playlistId: String): PlaylistMixConfig =
        _configs.value[playlistId] ?: PlaylistMixConfig()

    fun set(playlistId: String, config: PlaylistMixConfig) {
        if (playlistId.isBlank()) return
        val clamped = config.copy(
            overlapSeconds = config.overlapSeconds.coerceIn(2, 12),
            transitionPointSeconds = config.transitionPointSeconds.coerceIn(0, 30),
        )
        val updated = _configs.value.toMutableMap().apply {
            if (!clamped.enabled && clamped == PlaylistMixConfig()) remove(playlistId)
            else put(playlistId, clamped)
        }
        _configs.value = updated
        persist(updated)
    }

    fun clear(playlistId: String) {
        if (playlistId.isBlank()) return
        val updated = _configs.value.toMutableMap().apply { remove(playlistId) }
        _configs.value = updated
        persist(updated)
    }

    fun setActivePlaylist(playlistId: String?) {
        _activePlaylistId.value = playlistId?.takeIf { it.isNotBlank() }
    }

    /** Retorna a config ativa se a playlist atual tiver Mix habilitado, ou null para seguir o global. */
    fun activeConfig(): PlaylistMixConfig? {
        val id = _activePlaylistId.value ?: return null
        return _configs.value[id]?.takeIf { it.enabled }
    }

    /** Duração efetiva de crossfade (em segundos) levando em conta o override da playlist atual. */
    fun effectiveCrossfadeSeconds(globalSeconds: Int): Int {
        val active = activeConfig() ?: return globalSeconds
        return active.overlapSeconds.coerceIn(2, 12)
    }

    private fun persist(map: Map<String, PlaylistMixConfig>) {
        val sp = prefs ?: return
        val encoded = runCatching { json.encodeToString(map) }.getOrNull() ?: return
        sp.edit().putString(KEY_CONFIGS, encoded).apply()
    }
}
