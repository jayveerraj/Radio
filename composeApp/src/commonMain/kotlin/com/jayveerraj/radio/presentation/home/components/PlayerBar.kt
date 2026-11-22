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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_pause
import com.jayveerraj.radio.resources.ic_play
import com.jayveerraj.radio.resources.ic_volume_down
import com.jayveerraj.radio.resources.ic_volume_up
import com.jayveerraj.radio.resources.pause
import com.jayveerraj.radio.resources.play
import com.jayveerraj.radio.resources.status_connecting
import com.jayveerraj.radio.resources.status_error
import com.jayveerraj.radio.resources.status_paused
import com.jayveerraj.radio.resources.status_playing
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
    Surface(tonalElevation = 6.dp, shadowElevation = 12.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CustomAsyncImage(
                    imageUrl = state.logoUrl,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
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
                        text = stringResource(
                            when {
                                state.hasError -> Res.string.status_error
                                state.isConnecting -> Res.string.status_connecting
                                state.isPlaying -> Res.string.status_playing
                                else -> Res.string.status_paused
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.hasError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VolumeButton(Res.drawable.ic_volume_down, stringResource(Res.string.volume_down), onVolumeDownClick)
                val showPause = !state.hasError && (state.isPlaying || state.isConnecting)
                FilledIconButton(onClick = onPlayPauseClick, modifier = Modifier.size(64.dp)) {
                    Icon(
                        painter = painterResource(if (showPause) Res.drawable.ic_pause else Res.drawable.ic_play),
                        contentDescription = stringResource(if (showPause) Res.string.pause else Res.string.play),
                        modifier = Modifier.size(36.dp),
                    )
                }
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
