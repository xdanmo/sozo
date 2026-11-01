package com.example.sozo.ui.library

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * Strict visual design tokens for the Idea Editor.
 *
 * Background: #000000
 * Primary text: #ECE8DF
 * Secondary/icons: #7B776E
 * Connector lines: #ECE8DF at 13% alpha (34% active)
 * Selected row highlight: #ECE8DF at 7% alpha
 * Delete buttons: #B0645D
 */
object EditorColors {
    val Bg = Color(0xFF000000)
    val Primary = Color(0xFFECE8DF)
    val Secondary = Color(0xFF7B776E)
    val DeleteRed = Color(0xFFB0645D)
    val SheetBg = Color(0xFF121110)
    val Divider = Color(0xFFECE8DF).copy(alpha = 0.13f)

    val ConnectorDefault = Color(0xFFECE8DF).copy(alpha = 0.13f)
    val ConnectorActive = Color(0xFFECE8DF).copy(alpha = 0.34f)
    val SelectedRowHighlight = Color(0xFFECE8DF).copy(alpha = 0.07f)
    val DragPlaceholder = Color(0xFFECE8DF).copy(alpha = 0.04f)
}

object EditorFonts {
    val Serif = FontFamily.Serif
    val Sans = FontFamily.Default
}
