package com.jayveerraj.radio.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.jayveerraj.radio.app.utils.AppPreferences
import com.jayveerraj.radio.app.utils.Theme
import com.jayveerraj.radio.data.stations.ScanResult
import com.jayveerraj.radio.data.stations.StationRepository

sealed interface ScanState {
    data object Idle : ScanState
    data object Scanning : ScanState
    data object NoInternet : ScanState
    data class Done(val result: ScanResult) : ScanState
}

class SettingViewModel(
    private val appPreferences: AppPreferences,
    private val stationRepository: StationRepository,
) : ViewModel() {

    var theme by mutableStateOf<String?>(appPreferences.getThemeSync())
        private set

    var isThemeDialog by mutableStateOf(false)
        private set

    var isClearDataDialog by mutableStateOf(false)
        private set

    var scanState by mutableStateOf<ScanState>(ScanState.Idle)
        private set

    val autoUpdate: StateFlow<Boolean> = stationRepository.autoUpdate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    init {
        viewModelScope.launch {
            theme = appPreferences.getTheme()
        }
    }

    fun onScanClick() {
        if (scanState == ScanState.Scanning) return
        scanState = ScanState.Scanning
        viewModelScope.launch {
            val result = stationRepository.scan()
            scanState = if (result == null) ScanState.NoInternet else ScanState.Done(result)
        }
    }

    fun dismissScanResult() {
        if (scanState != ScanState.Scanning) scanState = ScanState.Idle
    }

    fun onAutoUpdateChange(enabled: Boolean) {
        viewModelScope.launch { stationRepository.setAutoUpdate(enabled) }
    }

    fun themeDialogToggle() {
        isThemeDialog = !isThemeDialog
    }

    fun clearDataDialogToggle() {
        isClearDataDialog = !isClearDataDialog
    }

    fun onClearDataClick() {
        viewModelScope.launch {
            stationRepository.clearUserData()
            clearDataDialogToggle()
        }
    }

    fun onChangeTheme(theme: Theme) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                appPreferences.changeThemeMode(theme.name)
            }
            this@SettingViewModel.theme = theme.name
            themeDialogToggle()
        }
    }
}