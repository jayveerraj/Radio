package com.jayveerraj.radio.app.player

import com.jayveerraj.radio.domain.Station
import kotlinx.coroutines.flow.StateFlow

data class PlayerState(
    val stationId: String? = null,
    val stationName: String? = null,
    val stationSubtitle: String? = null,
    val logoUrl: String? = null,
    val nowPlaying: String? = null,
    val isPlaying: Boolean = false,
    val isConnecting: Boolean = false,
    val hasError: Boolean = false,
)

/** Controls playback running in the background media service. */
interface RadioPlayer {
    val state: StateFlow<PlayerState>
    fun play(station: Station)
    fun togglePlayPause()
    fun volumeUp()
    fun volumeDown()
}
