package com.jayveerraj.radio.presentation.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.jayveerraj.radio.app.theme.large
import com.jayveerraj.radio.app.theme.medium

@Composable
fun SettingItem(
    onClick: () -> Unit,
    painter: ImageVector,
    itemName: String,
    itemColor: Color = MaterialTheme.colorScheme.onSurface,
    summary: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }.padding(medium),
        horizontalArrangement = Arrangement.spacedBy(medium, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(large),
            imageVector = painter,
            contentDescription = null,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = itemName,
                color = itemColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Normal
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun SettingSwitchItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    painter: ImageVector,
    itemName: String,
    summary: String,
) {
    SettingItem(
        onClick = { onCheckedChange(!checked) },
        painter = painter,
        itemName = itemName,
        summary = summary,
        trailing = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
    )
}