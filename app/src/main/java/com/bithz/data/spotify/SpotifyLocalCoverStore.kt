package com.bithz.data.spotify

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Local on-device cover store for Spotify playlists.
 * Saves a resized JPEG per playlist ID inside app-private storage so custom
 * covers always appear immediately in BitHz even without a backend server
 * or when Spotify's web session rejects image uploads.
 */
object SpotifyLocalCoverStore {
    private const val DIR_NAME = "spotify_covers"
    private const val MAX_DIM = 640
    private const val JPEG_QUALITY = 86

    private var coversDir: File? = null
    private val _covers = MutableStateFlow<Map<String, String>>(emptyMap())
    val covers: StateFlow<Map<String, String>> = _covers.asStateFlow()

    fun init(context: Context) {
        val dir = File(context.applicationContext.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        coversDir = dir
        reload()
    }

    private fun reload() {
        val dir = coversDir ?: return
        val map = mutableMapOf<String, String>()
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.extension.equals("jpg", ignoreCase = true) && file.length() > 0L) {
                map[file.nameWithoutExtension] = "${file.absolutePath}?t=${file.lastModified()}"
            }
        }
        _covers.value = map
    }

    private fun safeId(playlistId: String): String =
        playlistId.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun coverPathFor(playlistId: String): String? =
        _covers.value[safeId(playlistId)]

    suspend fun saveFromUri(context: Context, playlistId: String, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                if (coversDir == null) init(appCtx)
                val dir = coversDir ?: error("Armazenamento local indisponível.")
                if (!dir.exists()) dir.mkdirs()

                val resolver = appCtx.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                } ?: error("Não foi possível abrir a imagem selecionada.")

                val maxSide = max(bounds.outWidth, bounds.outHeight)
                var sampleSize = 1
                while (maxSide / sampleSize > MAX_DIM * 2) {
                    sampleSize *= 2
                }

                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
                } ?: error("Formato de imagem inválido.")

                val scaled = if (decoded.width > MAX_DIM || decoded.height > MAX_DIM) {
                    val ratio = MAX_DIM.toFloat() / max(decoded.width, decoded.height).toFloat()
                    val w = max(1, (decoded.width * ratio).toInt())
                    val h = max(1, (decoded.height * ratio).toInt())
                    Bitmap.createScaledBitmap(decoded, w, h, true).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }

                val target = File(dir, "${safeId(playlistId)}.jpg")
                try {
                    FileOutputStream(target).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                    }
                } finally {
                    if (!scaled.isRecycled) scaled.recycle()
                }

                val versioned = "${target.absolutePath}?t=${System.currentTimeMillis()}"
                _covers.value = _covers.value.toMutableMap().apply {
                    put(safeId(playlistId), versioned)
                }
                versioned
            }
        }

    fun removeCover(playlistId: String) {
        val dir = coversDir ?: return
        val key = safeId(playlistId)
        val file = File(dir, "$key.jpg")
        if (file.exists()) file.delete()
        _covers.value = _covers.value.toMutableMap().apply { remove(key) }
    }
}
