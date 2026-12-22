package com.music.bitchord.ui.player

import com.music.bitchord.data.lyrics.LyricLine

/** Keep every unfinished vocal visible, including overlaps spanning more than two rows. */
internal fun activeLyricRows(lines: List<LyricLine>, positionMs: Long): List<Int> {
    val latest = lines.indexOfLast { it.timeMs <= positionMs }
    if (latest < 0) return emptyList()
    var overlaps: MutableList<Int>? = null
    for (index in 0 until latest) {
        val line = lines[index]
        if (!line.isGap &&
            (line.hasKnownEnd || line.background?.hasKnownEnd == true) &&
            line.timeMs <= positionMs && positionMs < line.endMs
        ) {
            if (overlaps == null) overlaps = ArrayList(2)
            overlaps.add(index)
        }
    }
    return if (overlaps == null) {
        listOf(latest)
    } else {
        overlaps.add(latest)
        overlaps
    }
}

/** Zero-allocation anchor lookup when only the primary focus line index is needed. */
internal fun activeFocusLine(lines: List<LyricLine>, positionMs: Long): Int {
    val latest = lines.indexOfLast { it.timeMs <= positionMs }
    if (latest < 0) return -1
    for (index in 0 until latest) {
        val line = lines[index]
        if (!line.isGap &&
            (line.hasKnownEnd || line.background?.hasKnownEnd == true) &&
            line.timeMs <= positionMs && positionMs < line.endMs
        ) {
            return index
        }
    }
    return latest
}
