package com.bithz.playback.smart

/**
 * User-selectable Mix preset for a playlist or a specific Track A -> Track B transition
 * (inspired by Spotify's real Mix editor).
 * Kept in `commonMain` so Android and shared UI share one model.
 */
enum class MixStyle(
    val storageKey: String,
    val displayName: String,
    val defaultDurationSeconds: Int,
    val defaultBars: Int,
) {
    AUTO("auto", "Auto", 8, 4),
    FADE("fade", "Fade", 6, 4),
    RISE("rise", "Rise", 8, 8),
    CLUB_BLEND("club_blend", "Blend", 10, 8),
    FILTER_SWEEP("filter_sweep", "Filtro", 6, 4),
    GAPLESS("gapless", "Sem pausa", 0, 0),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixStyle = when (key?.lowercase()) {
            "auto" -> AUTO
            "fade", "smooth" -> FADE
            "rise" -> RISE
            "club_blend", "blend" -> CLUB_BLEND
            "filter_sweep" -> FILTER_SWEEP
            "gapless" -> GAPLESS
            else -> AUTO
        }
    }
}

/** Volume curve for a transition. */
enum class MixVolumeCurve(val storageKey: String, val displayName: String) {
    SMOOTH("smooth", "Overlap"),
    CUT("cut", "Corte"),
    RISE("rise", "Subida"),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixVolumeCurve =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SMOOTH
    }
}

/** EQ mode for a transition (matching Spotify Mix's EQ selector). */
enum class MixEqMode(val storageKey: String, val displayName: String) {
    NONE("none", "Nenhum"),
    BASS_SWAP("bass_swap", "Bass swap"),
    LOW_CUT("low_cut", "Low cut"),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixEqMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: BASS_SWAP
    }
}

/** Audio effect mode for a transition (matching Spotify Mix's Effect selector). */
enum class MixEffectMode(val storageKey: String, val displayName: String) {
    NONE("none", "Nenhum"),
    LOW_PASS("low_pass", "Low pass in low"),
    HIGH_PASS("high_pass", "High pass out"),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixEffectMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: LOW_PASS
    }
}

/** Per-pair transition override (Track A -> Track B) inside a mixed playlist. */
data class TrackTransitionConfig(
    val style: MixStyle = MixStyle.AUTO,
    val barsLength: Int = 4,
    val volumeCurve: MixVolumeCurve = MixVolumeCurve.SMOOTH,
    val eqMode: MixEqMode = MixEqMode.NONE,
    val effectMode: MixEffectMode = MixEffectMode.LOW_PASS,
) {
    val durationSeconds: Int
        get() = when (style) {
            MixStyle.GAPLESS -> 0
            else -> when (barsLength) {
                2 -> 4
                4 -> 6
                8 -> 8
                16 -> 12
                else -> style.defaultDurationSeconds
            }
        }
}

/**
 * Per-playlist Mix configuration persisted alongside local and external playlists.
 * Includes optional per-transition overrides keyed by `"outVideoId->inVideoId"`.
 */
data class PlaylistMixConfig(
    val enabled: Boolean = false,
    val style: MixStyle = MixStyle.AUTO,
    val durationSeconds: Int = 8,
    val barsLength: Int = 4,
    val volumeCurve: MixVolumeCurve = MixVolumeCurve.SMOOTH,
    val bassSwap: Boolean = true,
    val beatMatch: Boolean = true,
    val keyMatch: Boolean = true,
    val filterSweep: Boolean = true,
    val transitions: Map<String, TrackTransitionConfig> = emptyMap(),
) {
    val durationMs: Long get() = (durationSeconds.coerceIn(0, 12)) * 1_000L

    fun transitionKey(outId: String, inId: String): String = "$outId->$inId"
}
