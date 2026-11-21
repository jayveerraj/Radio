package com.jayveerraj.radio.app.di

import com.jayveerraj.radio.app.player.RadioPlayer
import com.jayveerraj.radio.data.datastore.dataStorePreferences
import com.jayveerraj.radio.playback.AndroidRadioPlayer
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single<HttpClientEngine> { OkHttp.create() }
        single { AndroidRadioPlayer(androidContext()) } bind RadioPlayer::class
        singleOf(::dataStorePreferences)
    }