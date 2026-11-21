package com.jayveerraj.radio.app

import androidx.compose.runtime.Composable
import org.koin.compose.KoinContext
import org.koin.compose.viewmodel.koinViewModel
import com.jayveerraj.radio.app.navigation.NavigationScreenRoot
import com.jayveerraj.radio.app.theme.AppTheme
import com.jayveerraj.radio.presentation.settings.SettingViewModel

@Composable
fun App() {
    KoinContext {
        val settingViewModel = koinViewModel<SettingViewModel>()
        val currentTheme = settingViewModel.theme
        AppTheme(currentTheme) {
            NavigationScreenRoot(
                settingViewModel = settingViewModel
            )
        }
    }
}