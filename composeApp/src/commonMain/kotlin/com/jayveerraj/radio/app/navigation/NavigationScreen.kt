package com.jayveerraj.radio.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.jayveerraj.radio.presentation.settings.SettingViewModel

private const val TRANSITION_MILLIS = 250
private val fadeSpec = tween<Float>(TRANSITION_MILLIS)
private val slideSpec = tween<IntOffset>(TRANSITION_MILLIS)
private val slideDistance: (Int) -> Int = { fullWidth -> fullWidth / 8 }

@Composable
fun NavigationScreenRoot(
    settingViewModel: SettingViewModel
) {
    val rootNavController = rememberNavController()
    Scaffold {
        NavHost(
            navController = rootNavController,
            startDestination = Route.Home,
            enterTransition = {
                fadeIn(fadeSpec) + slideIntoContainer(SlideDirection.Start, slideSpec, slideDistance)
            },
            exitTransition = {
                fadeOut(fadeSpec) + slideOutOfContainer(SlideDirection.Start, slideSpec, slideDistance)
            },
            popEnterTransition = {
                fadeIn(fadeSpec) + slideIntoContainer(SlideDirection.End, slideSpec, slideDistance)
            },
            popExitTransition = {
                fadeOut(fadeSpec) + slideOutOfContainer(SlideDirection.End, slideSpec, slideDistance)
            },
        ) {
            navGraphBuilder(
                rootNavController = rootNavController,
                settingViewModel = settingViewModel
            )
        }
    }
}