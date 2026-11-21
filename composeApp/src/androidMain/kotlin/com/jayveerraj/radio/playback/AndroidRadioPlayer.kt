package com.jayveerraj.radio.playback

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.app.player.RadioPlayer
import com.jayveerraj.radio.domain.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Connects the app screen to [RadioPlaybackService] through a MediaController. */
class AndroidRadioPlayer(private val context: Context) : RadioPlayer {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private val _state = MutableStateFlow(PlayerState())
    override val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private val pendingActions = mutableListOf<(MediaController) -> Unit>()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateState(player)
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val token = SessionToken(context, ComponentName(context, RadioPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture !== future) return@addListener
            val connected = runCatching { future.get() }.getOrNull()
            if (connected == null) {
                controllerFuture = null
                pendingActions.clear()
                return@addListener
            }
            controller = connected
            connected.addListener(listener)
            val actions = pendingActions.toList()
            pendingActions.clear()
            actions.forEach { it(connected) }
            updateState(connected)
        }, mainExecutor)
    }

    fun disconnect() {
        controller?.removeListener(listener)
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        pendingActions.clear()
    }

    override fun play(station: Station) {
        _state.value = PlayerState(
            stationId = station.id,
            stationName = station.name,
            stationSubtitle = station.subtitle,
            logoUrl = station.logoUrl,
            isConnecting = true,
        )
        withController { controller ->
            controller.setMediaItem(station.toMediaItem())
            controller.prepare()
            controller.play()
        }
    }

    override fun togglePlayPause() = withController { controller ->
        when {
            controller.mediaItemCount == 0 -> Unit
            controller.playerError != null || controller.playbackState == Player.STATE_IDLE -> {
                controller.prepare()
                controller.play()
            }
            controller.playWhenReady -> controller.pause()
            else -> {
                // Jump back to the live broadcast instead of resuming old audio.
                controller.seekToDefaultPosition()
                controller.play()
            }
        }
    }

    override fun volumeUp() = adjustVolume(AudioManager.ADJUST_RAISE)

    override fun volumeDown() = adjustVolume(AudioManager.ADJUST_LOWER)

    private fun adjustVolume(direction: Int) {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
    }

    private fun withController(action: (MediaController) -> Unit) {
        val current = controller
        if (current?.isConnected == true) {
            action(current)
            return
        }
        if (current != null) disconnect()
        pendingActions += action
        connect()
    }

    private fun updateState(player: Player) {
        val item = player.currentMediaItem
        val metadata = item?.mediaMetadata
        _state.value = PlayerState(
            stationId = item?.mediaId,
            stationName = metadata?.title?.toString(),
            stationSubtitle = metadata?.artist?.toString(),
            logoUrl = metadata?.artworkUri?.toString(),
            nowPlaying = metadata?.subtitle?.toString(),
            isPlaying = player.isPlaying,
            isConnecting = player.playWhenReady &&
                (player.playbackState == Player.STATE_BUFFERING ||
                    (player.playbackState == Player.STATE_IDLE && player.playerError == null)),
            hasError = player.playerError != null,
        )
    }
}
