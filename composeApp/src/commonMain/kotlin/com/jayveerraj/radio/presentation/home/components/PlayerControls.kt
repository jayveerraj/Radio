package com.jayveerraj.radio.presentation.home.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_pause
import com.jayveerraj.radio.resources.ic_play
import com.jayveerraj.radio.resources.pause
import com.jayveerraj.radio.resources.play
import com.jayveerraj.radio.resources.status_connecting
import com.jayveerraj.radio.resources.status_error
import com.jayveerraj.radio.resources.status_paused
import com.jayveerraj.radio.resources.status_playing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

val PlayerState.showsPause: Boolean get() = !hasError && (isPlaying || isConnecting)

@Composable
fun PlayPauseButton(
    showPause: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val haptics = LocalHapticFeedback.current
    FilledIconButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        modifier = modifier.size(size),
    ) {
        Crossfade(targetState = showPause, label = "playPause") { pause ->
            Icon(
                painter = painterResource(if (pause) Res.drawable.ic_pause else Res.drawable.ic_play),
                contentDescription = stringResource(if (pause) Res.string.pause else Res.string.play),
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}

@Composable
fun playerStatusText(state: PlayerState): String = stringResource(
    when {
        state.hasError -> Res.string.status_error
        state.isConnecting -> Res.string.status_connecting
        state.isPlaying -> Res.string.status_playing
        else -> Res.string.status_paused
    }
)
