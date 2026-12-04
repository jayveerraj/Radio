package com.jayveerraj.radio.presentation.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import org.jetbrains.compose.resources.stringResource
import com.jayveerraj.radio.app.utils.Theme
import com.jayveerraj.radio.presentation.settings.components.ClearDataDialog
import com.jayveerraj.radio.presentation.settings.components.ScanDialog
import com.jayveerraj.radio.presentation.settings.components.SettingItem
import com.jayveerraj.radio.presentation.settings.components.SettingSwitchItem
import com.jayveerraj.radio.presentation.settings.components.ThemeSelectionDialog
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.auto_update
import com.jayveerraj.radio.resources.auto_update_summary
import com.jayveerraj.radio.resources.clear_data
import com.jayveerraj.radio.resources.go_back
import com.jayveerraj.radio.resources.scan_stations
import com.jayveerraj.radio.resources.setting
import com.jayveerraj.radio.resources.theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    rootNavController: NavController,
    viewModel: SettingViewModel
) {
    when {
        viewModel.isThemeDialog -> {
            ThemeSelectionDialog(
                currentTheme = viewModel.theme ?: Theme.SYSTEM_DEFAULT.name,
                onThemeChange = { theme ->
                    viewModel.onChangeTheme(theme)
                },
                onDismissRequest = {
                    viewModel.themeDialogToggle()
                }
            )
        }

        viewModel.isClearDataDialog -> {
            ClearDataDialog(
                onDeleteHistory = {
                    viewModel.onClearDataClick()
                },
                onDismissRequest = {
                    viewModel.clearDataDialogToggle()
                },
            )
        }

        viewModel.scanState != ScanState.Idle -> {
            ScanDialog(
                state = viewModel.scanState,
                onDismissRequest = viewModel::dismissScanResult,
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(Res.string.setting))
                },
                navigationIcon = {
                    IconButton(onClick = {
                        rootNavController.navigateUp()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(Res.string.go_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        val autoUpdate by viewModel.autoUpdate.collectAsStateWithLifecycle()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            item {
                SettingSwitchItem(
                    checked = autoUpdate,
                    onCheckedChange = viewModel::onAutoUpdateChange,
                    painter = Icons.Filled.Refresh,
                    itemName = stringResource(Res.string.auto_update),
                    summary = stringResource(Res.string.auto_update_summary),
                )
            }
            item {
                SettingItem(
                    onClick = viewModel::onScanClick,
                    painter = Icons.Filled.CheckCircle,
                    itemName = stringResource(Res.string.scan_stations)
                )
            }
            item {
                SettingItem(
                    onClick = {
                        viewModel.themeDialogToggle()
                    },
                    painter = Icons.Filled.Settings,
                    itemName = stringResource(Res.string.theme)
                )
            }
            item {
                SettingItem(
                    onClick = {
                        viewModel.clearDataDialogToggle()
                    },
                    painter = Icons.Filled.Delete,
                    itemName = stringResource(Res.string.clear_data)
                )
            }
        }
    }
}