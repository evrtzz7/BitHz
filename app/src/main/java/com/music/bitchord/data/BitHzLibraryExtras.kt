package com.music.bitchord.data

/**
 * Pure Kotlin library organization & format classification helpers for BitHz.
 */
object BitHzLibraryExtras {

    data class FolderSummary(
        val folderPath: String,
        val displayName: String,
        val trackCount: Int,
        val totalBytes: Long
    )

    fun groupByFolder(pathsWithSize: List<Pair<String, Long>>): List<FolderSummary> {
        val grouped = HashMap<String, Pair<Int, Long>>()
        for ((path, size) in pathsWithSize) {
            val idx = path.lastIndexOf('/')
            val folder = if (idx > 0) path.substring(0, idx) else "/"
            val prev = grouped[folder] ?: (0 to 0L)
            grouped[folder] = (prev.first + 1) to (prev.second + size.coerceAtLeast(0L))
        }
        return grouped.entries
            .map { (folder, stats) ->
                val name = folder.substringAfterLast('/').ifBlank { "Armazenamento" }
                FolderSummary(folder, name, stats.first, stats.second)
            }
            .sortedByDescending { it.trackCount }
    }

    fun formatBadge(mimeType: String?, bitrateBps: Int, sampleRateHz: Int): String {
        val lower = mimeType.orEmpty().lowercase()
        val codec = when {
            lower.contains("flac") -> "FLAC"
            lower.contains("alac") -> "ALAC"
            lower.contains("opus") -> "OPUS"
            lower.contains("mp4a") || lower.contains("aac") -> "AAC"
            lower.contains("vorbis") -> "OGG"
            lower.contains("wav") -> "WAV"
            lower.contains("mpeg") || lower.contains("mp3") -> "MP3"
            else -> "AUDIO"
        }
        val khz = if (sampleRateHz > 0) {
            if (sampleRateHz % 1000 == 0) "${sampleRateHz / 1000} kHz"
            else "%.1f kHz".format(sampleRateHz / 1000.0)
        } else null
        val kbps = if (bitrateBps > 0) "${bitrateBps / 1000} kbps" else null
        return listOfNotNull(codec, khz, kbps).joinToString(" · ")
    }
}
