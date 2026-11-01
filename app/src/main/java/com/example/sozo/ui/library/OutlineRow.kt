package com.example.sozo.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sozo.domain.model.*
import java.net.URI

private val IndentWidth = 20.dp

@Composable
fun OutlineRow(
    flatRow: FlatRow,
    isSelected: Boolean,
    isEditMode: Boolean,
    activePathIds: Set<String>,
    isLifted: Boolean,
    hoverInfo: DragHoverInfo?,
    dragDropState: DragDropState,
    ancestorIdsOfLifted: Set<String>,
    onSelect: () -> Unit,
    onToggleCollapse: () -> Unit,
    onDelete: () -> Unit,
    onTextChange: (String) -> Unit,
    onToggleCheckItem: (checklistId: String, itemId: String) -> Unit,
    onUpdateCheckItem: (checklistId: String, itemId: String, text: String) -> Unit,
    onAddCheckItem: (checklistId: String, afterItemId: String) -> Unit,
    onRemoveCheckItem: (checklistId: String, itemId: String) -> Unit,
    onDrop: (draggedId: String, targetId: String, position: DropPosition) -> Unit,
    // Action row callbacks
    onActionAdd: () -> Unit,
    onActionOutdent: () -> Unit,
    onActionIndent: () -> Unit,
    onActionMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val block = flatRow.block
    val depth = flatRow.depth
    val isHeading = block is Heading

    // Track root screen bounds for accurate hit-testing during drag
    var rowTopY by remember { mutableFloatStateOf(0f) }

    val startPadding = (depth * IndentWidth.value).dp + 8.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isLifted) 0.35f else 1f)
            .background(if (isSelected) EditorColors.SelectedRowHighlight else EditorColors.Bg)
            .onGloballyPositioned { coords ->
                val rootBounds = coords.boundsInRoot()
                rowTopY = rootBounds.top
                dragDropState.registerBounds(
                    id = block.id,
                    rect = rootBounds,
                    isHeading = isHeading,
                    depth = depth,
                )
            }
            .pointerInput(block.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        dragDropState.startDragging(block.id)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val currentPointerY = rowTopY + change.position.y
                        dragDropState.updateDrag(currentPointerY, ancestorIdsOfLifted)
                    },
                    onDragEnd = {
                        dragDropState.endDrag { dragged, target, pos ->
                            onDrop(dragged, target, pos)
                        }
                    },
                    onDragCancel = {
                        dragDropState.cancelDrag()
                    }
                )
            }
            // Vertical connector lines
            .drawBehind {
                val strokeWidthPx = 1.dp.toPx()
                for (d in 0 until depth) {
                    val lineX = (8.dp + (d * IndentWidth.value).dp + 24.dp).toPx()
                    val isActiveLevel = flatRow.parentHeadingId in activePathIds
                    val lineColor = if (isActiveLevel) EditorColors.ConnectorActive else EditorColors.ConnectorDefault
                    drawLine(
                        color = lineColor,
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, size.height),
                        strokeWidth = strokeWidthPx,
                    )
                }

                // Draw drop indicator line if hovered
                if (hoverInfo != null && hoverInfo.targetId == block.id) {
                    val indicatorY = when (hoverInfo.position) {
                        DropPosition.BEFORE -> 0f
                        DropPosition.AFTER -> size.height
                        DropPosition.INTO -> size.height
                    }
                    val indicatorStartX = if (hoverInfo.position == DropPosition.INTO) {
                        ((depth + 1) * IndentWidth.value).dp.toPx() + 8.dp.toPx()
                    } else {
                        (depth * IndentWidth.value).dp.toPx() + 8.dp.toPx()
                    }
                    drawLine(
                        color = EditorColors.Primary,
                        start = Offset(indicatorStartX, indicatorY),
                        end = Offset(size.width - 16.dp.toPx(), indicatorY),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect() }
                .padding(start = startPadding, end = 8.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Content area (chevron/bullet + text)
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    when (block) {
                        is Heading -> {
                            HeadingContent(
                                heading = block,
                                depth = depth,
                                isSelected = isSelected,
                                hiddenCount = flatRow.hiddenDescendantCount,
                                onToggleCollapse = onToggleCollapse,
                                onTextChange = onTextChange,
                            )
                        }
                        is TextBlock -> {
                            TextContent(
                                textBlock = block,
                                isSelected = isSelected,
                                onTextChange = onTextChange,
                            )
                        }
                        is ChecklistBlock -> {
                            ChecklistContent(
                                checklist = block,
                                onToggleItem = { onToggleCheckItem(block.id, it) },
                                onUpdateItem = { id, text -> onUpdateCheckItem(block.id, id, text) },
                                onAddItem = { onAddCheckItem(block.id, it) },
                                onRemoveItem = { onRemoveCheckItem(block.id, it) },
                            )
                        }
                        is LinkBlock -> {
                            LinkContent(
                                linkBlock = block,
                            )
                        }
                    }
                }

                // Delete button in edit mode (small muted red minus ring) - 48dp touch target
                AnimatedVisibility(
                    visible = isEditMode,
                    enter = expandHorizontally() + fadeIn(),
                    exit = shrinkHorizontally() + fadeOut(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.dp, EditorColors.DeleteRed, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Delete item",
                                tint = EditorColors.DeleteRed,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            // Contextual Action Row appears directly beneath selected row
            ContextualActionRow(
                visible = isSelected,
                onAddClick = onActionAdd,
                onOutdentClick = onActionOutdent,
                onIndentClick = onActionIndent,
                onMoreClick = onActionMore,
            )
        }
    }
}

@Composable
private fun HeadingContent(
    heading: Heading,
    depth: Int,
    isSelected: Boolean,
    hiddenCount: Int,
    onToggleCollapse: () -> Unit,
    onTextChange: (String) -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (heading.collapsed) 0f else 90f,
        animationSpec = tween(durationMillis = 250),
        label = "chevronRotation",
    )

    val typography = when (depth) {
        0 -> TextStyle(
            fontFamily = EditorFonts.Serif,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = EditorColors.Primary,
        )
        1 -> TextStyle(
            fontFamily = EditorFonts.Serif,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = EditorColors.Primary,
        )
        2 -> TextStyle(
            fontFamily = EditorFonts.Serif,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = EditorColors.Primary,
        )
        else -> TextStyle(
            fontFamily = EditorFonts.Sans,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = EditorColors.Primary,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Chevron or Dot with 48dp minimum touch target
        if (heading.children.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleCollapse),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = if (heading.collapsed) "Expand" else "Collapse",
                    tint = EditorColors.Secondary,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(rotation),
                )
            }
        } else {
            // Small dot for leaf heading
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(EditorColors.Secondary),
                )
            }
        }

        Text(
            text = heading.text.ifBlank { "Untitled" },
            style = typography.copy(
                color = if (heading.text.isBlank()) EditorColors.Secondary else EditorColors.Primary
            ),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
        )

        // Collapsed count badge
        if (heading.collapsed && hiddenCount > 0) {
            Text(
                text = "$hiddenCount",
                style = TextStyle(
                    fontFamily = EditorFonts.Sans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = EditorColors.Secondary,
                ),
                modifier = Modifier.padding(start = 6.dp, end = 4.dp),
            )
        }
    }
}

@Composable
private fun TextContent(
    textBlock: TextBlock,
    isSelected: Boolean,
    onTextChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Small bullet in 48dp target
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(EditorColors.Secondary),
            )
        }

        Text(
            text = textBlock.text.ifBlank { "Empty note" },
            style = TextStyle(
                fontFamily = EditorFonts.Sans,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = if (textBlock.text.isBlank()) EditorColors.Secondary else EditorColors.Primary,
                lineHeight = 22.sp,
            ),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp),
        )
    }
}

@Composable
private fun ChecklistContent(
    checklist: ChecklistBlock,
    onToggleItem: (String) -> Unit,
    onUpdateItem: (String, String) -> Unit,
    onAddItem: (afterId: String) -> Unit,
    onRemoveItem: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        checklist.items.forEach { item ->
            key(item.id) {
                CheckItemRow(
                    item = item,
                    onToggle = { onToggleItem(item.id) },
                    onTextChange = { onUpdateItem(item.id, it) },
                    onEnterPressed = { onAddItem(item.id) },
                    onBackspaceOnEmpty = { onRemoveItem(item.id) },
                )
            }
        }
    }
}

@Composable
private fun CheckItemRow(
    item: CheckItem,
    onToggle: () -> Unit,
    onTextChange: (String) -> Unit,
    onEnterPressed: () -> Unit,
    onBackspaceOnEmpty: () -> Unit,
) {
    var textValue by remember(item.id) { mutableStateOf(item.text) }
    LaunchedEffect(item.text) {
        if (item.text != textValue) textValue = item.text
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Circular checkbox - 48dp touch target
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center,
        ) {
            if (item.done) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(EditorColors.Secondary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = EditorColors.Bg,
                        modifier = Modifier.size(12.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .border(1.dp, EditorColors.Secondary, CircleShape)
                )
            }
        }

        BasicTextField(
            value = textValue,
            onValueChange = {
                textValue = it
                onTextChange(it)
            },
            textStyle = TextStyle(
                fontFamily = EditorFonts.Sans,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = if (item.done) EditorColors.Secondary else EditorColors.Primary,
                textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
            ),
            cursorBrush = SolidColor(EditorColors.Primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(
                onNext = { onEnterPressed() }
            ),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && textValue.isEmpty()) {
                        onBackspaceOnEmpty()
                        true
                    } else false
                },
            decorationBox = { innerTextField ->
                Box {
                    if (textValue.isEmpty()) {
                        Text(
                            text = "To do",
                            style = TextStyle(
                                fontFamily = EditorFonts.Sans,
                                fontSize = 15.sp,
                                color = EditorColors.Secondary,
                            ),
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
private fun LinkContent(
    linkBlock: LinkBlock,
) {
    val domain = remember(linkBlock.url) { extractDomain(linkBlock.url) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = "Web link",
                tint = EditorColors.Secondary,
                modifier = Modifier.size(18.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = linkBlock.title.ifBlank { linkBlock.url },
                style = TextStyle(
                    fontFamily = EditorFonts.Sans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = EditorColors.Primary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (domain.isNotEmpty()) {
                Text(
                    text = domain,
                    style = TextStyle(
                        fontFamily = EditorFonts.Sans,
                        fontSize = 12.sp,
                        color = EditorColors.Secondary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun extractDomain(url: String): String {
    return try {
        val uri = URI(url)
        val host = uri.host ?: url
        host.removePrefix("www.")
    } catch (_: Exception) {
        url.removePrefix("https://").removePrefix("http://").substringBefore("/")
    }
}
