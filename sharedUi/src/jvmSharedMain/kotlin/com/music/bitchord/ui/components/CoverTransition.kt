package com.music.bitchord.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Escopo de animacao da pagina visivel, usado por [enterReveal]. */
val LocalCoverVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** True quando a pagina esta sendo revisitada ao voltar, evitando repetir a animacao de entrada. */
val LocalPageRevisit = compositionLocalOf { false }

/**
 * Faz fade e leve elevacao de um bloco durante a entrada da pagina, apos [delayMs].
 * Roda apenas na draw layer (graphicsLayer), sem recomposicao extra.
 */
@Composable
fun Modifier.enterReveal(delayMs: Int = 0, rise: Dp = 14.dp): Modifier {
    val visibility = LocalCoverVisibilityScope.current ?: return this
    if (LocalPageRevisit.current) return this
    val progress by visibility.transition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(durationMillis = 280, delayMillis = delayMs, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 160)
            }
        },
        label = "enterReveal",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    return this.graphicsLayer {
        compositingStrategy = CompositingStrategy.ModulateAlpha
        alpha = progress
        val scale = 0.97f + 0.03f * progress
        scaleX = scale
        scaleY = scale
        translationY = (1f - progress) * rise.toPx()
    }
}
