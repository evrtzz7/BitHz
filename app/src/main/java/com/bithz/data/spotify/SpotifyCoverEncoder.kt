package com.bithz.data.spotify

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Prepares a user-selected image for Spotify's playlist cover upload route
 * (`PUT /v1/playlists/{id}/images`), which accepts a raw Base64-encoded JPEG
 * payload of at most 256 KB with no JSON wrapper or data-URI prefix.
 */
object SpotifyCoverEncoder {
    private const val MAX_DIMENSION = 640
    private const val MAX_BYTES = 240_000

    suspend fun encodeFromUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.applicationContext.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Não foi possível abrir a imagem selecionada.")

            val maxSide = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxSide / sampleSize > MAX_DIMENSION * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Formato de imagem inválido.")

            val scaled = if (decoded.width > MAX_DIMENSION || decoded.height > MAX_DIMENSION) {
                val ratio = MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height).toFloat()
                val w = max(1, (decoded.width * ratio).toInt())
                val h = max(1, (decoded.height * ratio).toInt())
                Bitmap.createScaledBitmap(decoded, w, h, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            try {
                var quality = 88
                var bytes: ByteArray
                while (true) {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    bytes = out.toByteArray()
                    if (bytes.size <= MAX_BYTES || quality <= 36) break
                    quality -= 10
                }
                if (bytes.size > 256 * 1024) {
                    error("A imagem ficou grande demais (${bytes.size / 1024} KB). Escolha uma imagem menor.")
                }
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } finally {
                if (!scaled.isRecycled) scaled.recycle()
            }
        }
    }
}
