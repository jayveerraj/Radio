package com.jayveerraj.radio

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.jayveerraj.radio.app.App
import com.jayveerraj.radio.playback.AndroidRadioPlayer
import org.koin.android.ext.android.inject

// Same scrims enableEdgeToEdge() uses for three-button navigation.
private val LightNavigationScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkNavigationScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : ComponentActivity() {
    private val radioPlayer: AndroidRadioPlayer by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App(onDarkThemeChange = ::applySystemBarStyle)
        }
    }

    private fun applySystemBarStyle(darkTheme: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(LightNavigationScrim, DarkNavigationScrim) { darkTheme },
        )
    }

    override fun onStart() {
        super.onStart()
        radioPlayer.connect()
    }

    override fun onStop() {
        radioPlayer.disconnect()
        super.onStop()
    }
}