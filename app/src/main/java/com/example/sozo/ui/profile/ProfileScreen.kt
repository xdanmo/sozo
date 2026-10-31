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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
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
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // Avatar and name
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Ui.Accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                tint = Ui.Accent,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Your Space", style = Type.Title, color = Ui.TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text("All your scattered ideas, organized.", style = Type.Small, color = Ui.Muted)

        Spacer(Modifier.height(28.dp))

        // Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                label = "Topics",
                value = "${state.topicCount}",
                icon = Icons.Rounded.AutoAwesomeMosaic,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Ideas",
                value = "${state.ideaCount}",
                icon = Icons.Rounded.Lightbulb,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Avg",
                value = if (state.topicCount > 0) {
                    "%.1f".format(state.ideaCount.toFloat() / state.topicCount)
                } else "0",
                icon = Icons.Rounded.Analytics,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(32.dp))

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

        Spacer(Modifier.height(120.dp))
    }
}

// ── Stat Card ───────────────────────────────────────────────────────────

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val shape = remember { SquircleShape(rx = 34.dp, ry = 34.dp) }
    Column(
        modifier = modifier
            .clip(shape)
            .background(Ui.Card)
            .border(1.dp, Ui.CardBorder, shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Ui.Accent,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(value, style = Type.SectionHeader, color = Ui.TextPrimary)
        Spacer(Modifier.height(2.dp))
        Text(label, style = Type.Label, color = Ui.Muted)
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
