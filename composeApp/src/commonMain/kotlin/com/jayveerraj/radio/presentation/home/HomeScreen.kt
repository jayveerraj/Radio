package com.jayveerraj.radio.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.jayveerraj.radio.app.navigation.Route
import com.jayveerraj.radio.presentation.home.components.HomeTopAppBar
import com.jayveerraj.radio.presentation.home.components.PlayerBar
import com.jayveerraj.radio.presentation.home.components.StationRow
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.all_stations
import com.jayveerraj.radio.resources.favourites
import com.jayveerraj.radio.resources.no_stations_found
import com.jayveerraj.radio.resources.stations
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    rootNavController: NavController,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HomeTopAppBar(
                isSearchActive = viewModel.isSearchActive,
                searchQuery = viewModel.searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onOpenSearch = viewModel::openSearch,
                onCloseSearch = viewModel::closeSearch,
                onSettingsClick = { rootNavController.navigate(Route.Settings) },
            )
        },
        bottomBar = {
            if (playerState.stationId != null) {
                PlayerBar(
                    state = playerState,
                    onPlayPauseClick = viewModel::togglePlayPause,
                    onVolumeDownClick = viewModel::volumeDown,
                    onVolumeUpClick = viewModel::volumeUp,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.favorites.isNotEmpty()) {
                item(key = "favourites-title") {
                    SectionTitle(stringResource(Res.string.favourites))
                }
                items(uiState.favorites, key = { "favourite-${it.id}" }) { station ->
                    StationRow(
                        station = station,
                        isFavorite = true,
                        isCurrent = station.id == playerState.stationId,
                        onClick = { viewModel.play(station) },
                        onFavoriteClick = { viewModel.toggleFavorite(station.id) },
                    )
                }
            }
            if (uiState.others.isNotEmpty()) {
                item(key = "stations-title") {
                    SectionTitle(
                        stringResource(
                            if (uiState.favorites.isEmpty()) Res.string.stations else Res.string.all_stations
                        )
                    )
                }
                items(uiState.others, key = { it.id }) { station ->
                    StationRow(
                        station = station,
                        isFavorite = false,
                        isCurrent = station.id == playerState.stationId,
                        onClick = { viewModel.play(station) },
                        onFavoriteClick = { viewModel.toggleFavorite(station.id) },
                    )
                }
            }
            if (uiState.isLoaded && uiState.favorites.isEmpty() && uiState.others.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(Res.string.no_stations_found),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}
