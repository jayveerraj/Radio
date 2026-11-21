package com.jayveerraj.radio.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jayveerraj.radio.presentation.home.HomeScreen
import com.jayveerraj.radio.presentation.settings.SettingScreen
import com.jayveerraj.radio.presentation.settings.SettingViewModel

fun NavGraphBuilder.navGraphBuilder(
    rootNavController: NavController,
    settingViewModel: SettingViewModel
) {
    composable<Route.Home> {
        HomeScreen(
            rootNavController = rootNavController
        )
    }
    composable<Route.Settings> {
        SettingScreen(
            viewModel = settingViewModel,
            rootNavController = rootNavController
        )
    }
}