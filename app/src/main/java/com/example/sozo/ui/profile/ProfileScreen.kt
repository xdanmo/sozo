package com.example.sozo.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete all data?", color = Ui.TextPrimary) },
            text = { Text("This will permanently delete all your topics and ideas. This cannot be undone.", color = Ui.Muted) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllData()
                    showDeleteDialog = false
                }) {
                    Text("Delete everything", color = Ui.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = Ui.Muted)
                }
            },
            containerColor = Ui.Card,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ui.Bg)
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(54.dp))

        // Top bar: "Settings" title on left, Close button on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Settings",
                style = Type.Title,
                color = Ui.TextPrimary,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = Ui.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // Settings groups
        Text("General", style = Type.Label, color = Ui.Muted, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        SettingsGroup {
            SettingsRow(
                icon = Icons.Rounded.Palette,
                label = "Appearance",
                trailingText = "Dark",
            )
            HorizontalDivider(color = Ui.CardBorder, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
            SettingsRow(
                icon = Icons.Rounded.Notifications,
                label = "Notifications",
                trailingText = "Off",
            )
        }

        Spacer(Modifier.height(20.dp))

        Text("Data", style = Type.Label, color = Ui.Muted, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        SettingsGroup {
            SettingsRow(
                icon = Icons.Rounded.FileDownload,
                label = "Export data",
                trailingText = "",
            )
        }

        Spacer(Modifier.height(12.dp))

        // Danger zone
        SettingsGroup {
            SettingsRow(
                icon = Icons.Rounded.DeleteForever,
                label = "Delete all data",
                labelColor = Ui.Danger,
                onClick = { showDeleteDialog = true },
            )
        }

        Spacer(Modifier.height(32.dp))

        // Version info
        Text(
            text = "Sozo v1.0 • Made with ☕",
            style = Type.Label,
            color = Ui.Muted.copy(alpha = 0.4f),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        Spacer(Modifier.height(32.dp))
    }
}

// ── Settings Components ─────────────────────────────────────────────────

@Composable
private fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = remember { SquircleShape(rx = 34.dp, ry = 34.dp) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Ui.Card)
            .border(1.dp, Ui.CardBorder, shape)
            .padding(vertical = 4.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    trailingText: String = "",
    labelColor: androidx.compose.ui.graphics.Color = Ui.TextPrimary,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (labelColor == Ui.Danger) Ui.Danger else Ui.Muted,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = Type.Small,
            color = labelColor,
            modifier = Modifier.weight(1f),
        )
        if (trailingText.isNotEmpty()) {
            Text(
                text = trailingText,
                style = Type.Label,
                color = Ui.Muted.copy(alpha = 0.6f),
            )
        }
        if (onClick != null) {
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Ui.Muted.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
