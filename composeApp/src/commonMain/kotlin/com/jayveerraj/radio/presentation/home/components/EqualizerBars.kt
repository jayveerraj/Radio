package com.jayveerraj.radio.presentation.home.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val restingHeights = floatArrayOf(0.35f, 0.6f, 0.45f, 0.3f)
private val phaseOffsets = floatArrayOf(0f, 0.35f, 0.7f, 0.2f)

/** Small "sound bars" visual. Animates only while [isPlaying]; otherwise the bars rest. */
@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val phase: State<Float>? = if (isPlaying) {
        rememberInfiniteTransition(label = "equalizer").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "equalizerPhase",
        )
    } else {
        null
    }
    Canvas(modifier) {
        val count = restingHeights.size
        val gap = size.width * 0.12f
        val barWidth = (size.width - gap * (count - 1)) / count
        val radius = CornerRadius(barWidth / 2, barWidth / 2)
        val current = phase?.value
        for (i in 0 until count) {
            val fraction = if (current == null) {
                restingHeights[i]
            } else {
                0.25f + 0.75f * abs(sin((current + phaseOffsets[i]) * PI * (i % 2 + 1))).toFloat()
            }
            val barHeight = size.height * fraction
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (barWidth + gap), size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = radius,
            )
        }
    }
}
