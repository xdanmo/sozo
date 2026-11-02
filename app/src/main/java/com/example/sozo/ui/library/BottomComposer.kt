package com.example.sozo.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ComposerMode(val label: String) {
    TEXT("Text"),
    HEADING("Heading"),
    SUBHEADING("Subheading"),
    CHECKLIST("Checklist"),
}

@Composable
fun BottomComposer(
    breadcrumbs: List<BreadcrumbItem>,
    destinationName: String,
    mode: ComposerMode = ComposerMode.TEXT,
    onModeChange: (ComposerMode) -> Unit = {},
    focusRequester: FocusRequester? = null,
    onSelectCrumb: (String?) -> Unit,
    onPlusClick: () -> Unit,
    onSend: (text: String, mode: ComposerMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember { mutableStateOf("") }

    val placeholderText = when (mode) {
        ComposerMode.HEADING -> "Enter heading title..."
        ComposerMode.SUBHEADING -> "Enter subheading title..."
        ComposerMode.CHECKLIST -> "Add checklist item..."
        ComposerMode.TEXT -> "Add text to \"$destinationName\"..."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorColors.Bg)
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Thin hairline separator
        HorizontalDivider(
            color = EditorColors.Divider,
            thickness = 0.5.dp,
        )

        // Breadcrumb path
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val displayCrumbs = remember(breadcrumbs) {
                if (breadcrumbs.size <= 3) {
                    breadcrumbs.map { it to false }
                } else {
                    listOf(
                        breadcrumbs.first() to false,
                        BreadcrumbItem(id = null, label = "…") to true,
                        breadcrumbs[breadcrumbs.size - 2] to false,
                        breadcrumbs.last() to false,
                    )
                }
            }

            displayCrumbs.forEachIndexed { index, (crumb, isEllipsis) ->
                val isLast = index == displayCrumbs.lastIndex
                val color = if (isLast) EditorColors.Primary else EditorColors.Secondary

                Text(
                    text = crumb.label,
                    style = TextStyle(
                        fontFamily = EditorFonts.Sans,
                        fontSize = 12.sp,
                        fontWeight = if (isLast) FontWeight.Medium else FontWeight.Normal,
                        color = color,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .then(
                            if (!isEllipsis) {
                                Modifier.clickable { onSelectCrumb(crumb.id) }
                            } else Modifier
                        )
                        .padding(vertical = 4.dp),
                )

                if (!isLast) {
                    Text(
                        text = " → ",
                        style = TextStyle(
                            fontFamily = EditorFonts.Sans,
                            fontSize = 11.sp,
                            color = EditorColors.Secondary.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
            }
        }

        // Bottom input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Three-dot mode button (opens creation options)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPlusClick),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (mode != ComposerMode.TEXT) EditorColors.Primary else EditorColors.Divider
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (mode == ComposerMode.HEADING || mode == ComposerMode.SUBHEADING) {
                            Icons.Rounded.Title
                        } else {
                            Icons.Rounded.MoreHoriz
                        },
                        contentDescription = "Options and creation mode",
                        tint = if (mode != ComposerMode.TEXT) EditorColors.Bg else EditorColors.Primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Active mode badge (shown when mode != TEXT)
            if (mode != ComposerMode.TEXT) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorColors.Divider)
                        .clickable { onModeChange(ComposerMode.TEXT) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = mode.label,
                        style = TextStyle(
                            fontFamily = EditorFonts.Sans,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EditorColors.Primary,
                        ),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Reset to text",
                        tint = EditorColors.Secondary,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Text input
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(
                    fontFamily = if (mode == ComposerMode.HEADING || mode == ComposerMode.SUBHEADING) EditorFonts.Serif else EditorFonts.Sans,
                    fontSize = 15.sp,
                    fontWeight = if (mode == ComposerMode.HEADING || mode == ComposerMode.SUBHEADING) FontWeight.SemiBold else FontWeight.Normal,
                    color = EditorColors.Primary,
                ),
                cursorBrush = SolidColor(EditorColors.Primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            onSend(trimmed, mode)
                            text = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .padding(vertical = 12.dp),
                decorationBox = { innerTextField ->
                    Box {
                        if (text.isEmpty()) {
                            Text(
                                text = placeholderText,
                                style = TextStyle(
                                    fontFamily = EditorFonts.Sans,
                                    fontSize = 15.sp,
                                    color = EditorColors.Secondary,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            // Plus button to add the entered text/block
            AnimatedVisibility(
                visible = text.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                IconButton(
                    onClick = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            onSend(trimmed, mode)
                            text = ""
                        }
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add ${mode.label}",
                        tint = EditorColors.Primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
