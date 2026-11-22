package com.jayveerraj.radio.data.stations

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Edit this file on GitHub to change stations on installed apps without a new release.
 * The same file is bundled into the APK as the offline fallback.
 */
const val REMOTE_STATIONS_URL =
    "https://raw.githubusercontent.com/jayveerraj/Radio/main/composeApp/src/commonMain/composeResources/files/stations.json"

private const val SCAN_PARALLELISM = 6
private const val SCAN_TIMEOUT_MS = 10_000L
private const val SCAN_USER_AGENT = "Radio/1.0 (Linux; Android)"

data class ScanResult(
    val total: Int,
    val offline: List<String>,
)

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
            if (!refreshedThisSession) refreshedThisSession = downloadStationList()
        }
    }

    /**
     * Downloads the latest station list and checks which stations are on air right now.
     * Returns null when neither GitHub nor any station could be reached (no internet).
     */
    suspend fun scan(): ScanResult? {
        val listUpdated = refreshMutex.withLock {
            downloadStationList().also { if (it) refreshedThisSession = true }
        }
        val stations = stations.first()
        val semaphore = Semaphore(SCAN_PARALLELISM)
        val offline = coroutineScope {
            stations.map { station ->
                async { semaphore.withPermit { station.takeUnless { isOnAir(it.streamUrl) } } }
            }.awaitAll().filterNotNull()
        }
        if (!listUpdated && stations.isNotEmpty() && offline.size == stations.size) return null
        return ScanResult(total = stations.size, offline = offline.map { it.name })
    }

    private suspend fun downloadStationList(): Boolean =
        try {
            val response = httpClient.get(REMOTE_STATIONS_URL)
            val text = if (response.status.isSuccess()) response.bodyAsText() else null
            if (text != null && parseStations(text) != null) {
                dataStore.edit { it[cachedStationsKey] = text }
                true
            } else {
                false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Offline or GitHub unreachable: keep using the cached or bundled list.
            false
        }

    private suspend fun isOnAir(streamUrl: String): Boolean =
        try {
            // Only the response headers are read; the audio itself is not downloaded.
            httpClient.prepareGet(streamUrl) {
                header(HttpHeaders.UserAgent, SCAN_USER_AGENT)
                timeout { requestTimeoutMillis = SCAN_TIMEOUT_MS }
            }.execute { it.status.isSuccess() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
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
