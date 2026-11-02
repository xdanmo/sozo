package com.example.sozo.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBlockBottomSheet(
    destinationName: String,
    isRootDestination: Boolean = true,
    onSelectMode: (ComposerMode) -> Unit,
    onAddLink: (title: String, url: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var isEnteringLink by remember { mutableStateOf(false) }
    var linkTitle by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = EditorColors.SheetBg,
        contentColor = EditorColors.Primary,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = EditorColors.Secondary.copy(alpha = 0.5f)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            if (!isEnteringLink) {
                Text(
                    text = "Add inside \"$destinationName\"",
                    style = TextStyle(
                        fontFamily = EditorFonts.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EditorColors.Primary,
                    ),
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                if (isRootDestination) {
                    AddOptionItem(
                        icon = Icons.Rounded.Title,
                        title = "Heading",
                        subtitle = "Top-level section heading",
                        onClick = {
                            onDismiss()
                            onSelectMode(ComposerMode.HEADING)
                        },
                    )
                } else {
                    AddOptionItem(
                        icon = Icons.Rounded.Title,
                        title = "Subheading",
                        subtitle = "Nested section inside \"$destinationName\"",
                        onClick = {
                            onDismiss()
                            onSelectMode(ComposerMode.SUBHEADING)
                        },
                    )
                    AddOptionItem(
                        icon = Icons.Rounded.Title,
                        title = "Main Heading",
                        subtitle = "New top-level section heading",
                        onClick = {
                            onDismiss()
                            onSelectMode(ComposerMode.HEADING)
                        },
                    )
                }

                AddOptionItem(
                    icon = Icons.AutoMirrored.Rounded.Notes,
                    title = "Text",
                    subtitle = "Notes, thoughts, and paragraphs",
                    onClick = {
                        onDismiss()
                        onSelectMode(ComposerMode.TEXT)
                    },
                )

                AddOptionItem(
                    icon = Icons.Rounded.CheckBox,
                    title = "Checklist",
                    subtitle = "Interactive to-do list",
                    onClick = {
                        onDismiss()
                        onSelectMode(ComposerMode.CHECKLIST)
                    },
                )

                AddOptionItem(
                    icon = Icons.Rounded.Link,
                    title = "Link",
                    subtitle = "Bookmark a web URL",
                    onClick = {
                        isEnteringLink = true
                    },
                )

                Spacer(modifier = Modifier.height(16.dp))
            } else {
                Text(
                    text = "Add Web Link",
                    style = TextStyle(
                        fontFamily = EditorFonts.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EditorColors.Primary,
                    ),
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                Text(
                    text = "TITLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditorColors.Secondary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                BasicTextField(
                    value = linkTitle,
                    onValueChange = { linkTitle = it },
                    textStyle = TextStyle(
                        color = EditorColors.Primary,
                        fontSize = 16.sp,
                    ),
                    cursorBrush = SolidColor(EditorColors.Primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (linkTitle.isEmpty()) {
                                Text("Page or article title", color = EditorColors.Secondary, fontSize = 16.sp)
                            }
                            innerTextField()
                        }
                    },
                )

                Text(
                    text = "URL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditorColors.Secondary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                BasicTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    textStyle = TextStyle(
                        color = EditorColors.Primary,
                        fontSize = 16.sp,
                    ),
                    cursorBrush = SolidColor(EditorColors.Primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (linkUrl.isNotBlank()) {
                                onDismiss()
                                onAddLink(linkTitle.ifBlank { linkUrl }, linkUrl)
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (linkUrl.isEmpty()) {
                                Text("https://example.com", color = EditorColors.Secondary, fontSize = 16.sp)
                            }
                            innerTextField()
                        }
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { isEnteringLink = false }) {
                        Text("Back", color = EditorColors.Secondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (linkUrl.isNotBlank()) {
                                onDismiss()
                                onAddLink(linkTitle.ifBlank { linkUrl }, linkUrl)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EditorColors.Primary,
                            contentColor = EditorColors.Bg,
                        ),
                    ) {
                        Text("Add Link", fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AddOptionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EditorColors.Secondary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = EditorFonts.Sans,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = EditorColors.Primary,
                ),
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = EditorFonts.Sans,
                    fontSize = 13.sp,
                    color = EditorColors.Secondary,
                ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreBottomSheet(
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCollapseAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = EditorColors.SheetBg,
        contentColor = EditorColors.Primary,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = EditorColors.Secondary.copy(alpha = 0.5f)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Block Options",
                style = TextStyle(
                    fontFamily = EditorFonts.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EditorColors.Primary,
                ),
                modifier = Modifier.padding(bottom = 16.dp),
            )

            MoreOptionItem(
                icon = Icons.Rounded.Edit,
                title = "Rename / Edit",
                onClick = {
                    onDismiss()
                    onEdit()
                },
            )

            MoreOptionItem(
                icon = Icons.Rounded.ArrowUpward,
                title = "Move Up",
                onClick = {
                    onDismiss()
                    onMoveUp()
                },
            )

            MoreOptionItem(
                icon = Icons.Rounded.ArrowDownward,
                title = "Move Down",
                onClick = {
                    onDismiss()
                    onMoveDown()
                },
            )

            MoreOptionItem(
                icon = Icons.Rounded.UnfoldLess,
                title = "Collapse Everything Inside",
                onClick = {
                    onDismiss()
                    onCollapseAll()
                },
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MoreOptionItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EditorColors.Secondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = TextStyle(
                fontFamily = EditorFonts.Sans,
                fontSize = 16.sp,
                color = EditorColors.Primary,
            ),
        )
    }
}
