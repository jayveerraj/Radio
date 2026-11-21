package com.jayveerraj.radio.app.di

import com.jayveerraj.radio.app.utils.AppPreferences
import com.jayveerraj.radio.app.utils.HttpClientFactory
import com.jayveerraj.radio.data.stations.StationRepository
import com.jayveerraj.radio.presentation.home.HomeViewModel
import com.jayveerraj.radio.presentation.settings.SettingViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule = module {
    single { HttpClientFactory.create(get()) }
    singleOf(::StationRepository)
    singleOf(::AppPreferences)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SettingViewModel)
}