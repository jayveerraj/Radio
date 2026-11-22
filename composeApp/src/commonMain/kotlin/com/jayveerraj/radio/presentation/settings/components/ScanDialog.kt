package com.jayveerraj.radio.presentation.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jayveerraj.radio.presentation.settings.ScanState
import com.jayveerraj.radio.resources.Res
import com.jayveerraj.radio.resources.close
import com.jayveerraj.radio.resources.scan_all_ok
import com.jayveerraj.radio.resources.scan_checking
import com.jayveerraj.radio.resources.scan_no_internet
import com.jayveerraj.radio.resources.scan_not_responding
import com.jayveerraj.radio.resources.scan_result
import com.jayveerraj.radio.resources.scan_stations
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScanDialog(
    state: ScanState,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.scan_stations)) },
        text = {
            when (state) {
                ScanState.Idle, ScanState.Scanning -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text(stringResource(Res.string.scan_checking))
                }

                ScanState.NoInternet -> Text(stringResource(Res.string.scan_no_internet))

                is ScanState.Done -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val result = state.result
                    Text(
                        stringResource(
                            Res.string.scan_result,
                            result.total - result.offline.size,
                            result.total,
                        )
                    )
                    if (result.offline.isEmpty()) {
                        Text(stringResource(Res.string.scan_all_ok))
                    } else {
                        Text(stringResource(Res.string.scan_not_responding, result.offline.joinToString(", ")))
                    }
                }
            }
        },
        confirmButton = {
            if (state != ScanState.Scanning) {
                TextButton(onClick = onDismissRequest) { Text(stringResource(Res.string.close)) }
            }
        },
    )
}
