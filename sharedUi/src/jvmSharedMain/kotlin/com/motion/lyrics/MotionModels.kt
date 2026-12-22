// Origem: Zenith (https://github.com/rezapranata089-bit/Zenith), GPL-3.0.
// Copiado e adaptado para o BitHz. Mantenha este aviso e a licenca GPL-3.0.
// Sem vidro: esta peca nao depende de backdrop, haze nem liquid glass.
package com.motion.lyrics

/**
 * Adapter ringan dari model lirik yang sudah ada.
 * charStart/charEnd = indeks karakter di teks BARIS (end eksklusif).
 */
data class MotionWord(
    val charStart: Int,
    val charEnd: Int,
    val startMs: Long,
    val endMs: Long
)