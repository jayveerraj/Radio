package com.jayveerraj.radio.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import com.jayveerraj.radio.domain.Station
import com.jayveerraj.radio.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

internal const val ROOT_ID = "root"

/** Media item extra holding [Station.logo], so the app screen can show the bundled logo. */
internal const val LOGO_EXTRA = "logo"

/**
 * URI of a logo inside the APK's assets; the notification reads it locally, nothing is downloaded.
 * Null when this app version doesn't include the logo (a station added to the list later).
 */
@OptIn(ExperimentalResourceApi::class)
private fun Station.bundledLogoUri(): Uri? =
    logo?.let { runCatching { Uri.parse(Res.getUri("files/logos/$it")) }.getOrNull() }

internal fun Station.toMediaItem(artworkUri: Uri? = bundledLogoUri()): MediaItem =
    MediaItem.Builder()
        .setMediaId(id)
        .setUri(streamUrl)
        .setMimeType(if (streamUrl.substringBefore('?').endsWith(".m3u8")) MimeTypes.APPLICATION_M3U8 else null)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(name)
                .setArtist(subtitle)
                .setArtworkUri(artworkUri)
                .setExtras(logo?.let { Bundle().apply { putString(LOGO_EXTRA, it) } })
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                .build()
        )
        .build()

internal fun List<Station>.search(query: String): List<Station> {
    val words = query.lowercase().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return this
    return filter { station ->
        val text = "${station.name} ${station.city} ${station.language}".lowercase()
        words.all { it in text }
    }
}
