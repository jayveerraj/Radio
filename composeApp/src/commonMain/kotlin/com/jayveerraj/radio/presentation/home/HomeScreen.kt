package com.jayveerraj.radio.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.jayveerraj.radio.app.navigation.Route
import com.jayveerraj.radio.app.player.PlayerState
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.presentation.home.components.EmptyStationsState
import com.jayveerraj.radio.presentation.home.components.HomeTopAppBar
import com.jayveerraj.radio.presentation.home.components.NowPlayingCard
import com.jayveerraj.radio.presentation.home.components.PlayerBar
import com.jayveerraj.radio.presentation.home.components.StationCard
import com.jayveerraj.radio.presentation.home.components.StationGridMinCellSize
import com.jayveerraj.radio.presentation.home.components.StationGridSkeleton
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.all_stations
import com.jayveerraj.radio.resources.favourites
import com.jayveerraj.radio.resources.no_stations_found
import com.jayveerraj.radio.resources.no_stations_hint
import com.jayveerraj.radio.resources.no_stations_search_hint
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
    val gridState = rememberLazyGridState()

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
            AnimatedVisibility(
                visible = playerState.stationId != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                PlayerBar(
                    state = playerState,
                    onPlayPauseClick = viewModel::togglePlayPause,
                    onVolumeDownClick = viewModel::volumeDown,
                    onVolumeUpClick = viewModel::volumeUp,
                )
            }
        },
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        val contentPadding = PaddingValues(
            start = padding.calculateStartPadding(layoutDirection) + 12.dp,
            top = padding.calculateTopPadding() + 8.dp,
            end = padding.calculateEndPadding(layoutDirection) + 12.dp,
            bottom = padding.calculateBottomPadding() + 16.dp,
        )
        Crossfade(targetState = uiState.isLoaded, label = "homeContent") { loaded ->
            if (loaded) {
                StationGrid(
                    uiState = uiState,
                    playerState = playerState,
                    isSearching = viewModel.searchQuery.isNotBlank(),
                    gridState = gridState,
                    contentPadding = contentPadding,
                    onStationClick = viewModel::play,
                    onFavoriteClick = viewModel::toggleFavorite,
                    onPlayPauseClick = viewModel::togglePlayPause,
                )
            } else {
                StationGridSkeleton(contentPadding = contentPadding)
            }
        }
    }
}

@Composable
private fun StationGrid(
    uiState: HomeUiState,
    playerState: PlayerState,
    isSearching: Boolean,
    gridState: LazyGridState,
    contentPadding: PaddingValues,
    onStationClick: (Station) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onPlayPauseClick: () -> Unit,
) {
    val hasStation = playerState.stationId != null
    var hadStation by remember { mutableStateOf(hasStation) }
    // A card inserted above the first visible item would otherwise appear off-screen.
    LaunchedEffect(hasStation) {
        if (hasStation && !hadStation && gridState.firstVisibleItemIndex <= 1) {
            gridState.animateScrollToItem(0)
        }
        hadStation = hasStation
    }

    val stationCard: @Composable (Station, Modifier) -> Unit = { station, modifier ->
        val isCurrent = station.id == playerState.stationId
        StationCard(
            station = station,
            isFavorite = station.id in uiState.favoriteIds,
            isCurrent = isCurrent,
            isPlaying = isCurrent && playerState.isPlaying,
            onClick = { onStationClick(station) },
            onFavoriteClick = { onFavoriteClick(station.id) },
            modifier = modifier,
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = StationGridMinCellSize),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (hasStation) {
            fullWidthItem(key = "now-playing") {
                NowPlayingCard(
                    state = playerState,
                    onPlayPauseClick = onPlayPauseClick,
                    modifier = Modifier.animateItem().padding(bottom = 4.dp),
                )
            }
        }
        if (uiState.favorites.isNotEmpty()) {
            fullWidthItem(key = "favourites-title") {
                SectionHeader(
                    title = stringResource(Res.string.favourites),
                    count = uiState.favorites.size,
                    modifier = Modifier.animateItem(),
                )
            }
            fullWidthItem(key = "favourites-row") {
                LazyRow(
                    modifier = Modifier.animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.favorites, key = { it.id }) { station ->
                        stationCard(station, Modifier.animateItem().width(StationGridMinCellSize))
                    }
                }
            }
        }
        if (uiState.others.isNotEmpty()) {
            fullWidthItem(key = "stations-title") {
                SectionHeader(
                    title = stringResource(
                        if (uiState.favorites.isEmpty()) Res.string.stations else Res.string.all_stations
                    ),
                    count = uiState.others.size,
                    modifier = Modifier.animateItem(),
                )
            }
            items(uiState.others, key = { "stations-${it.id}" }) { station ->
                stationCard(station, Modifier.animateItem())
            }
        }
        if (uiState.favorites.isEmpty() && uiState.others.isEmpty()) {
            fullWidthItem(key = "empty") {
                EmptyStationsState(
                    title = stringResource(Res.string.no_stations_found),
                    message = stringResource(
                        if (isSearching) Res.string.no_stations_search_hint else Res.string.no_stations_hint
                    ),
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable LazyGridItemScope.() -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, content = content)
}

@Composable
private fun SectionHeader(title: String, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
