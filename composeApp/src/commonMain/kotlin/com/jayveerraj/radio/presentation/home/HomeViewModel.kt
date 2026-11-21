package com.jayveerraj.radio.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.app.player.RadioPlayer
import com.jayveerraj.radio.data.stations.StationRepository
import com.jayveerraj.radio.domain.Station
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val favorites: List<Station> = emptyList(),
    val others: List<Station> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoaded: Boolean = false,
)

class HomeViewModel(
    private val stationRepository: StationRepository,
    private val radioPlayer: RadioPlayer,
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    var isSearchActive by mutableStateOf(false)
        private set

    val playerState: StateFlow<PlayerState> = radioPlayer.state

    val uiState: StateFlow<HomeUiState> = combine(
        stationRepository.stations,
        stationRepository.favoriteIds,
        snapshotFlow { searchQuery },
    ) { stations, favoriteIds, query ->
        val matches = stations.filter { it.matches(query) }
        HomeUiState(
            favorites = matches.filter { it.id in favoriteIds },
            others = matches.filterNot { it.id in favoriteIds },
            favoriteIds = favoriteIds,
            isLoaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch { stationRepository.refresh() }
    }

    fun openSearch() {
        isSearchActive = true
    }

    fun closeSearch() {
        isSearchActive = false
        searchQuery = ""
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun play(station: Station) = radioPlayer.play(station)

    fun togglePlayPause() = radioPlayer.togglePlayPause()

    fun volumeUp() = radioPlayer.volumeUp()

    fun volumeDown() = radioPlayer.volumeDown()

    fun toggleFavorite(stationId: String) {
        viewModelScope.launch { stationRepository.toggleFavorite(stationId) }
    }

    private fun Station.matches(query: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return true
        return name.contains(trimmed, ignoreCase = true) ||
            city.contains(trimmed, ignoreCase = true) ||
            language.contains(trimmed, ignoreCase = true)
    }
}
