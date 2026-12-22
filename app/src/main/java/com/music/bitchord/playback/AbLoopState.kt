package com.music.bitchord.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight A-B segment loop state inspired by Poweramp / practice players.
 * Stores start (A) and end (B) positions in milliseconds for the current track.
 */
data class AbLoopRange(
    val startMs: Long? = null,
    val endMs: Long? = null
) {
    val isActive: Boolean
        get() = startMs != null && endMs != null && endMs > startMs
}

object AbLoopState {
    private val _range = MutableStateFlow(AbLoopRange())
    val range: StateFlow<AbLoopRange> = _range.asStateFlow()

    fun setStart(positionMs: Long) {
        val current = _range.value
        val validEnd = current.endMs?.takeIf { it > positionMs }
        _range.value = AbLoopRange(startMs = positionMs.coerceAtLeast(0L), endMs = validEnd)
    }

    fun setEnd(positionMs: Long) {
        val current = _range.value
        val start = current.startMs ?: return
        if (positionMs > start + 250L) {
            _range.value = current.copy(endMs = positionMs)
        }
    }

    fun clear() {
        _range.value = AbLoopRange()
    }

    fun shouldSeekBackTo(positionMs: Long): Long? {
        val r = _range.value
        val s = r.startMs ?: return null
        val e = r.endMs ?: return null
        return if (positionMs >= e) s else null
    }
}
