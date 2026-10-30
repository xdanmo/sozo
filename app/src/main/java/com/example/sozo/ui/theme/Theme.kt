package com.example.sozo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SozoDarkColorScheme = darkColorScheme(
    primary = Ui.Accent,
    onPrimary = Ui.OnAccent,
    secondary = Ui.Muted,
    background = Ui.Bg,
    onBackground = Ui.TextPrimary,
    surface = Ui.Card,
    onSurface = Ui.TextPrimary,
    surfaceVariant = Ui.Field,
    onSurfaceVariant = Ui.Muted,
    error = Ui.Danger,
    outline = Ui.CardBorder,
    scrim = Color.Black.copy(alpha = 0.5f),
)

@Composable
fun SozoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SozoDarkColorScheme,
        typography = SozoTypography,
        content = content,
    )
}