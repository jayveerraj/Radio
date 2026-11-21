package com.jayveerraj.radio

import android.app.Application
import org.koin.android.ext.koin.androidContext
import com.jayveerraj.radio.app.di.initKoin

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@BaseApplication)
        }
    }
}