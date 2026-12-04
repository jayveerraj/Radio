package com.jayveerraj.radio.presentation.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_radio
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource

private sealed interface LogoState {
    data object Loading : LogoState
    data object Missing : LogoState
    data class Loaded(val bitmap: ImageBitmap) : LogoState
}

// Decoded logos, so scrolling the grid doesn't decode them again. Only used on the main thread.
private val logoCache = mutableMapOf<String, ImageBitmap>()

/**
 * Station logo built into the app (files/logos/), or a radio icon when the station has none.
 * Logos are never downloaded, so no logo server learns that the app is being used.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun StationLogo(
    logo: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val state by produceState<LogoState>(
        initialValue = logo?.let(logoCache::get)?.let { LogoState.Loaded(it) }
            ?: if (logo == null) LogoState.Missing else LogoState.Loading,
        key1 = logo,
    ) {
        if (logo == null || value is LogoState.Loaded) return@produceState
        value = try {
            val bitmap = Res.readBytes("files/logos/$logo").decodeToImageBitmap()
            logoCache[logo] = bitmap
            LogoState.Loaded(bitmap)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LogoState.Missing
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (val current = state) {
            LogoState.Loading -> PulseAnimation(modifier = Modifier.fillMaxSize())
            LogoState.Missing -> RadioIconFallback()
            is LogoState.Loaded -> Image(
                bitmap = current.bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        }
    }
}

/** Shown for stations without a logo, or when the logo cannot be loaded. */
@Composable
fun RadioIconFallback() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_radio),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxSize(0.6f),
        )
    }
}
