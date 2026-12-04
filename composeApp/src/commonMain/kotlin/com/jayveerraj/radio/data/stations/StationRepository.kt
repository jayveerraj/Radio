package com.jayveerraj.radio.data.stations

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.jayveerraj.radio.app.utils.currentTimeMillis
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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

// GitHub is asked for a newer station list at most once a day (Scan stations always asks).
private const val UPDATE_INTERVAL_MS = 24 * 60 * 60 * 1000L

data class ScanResult(
    val total: Int,
    val offline: List<String>,
)

class StationRepository(
    private val httpClient: HttpClient,
    private val dataStore: DataStore<Preferences>,
) {
    private val cachedStationsKey = stringPreferencesKey("cached_stations_json")
    private val stationsEtagKey = stringPreferencesKey("cached_stations_etag")
    private val lastUpdateCheckKey = longPreferencesKey("last_station_update_check")
    private val autoUpdateKey = booleanPreferencesKey("auto_update_stations")
    private val favoritesKey = stringSetPreferencesKey("favorite_station_ids")
    private val lastStationKey = stringPreferencesKey("last_station_id")

    private val bundledMutex = Mutex()
    private var bundledStations: List<Station>? = null
    private val refreshMutex = Mutex()
    private var refreshedThisSession = false

    val stations: Flow<List<Station>> = dataStore.data
        .map { preferences -> preferences[cachedStationsKey] }
        .distinctUntilChanged()
        .map { cached -> cached?.let(::parseStations) ?: bundled() }

    val favoriteIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[favoritesKey].orEmpty()
    }

    /** When off, the list built into the app is used and GitHub is never contacted. */
    val autoUpdate: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[autoUpdateKey] ?: true
    }

    /** All stations with favourites first, keeping the list order otherwise. */
    val orderedStations: Flow<List<Station>> = combine(stations, favoriteIds) { stations, favorites ->
        stations.sortedByDescending { it.id in favorites }
    }

    /** Fetches the latest station list from GitHub, if allowed, at most once a day. */
    suspend fun refresh() {
        refreshMutex.withLock {
            if (refreshedThisSession) return
            val preferences = dataStore.data.first()
            if (preferences[autoUpdateKey] == false) return
            val lastCheck = preferences[lastUpdateCheckKey] ?: 0L
            val now = currentTimeMillis()
            refreshedThisSession = if (now - lastCheck in 0 until UPDATE_INTERVAL_MS) {
                true
            } else {
                downloadStationList()
            }
        }
    }

    /**
     * Downloads the latest station list (when auto-update is on) and checks which stations are
     * on air right now. Returns null when nothing could be reached (no internet).
     */
    suspend fun scan(): ScanResult? {
        val listUpdated = refreshMutex.withLock {
            if (!autoUpdate.first()) {
                false
            } else {
                downloadStationList().also { if (it) refreshedThisSession = true }
            }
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

    /** Returns true when the saved list is up to date with GitHub. */
    private suspend fun downloadStationList(): Boolean {
        try {
            val saved = dataStore.data.first()
            val etag = saved[stationsEtagKey]?.takeIf { saved[cachedStationsKey] != null }
            val response = httpClient.get(REMOTE_STATIONS_URL) {
                // Lets GitHub answer "not modified" instead of sending the whole list again.
                etag?.let { header(HttpHeaders.IfNoneMatch, it) }
            }
            val notModified = response.status == HttpStatusCode.NotModified
            val text = if (!notModified && response.status.isSuccess()) response.bodyAsText() else null
            if (!notModified && (text == null || parseStations(text) == null)) return false
            val newEtag = response.headers[HttpHeaders.ETag]
            dataStore.edit {
                if (text != null) {
                    it[cachedStationsKey] = text
                    if (newEtag != null) it[stationsEtagKey] = newEtag else it.remove(stationsEtagKey)
                }
                it[lastUpdateCheckKey] = currentTimeMillis()
            }
            return true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Offline or GitHub unreachable: keep using the cached or bundled list.
            return false
        }
    }

    private suspend fun isOnAir(streamUrl: String): Boolean =
        try {
            // Only the response headers are read; the audio itself is not downloaded.
            httpClient.prepareGet(streamUrl) {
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

    /** With auto-update off, the list built into the app is used and GitHub is never contacted for it. */
    suspend fun setAutoUpdate(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[autoUpdateKey] = enabled
            if (!enabled) {
                preferences.remove(cachedStationsKey)
                preferences.remove(stationsEtagKey)
                preferences.remove(lastUpdateCheckKey)
            }
        }
        refreshMutex.withLock { refreshedThisSession = false }
    }

    suspend fun clearUserData() {
        dataStore.edit { preferences ->
            preferences.remove(favoritesKey)
            preferences.remove(lastStationKey)
            preferences.remove(cachedStationsKey)
            preferences.remove(stationsEtagKey)
            preferences.remove(lastUpdateCheckKey)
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
