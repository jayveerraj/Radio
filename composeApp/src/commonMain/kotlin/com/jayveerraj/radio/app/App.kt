package com.jayveerraj.radio.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import org.koin.compose.KoinContext
import org.koin.compose.viewmodel.koinViewModel
import com.jayveerraj.radio.app.navigation.NavigationScreenRoot
import com.jayveerraj.radio.app.theme.AppTheme
import com.jayveerraj.radio.app.theme.isAppInDarkTheme
import com.jayveerraj.radio.presentation.settings.SettingViewModel

@Composable
fun App(onDarkThemeChange: (Boolean) -> Unit = {}) {
    KoinContext {
        val settingViewModel = koinViewModel<SettingViewModel>()
        val currentTheme = settingViewModel.theme
        val darkTheme = isAppInDarkTheme(currentTheme)
        val currentOnDarkThemeChange by rememberUpdatedState(onDarkThemeChange)
        LaunchedEffect(darkTheme) { currentOnDarkThemeChange(darkTheme) }
        AppTheme(appTheme = currentTheme, darkTheme = darkTheme) {
            NavigationScreenRoot(
                settingViewModel = settingViewModel
            )
        }
    }
}