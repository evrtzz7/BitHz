package com.music.bitchord.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

/**
 * Lightweight 60 FPS Compose audio bar visualizer for BitHz now-playing views.
 * Requires zero RECORD_AUDIO permission and zero extra native libraries.
 */
@Composable
fun BitHzVisualizer(
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 24,
    barHeight: Dp = 28.dp
) {
    val transition = rememberInfiniteTransition(label = "bithz_viz")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bithz_viz_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        val count = barCount.coerceAtLeast(6)
        val slot = size.width / count
        val barWidth = (slot * 0.56f).coerceAtLeast(2f)
        val gap = (slot - barWidth) / 2f
        val maxH = size.height

        for (i in 0 until count) {
            val factor = if (isPlaying) {
                val wave = abs(sin(phase + i * 0.45f)) * 0.65f + abs(sin(phase * 1.7f - i * 0.3f)) * 0.35f
                wave.coerceIn(0.16f, 1.0f)
            } else {
                0.14f
            }
            val h = maxH * factor
            val y = (maxH - h) / 2f
            drawRoundRect(
                color = accentColor.copy(alpha = if (isPlaying) 0.85f else 0.30f),
                topLeft = Offset(i * slot + gap, y),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
