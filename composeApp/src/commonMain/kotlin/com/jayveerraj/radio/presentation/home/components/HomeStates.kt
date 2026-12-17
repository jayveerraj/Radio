package com.jayveerraj.radio.presentation.home.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_radio
import org.jetbrains.compose.resources.painterResource

val StationGridMinCellSize = 140.dp

/** Placeholder grid shown while the station list loads; every block shares one shimmer animation. */
@Composable
fun StationGridSkeleton(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val progress = rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerProgress",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = lerp(base, MaterialTheme.colorScheme.surface, 0.55f)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = StationGridMinCellSize),
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShimmerBlock(
                progress = progress,
                base = base,
                highlight = highlight,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp)
                    .size(width = 120.dp, height = 16.dp),
            )
        }
        items(12) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(base.copy(alpha = 0.45f))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ShimmerBlock(progress, base, highlight, MaterialTheme.shapes.small, Modifier.size(72.dp))
                Spacer(Modifier.height(10.dp))
                ShimmerBlock(progress, base, highlight, CircleShape, Modifier.fillMaxWidth(0.8f).height(14.dp))
                Spacer(Modifier.height(6.dp))
                ShimmerBlock(progress, base, highlight, CircleShape, Modifier.fillMaxWidth(0.5f).height(10.dp))
            }
        }
    }
}

@Composable
private fun ShimmerBlock(
    progress: State<Float>,
    base: Color,
    highlight: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val brush = Brush.horizontalGradient(
                    colors = listOf(base, highlight, base),
                    startX = 0f,
                    endX = size.width,
                )
                onDrawBehind {
                    drawRect(base)
                    translate(left = size.width * progress.value) {
                        drawRect(brush, topLeft = Offset.Zero, size = size)
                    }
                }
            },
    )
}

@Composable
fun EmptyStationsState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_radio),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
