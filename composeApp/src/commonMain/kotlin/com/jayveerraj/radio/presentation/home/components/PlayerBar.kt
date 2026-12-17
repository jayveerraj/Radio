package com.jayveerraj.radio.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_volume_down
import com.jayveerraj.radio.resources.ic_volume_up
import com.jayveerraj.radio.resources.volume_down
import com.jayveerraj.radio.resources.volume_up
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlayerBar(
    state: PlayerState,
    onPlayPauseClick: () -> Unit,
    onVolumeDownClick: () -> Unit,
    onVolumeUpClick: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize),
        tonalElevation = 6.dp,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StationLogo(
                    logo = state.logo,
                    modifier = Modifier.size(48.dp).clip(MaterialTheme.shapes.small),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.stationName.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val nowPlaying = state.nowPlaying
                    if (nowPlaying != null && !state.hasError) {
                        Text(
                            text = "♪ $nowPlaying",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = playerStatusText(state),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.hasError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                EqualizerBars(
                    isPlaying = state.isPlaying,
                    modifier = Modifier.padding(start = 12.dp).size(width = 20.dp, height = 18.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VolumeButton(Res.drawable.ic_volume_down, stringResource(Res.string.volume_down), onVolumeDownClick)
                PlayPauseButton(showPause = state.showsPause, onClick = onPlayPauseClick)
                VolumeButton(Res.drawable.ic_volume_up, stringResource(Res.string.volume_up), onVolumeUpClick)
            }
        }
    }
}

@Composable
private fun VolumeButton(icon: DrawableResource, description: String, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(52.dp)) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            modifier = Modifier.size(26.dp),
        )
    }
}
