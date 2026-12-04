package com.jayveerraj.radio

import android.app.Application
import androidx.annotation.OptIn
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import org.koin.android.ext.koin.androidContext
import com.jayveerraj.radio.app.di.initKoin

class BaseApplication : Application() {
    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        // The player would otherwise write stream addresses and errors to the system log.
        Log.setLogLevel(Log.LOG_LEVEL_OFF)
        initKoin {
            androidContext(this@BaseApplication)
        }
    }
}