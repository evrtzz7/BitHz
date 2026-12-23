package com.bithz.playback.smart

/**
 * User-selectable Mix preset for a playlist (inspired by Spotify's customizable Mix).
 * Kept in `commonMain` so Android and shared UI share one model.
 */
enum class MixStyle(val storageKey: String, val defaultDurationSeconds: Int) {
    AUTO("auto", 8),
    SMOOTH("smooth", 8),
    CLUB_BLEND("club_blend", 10),
    FILTER_SWEEP("filter_sweep", 6),
    GAPLESS("gapless", 0),
    ;

    companion object {
        fun fromStorageKey(key: String?): MixStyle =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: AUTO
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
    val bassSwap: Boolean = true,
    val beatMatch: Boolean = true,
    val filterSweep: Boolean = true,
) {
    val durationMs: Long get() = (durationSeconds.coerceIn(0, 12)) * 1_000L
}
