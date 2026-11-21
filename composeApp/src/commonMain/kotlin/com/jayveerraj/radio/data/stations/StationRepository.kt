package com.jayveerraj.radio.data.stations

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Edit this file on GitHub to change stations on installed apps without a new release.
 * The same file is bundled into the APK as the offline fallback.
 */
const val REMOTE_STATIONS_URL =
    "https://raw.githubusercontent.com/jayveerraj/Radio/main/composeApp/src/commonMain/composeResources/files/stations.json"

class StationRepository(
    private val httpClient: HttpClient,
    private val dataStore: DataStore<Preferences>,
) {
    private val cachedStationsKey = stringPreferencesKey("cached_stations_json")
    private val favoritesKey = stringSetPreferencesKey("favorite_station_ids")
    private val lastStationKey = stringPreferencesKey("last_station_id")

    private val bundledMutex = Mutex()
    private var bundledStations: List<Station>? = null
    private val refreshMutex = Mutex()
    private var refreshedThisSession = false

    val stations: Flow<List<Station>> = dataStore.data.map { preferences ->
        preferences[cachedStationsKey]?.let(::parseStations) ?: bundled()
    }

    val favoriteIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[favoritesKey].orEmpty()
    }

    /** All stations with favourites first, keeping the list order otherwise. */
    val orderedStations: Flow<List<Station>> = combine(stations, favoriteIds) { stations, favorites ->
        stations.sortedByDescending { it.id in favorites }
    }

    /** Fetches the latest station list from GitHub at most once per app session. */
    suspend fun refresh() {
        refreshMutex.withLock {
            if (refreshedThisSession) return
            try {
                val response = httpClient.get(REMOTE_STATIONS_URL)
                if (response.status.isSuccess()) {
                    val text = response.bodyAsText()
                    if (parseStations(text) != null) {
                        dataStore.edit { it[cachedStationsKey] = text }
                        refreshedThisSession = true
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline or GitHub unreachable: keep using the cached or bundled list.
            }
        }
    }

    suspend fun findStation(id: String): Station? = stations.first().firstOrNull { it.id == id }

    suspend fun toggleFavorite(stationId: String) {
        dataStore.edit { preferences ->
            val current = preferences[favoritesKey].orEmpty()
            preferences[favoritesKey] =
                if (stationId in current) current - stationId else current + stationId
        }
    }

    suspend fun lastStationId(): String? = dataStore.data.first()[lastStationKey]

    suspend fun setLastStation(stationId: String) {
        dataStore.edit { it[lastStationKey] = stationId }
    }

    suspend fun clearUserData() {
        dataStore.edit { preferences ->
            preferences.remove(favoritesKey)
            preferences.remove(lastStationKey)
            preferences.remove(cachedStationsKey)
        }
        refreshMutex.withLock { refreshedThisSession = false }
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun bundled(): List<Station> = bundledMutex.withLock {
        bundledStations ?: (
            runCatching { parseStations(Res.readBytes("files/stations.json").decodeToString()) }
                .getOrNull()
                .orEmpty()
            ).also { bundledStations = it }
    }
}
