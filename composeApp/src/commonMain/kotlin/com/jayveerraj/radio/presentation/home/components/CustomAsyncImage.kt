package com.jayveerraj.radio.presentation.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.rememberAsyncImagePainter
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.ic_radio
import org.jetbrains.compose.resources.painterResource

@Composable
fun CustomAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: @Composable () -> Unit = { PulseAnimation(modifier = Modifier.fillMaxSize()) },
    fallback: @Composable () -> Unit = { RadioIconFallback() },
    contentScale: ContentScale = ContentScale.Fit,
) {
    if (imageUrl.isNullOrBlank()) {
        Box(modifier = modifier) { fallback() }
        return
    }

    var imgLoadResult by remember(imageUrl) { mutableStateOf<Result<Painter>?>(null) }

    val painter = rememberAsyncImagePainter(
        model = imageUrl,
        onSuccess = {
            imgLoadResult = if (
                it.painter.intrinsicSize.height > 1 &&
                it.painter.intrinsicSize.width > 1
            ) {
                Result.success(it.painter)
            } else {
                Result.failure(Exception("Invalid Image"))
            }
        },
        onError = {
            imgLoadResult = Result.failure(it.result.throwable)
        }
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (val result = imgLoadResult) {
            null -> placeholder()
            else -> if (result.isSuccess) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painter,
                    contentDescription = contentDescription,
                    contentScale = contentScale
                )
            } else {
                fallback()
            }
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
