package com.jayveerraj.radio.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.jayveerraj.radio.app.utils.Theme

@Composable
fun isAppInDarkTheme(appTheme: String?): Boolean = when (appTheme) {
    Theme.LIGHT_MODE.name -> false
    Theme.DARK_MODE.name -> true
    else -> isSystemInDarkTheme()
}

@Composable
fun AppTheme(
    appTheme: String?,
    darkTheme: Boolean = isAppInDarkTheme(appTheme),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        shapes = AppShapes,
        typography = AppTypography(),
        content = content,
    )
}