package com.bithz.playback.smart

/**
 * User-selectable Mix preset for a playlist (inspired by Spotify's customizable Mix).
 * Kept in `commonMain` so Android and shared UI share one model.
 */
enum class MixStyle(val storageKey: String, val defaultDurationSeconds: Int, val defaultBars: Int) {
    AUTO("auto", 8, 8),
    FADE("fade", 6, 4),
    RISE("rise", 8, 8),
    CLUB_BLEND("club_blend", 10, 16),
    FILTER_SWEEP("filter_sweep", 6, 4),
    GAPLESS("gapless", 0, 0),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixStyle = when (key?.lowercase()) {
            "auto" -> AUTO
            "fade", "smooth" -> FADE
            "rise" -> RISE
            "club_blend" -> CLUB_BLEND
            "filter_sweep" -> FILTER_SWEEP
            "gapless" -> GAPLESS
            else -> AUTO
        }
    }
}

/**
 * Volume transition curve for playlist Mix (aligned with Spotify Mix controls).
 */
enum class MixVolumeCurve(val storageKey: String) {
    SMOOTH("smooth"),
    CUT("cut"),
    RISE("rise"),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixVolumeCurve =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SMOOTH
    }
}

/**
 * Per-playlist Mix configuration persisted alongside local playlists.
 * Null on a playlist means "use global BitHz transition settings".
 */
data class PlaylistMixConfig(
    val enabled: Boolean = false,
    val style: MixStyle = MixStyle.AUTO,
    val durationSeconds: Int = 8,
    val barsLength: Int = 8,
    val volumeCurve: MixVolumeCurve = MixVolumeCurve.SMOOTH,
    val bassSwap: Boolean = true,
    val beatMatch: Boolean = true,
    val keyMatch: Boolean = true,
    val filterSweep: Boolean = true,
) {
    val durationMs: Long get() = (durationSeconds.coerceIn(0, 12)) * 1_000L
}
