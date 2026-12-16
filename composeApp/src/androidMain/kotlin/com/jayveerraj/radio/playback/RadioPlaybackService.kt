package com.jayveerraj.radio.playback

import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Metadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import androidx.media3.session.SessionError
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.jayveerraj.radio.MainActivity
import com.jayveerraj.radio.R
import com.jayveerraj.radio.app.utils.USER_AGENT
import com.jayveerraj.radio.data.stations.StationRepository
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.domain.cleanNowPlaying
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Plays radio in the background (with the media notification and lock screen controls)
 * and exposes the station list to Android Auto.
 */
@OptIn(UnstableApi::class)
class RadioPlaybackService : MediaLibraryService() {

    private val stationRepository: StationRepository by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSession: MediaLibrarySession? = null
    private var latestStations: List<Station> = emptyList()
    private var retryJob: Job? = null
    private var retryCount = 0

    private val browseArtworkUri: Uri by lazy {
        Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(packageName)
            .appendPath("drawable")
            .appendPath("ic_launcher_foreground")
            .build()
    }

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            retryCount = 0
            val item = mediaItem ?: return
            // Clear a song left over from an earlier visit to this station.
            if (item.mediaMetadata.subtitle != null) {
                mediaSession?.player?.let { showNowPlaying(it, item, null) }
            }
            scope.launch { stationRepository.setLastStation(item.mediaId) }
        }

        override fun onMetadata(metadata: Metadata) {
            val streamTitle = (0 until metadata.length())
                .map { metadata.get(it) }
                .filterIsInstance<IcyInfo>()
                .lastOrNull()
                ?.title ?: return
            val player = mediaSession?.player ?: return
            val item = player.currentMediaItem ?: return
            val stationName = item.mediaMetadata.title?.toString() ?: return
            showNowPlaying(player, item, cleanNowPlaying(streamTitle, stationName))
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) retryCount = 0
        }

        override fun onPlayerError(error: PlaybackException) {
            val player = mediaSession?.player ?: return
            if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                player.seekToDefaultPosition()
                player.prepare()
                return
            }
            // Mobile data often drops briefly; retry a few times before showing the error.
            if (retryCount >= MAX_RETRIES) return
            retryCount++
            retryJob?.cancel()
            retryJob = scope.launch {
                delay(RETRY_DELAY_MS)
                if (player.playerError != null) player.prepare()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val httpDataSource = DefaultHttpDataSource.Factory()
            // Android's default user agent tells every station server the phone model and build.
            .setUserAgent(USER_AGENT)
            .setAllowCrossProtocolRedirects(false)
        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(this, httpDataSource)))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.addListener(playerListener)

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        mediaSession = MediaLibrarySession.Builder(this, player, LibraryCallback())
            .setSessionActivity(openAppIntent)
            .build()

        scope.launch { stationRepository.refresh() }
        scope.launch {
            var isFirst = true
            stationRepository.orderedStations.distinctUntilChanged().collect { stations ->
                latestStations = stations
                if (!isFirst) mediaSession?.notifyChildrenChanged(ROOT_ID, stations.size, null)
                isFirst = false
            }
        }
    }

    /**
     * Shows the song (when the station sends one) as the second line in the notification,
     * lock screen and car, keeping the station name as the title. Only the metadata of the
     * current item changes, so playback is not interrupted.
     */
    private fun showNowPlaying(player: Player, item: MediaItem, song: String?) {
        val metadata = item.mediaMetadata
        if (metadata.subtitle?.toString() == song) return
        val index = player.currentMediaItemIndex
        if (index >= player.mediaItemCount || player.getMediaItemAt(index).mediaId != item.mediaId) return
        val stationSubtitle = latestStations.firstOrNull { it.id == item.mediaId }?.subtitle
        val updated = metadata.buildUpon()
            .setSubtitle(song)
            .setArtist(song ?: stationSubtitle ?: metadata.artist)
            .build()
        player.replaceMediaItem(index, item.buildUpon().setMediaMetadata(updated).build())
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        retryJob?.cancel()
        scope.cancel()
        mediaSession?.run {
            player.removeListener(playerListener)
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun <T> future(block: suspend () -> T): ListenableFuture<T> {
        val result = SettableFuture.create<T>()
        scope.launch {
            try {
                result.set(block())
            } catch (e: CancellationException) {
                result.cancel(false)
            } catch (e: Exception) {
                result.setException(e)
            }
        }
        return result
    }

    private suspend fun stations(): List<Station> = stationRepository.orderedStations.first()

    private fun findByQuery(stations: List<Station>, query: String): Station? {
        stations.search(query).firstOrNull()?.let { return it }
        val words = query.lowercase().split(' ').filter { it.length > 2 }
        return stations.firstOrNull { station ->
            val text = "${station.name} ${station.city}".lowercase()
            words.any { it in text }
        }
    }

    /** Builds a playlist of all stations so next/previous switches stations in the car. */
    private fun playlistStartingAt(stations: List<Station>, station: Station): MediaItemsWithStartPosition =
        MediaItemsWithStartPosition(
            stations.map { it.toMediaItem() },
            stations.indexOf(station).coerceAtLeast(0),
            C.TIME_UNSET,
        )

    private fun rootItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(ROOT_ID)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(getString(R.string.app_name))
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_RADIO_STATIONS)
                    .build()
            )
            .build()

    private inner class LibraryCallback : MediaLibrarySession.Callback {

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult =
            if (controller.isAllowed(this@RadioPlaybackService)) {
                super.onConnect(session, controller)
            } else {
                MediaSession.ConnectionResult.reject()
            }

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<MediaItem>> =
            Futures.immediateFuture(LibraryResult.ofItem(rootItem(), params))

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = future {
            if (parentId != ROOT_ID) {
                LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
            } else {
                val items = if (page == 0) {
                    stations().map { it.toMediaItem(browseArtworkUri) }
                } else {
                    emptyList()
                }
                LibraryResult.ofItemList(ImmutableList.copyOf(items), params)
            }
        }

        override fun onGetItem(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            mediaId: String,
        ): ListenableFuture<LibraryResult<MediaItem>> = future {
            val station = stations().firstOrNull { it.id == mediaId }
            if (station != null) {
                LibraryResult.ofItem(station.toMediaItem(browseArtworkUri), null)
            } else {
                LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
            }
        }

        override fun onSearch(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            query: String,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<Void>> = future {
            session.notifySearchResultChanged(browser, query, stations().search(query).size, params)
            LibraryResult.ofVoid()
        }

        override fun onGetSearchResult(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            query: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = future {
            val items = if (page == 0) {
                stations().search(query).map { it.toMediaItem(browseArtworkUri) }
            } else {
                emptyList()
            }
            LibraryResult.ofItemList(ImmutableList.copyOf(items), params)
        }

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
        ): ListenableFuture<MutableList<MediaItem>> = future {
            val stations = stations()
            mediaItems.mapNotNull { item ->
                stations.firstOrNull { it.id == item.mediaId }?.toMediaItem()
                    ?: item.takeIf { it.localConfiguration != null }
            }.toMutableList()
        }

        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
            startIndex: Int,
            startPositionMs: Long,
        ): ListenableFuture<MediaItemsWithStartPosition> = future {
            val stations = stations()
            val requested = mediaItems.getOrNull(startIndex.coerceAtLeast(0)) ?: mediaItems.firstOrNull()
            val searchQuery = requested?.requestMetadata?.searchQuery
            val station = stations.firstOrNull { it.id == requested?.mediaId }
                ?: searchQuery?.let { findByQuery(stations, it) }
                ?: if (requested?.localConfiguration == null) stations.firstOrNull() else null

            if (station != null) {
                playlistStartingAt(stations, station)
            } else {
                MediaItemsWithStartPosition(mediaItems, startIndex, startPositionMs)
            }
        }

        override fun onPlaybackResumption(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): ListenableFuture<MediaItemsWithStartPosition> = future {
            val stations = stations()
            val lastId = stationRepository.lastStationId()
            val station = stations.firstOrNull { it.id == lastId }
                ?: stations.firstOrNull()
                ?: throw IllegalStateException("No stations available")
            playlistStartingAt(stations, station)
        }
    }

    private companion object {
        const val MAX_RETRIES = 3
        const val RETRY_DELAY_MS = 3_000L
    }
}
