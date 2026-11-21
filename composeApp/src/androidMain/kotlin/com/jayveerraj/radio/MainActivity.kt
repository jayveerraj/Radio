package com.jayveerraj.radio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.jayveerraj.radio.app.App
import com.jayveerraj.radio.playback.AndroidRadioPlayer
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val radioPlayer: AndroidRadioPlayer by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            enableEdgeToEdge(
                SystemBarStyle.dark(MaterialTheme.colorScheme.onSurface.toArgb()),
                SystemBarStyle.dark(MaterialTheme.colorScheme.onSurface.toArgb()),
            )
            App()
        }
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