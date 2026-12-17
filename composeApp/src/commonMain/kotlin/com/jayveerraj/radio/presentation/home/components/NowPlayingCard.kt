package com.jayveerraj.radio.presentation.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.now_playing
import org.jetbrains.compose.resources.stringResource

@Composable
fun NowPlayingCard(
    state: PlayerState,
    onPlayPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val background = remember(colors.primaryContainer, colors.surface) {
        Brush.verticalGradient(
            listOf(lerp(colors.surface, colors.primaryContainer, 0.35f), colors.surface)
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), shape)
            .padding(16.dp)
            .animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StationLogo(
            logo = state.logo,
            modifier = Modifier.size(80.dp).clip(MaterialTheme.shapes.medium),
        )
        Spacer(Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EqualizerBars(
                    isPlaying = state.isPlaying,
                    modifier = Modifier.size(width = 14.dp, height = 12.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.now_playing),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = state.stationName.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            state.stationSubtitle?.takeIf { it.isNotBlank() }?.let { subtitle ->
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val nowPlaying = state.nowPlaying
            if (nowPlaying != null && !state.hasError) {
                Text(
                    text = "\u266A $nowPlaying",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = playerStatusText(state),
                style = MaterialTheme.typography.bodySmall,
                color = if (state.hasError) colors.error else colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        PlayPauseButton(showPause = state.showsPause, onClick = onPlayPauseClick)
    }
}
