package com.jayveerraj.radio.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.presentation.home.components.HomeTopAppBar
import com.jayveerraj.radio.presentation.home.components.PlayerBar
import com.jayveerraj.radio.presentation.home.components.StationCard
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
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            stationSection(
                key = "favourites",
                title = { stringResource(Res.string.favourites) },
                stations = uiState.favorites,
                favoriteIds = uiState.favoriteIds,
                currentStationId = playerState.stationId,
                viewModel = viewModel,
            )
            stationSection(
                key = "stations",
                title = {
                    stringResource(
                        if (uiState.favorites.isEmpty()) Res.string.stations else Res.string.all_stations
                    )
                },
                stations = uiState.others,
                favoriteIds = uiState.favoriteIds,
                currentStationId = playerState.stationId,
                viewModel = viewModel,
            )
            if (uiState.isLoaded && uiState.favorites.isEmpty() && uiState.others.isEmpty()) {
                fullWidthItem(key = "empty") {
                    Text(
                        text = stringResource(Res.string.no_stations_found),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    )
                }
            }
        }
    }
}

private fun LazyGridScope.stationSection(
    key: String,
    title: @Composable () -> String,
    stations: List<Station>,
    favoriteIds: Set<String>,
    currentStationId: String?,
    viewModel: HomeViewModel,
) {
    if (stations.isEmpty()) return
    fullWidthItem(key = "$key-title") { SectionTitle(title()) }
    items(stations, key = { "$key-${it.id}" }) { station ->
        StationCard(
            station = station,
            isFavorite = station.id in favoriteIds,
            isCurrent = station.id == currentStationId,
            onClick = { viewModel.play(station) },
            onFavoriteClick = { viewModel.toggleFavorite(station.id) },
        )
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 4.dp),
    )
}