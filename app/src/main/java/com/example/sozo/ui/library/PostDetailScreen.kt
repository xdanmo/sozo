package com.example.sozo.ui.library

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.ui.components.pressScale
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui
import kotlinx.coroutines.delay

/**
 * Detail screen for a topic — shows the title, description, and all branched ideas.
 * Users add new ideas here, forming a branching structure under the topic.
 */
@Composable
fun PostDetailScreen(
    viewModel: PostDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    var newIdeaText by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }

    // Sync edit fields when post loads
    LaunchedEffect(state.post) {
        state.post?.let {
            editTitle = it.title
            editDescription = it.description
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val cardShape = remember { SquircleShape(rx = 34.dp, ry = 34.dp) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this topic?", color = Ui.TextPrimary) },
            text = { Text("All ideas under this topic will be deleted too.", color = Ui.Muted) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deletePost(onBack)
                }) {
                    Text("Delete", color = Ui.Danger)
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

    Scaffold(
        containerColor = Ui.Bg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // ── Top bar ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    if (isEditing) {
                        viewModel.updatePost(editTitle, editDescription)
                        isEditing = false
                    }
                    onBack()
                }) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Ui.TextPrimary,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (!isEditing) {
                    IconButton(onClick = {
                        isEditing = true
                    }) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Edit topic",
                            tint = Ui.Muted,
                        )
                    }
                } else {
                    TextButton(onClick = {
                        viewModel.updatePost(editTitle, editDescription)
                        isEditing = false
                    }) {
                        Text("Done", color = Ui.Accent, style = Type.Label)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Delete topic",
                            tint = Ui.Danger.copy(alpha = 0.7f),
                        )
                    }
                }
            }

            // Organize ideas into Headings and Subheadings
            val headings = remember(state.ideas) {
                state.ideas.filter { it.parentId == null }
            }
            val subheadingsByParent = remember(state.ideas) {
                state.ideas.filter { it.parentId != null }.groupBy { it.parentId }
            }
            val headingIds = remember(headings) { headings.map { it.id }.toSet() }
            val orphanSubheadings = remember(state.ideas, headingIds) {
                state.ideas.filter { it.parentId != null && it.parentId !in headingIds }
            }
            val displayHeadings = remember(headings, orphanSubheadings) {
                headings + orphanSubheadings
            }

            // ── Content ─────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Title + description
                item(key = "header") {
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        if (isEditing) {
                            BasicTextField(
                                value = editTitle,
                                onValueChange = { editTitle = it },
                                textStyle = Type.Title.copy(color = Ui.TextPrimary),
                                cursorBrush = SolidColor(Ui.Accent),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    Box {
                                        if (editTitle.isEmpty()) {
                                            Text("Topic title", style = Type.Title, color = Ui.Muted)
                                        }
                                        inner()
                                    }
                                },
                            )
                            Spacer(Modifier.height(12.dp))
                            BasicTextField(
                                value = editDescription,
                                onValueChange = { editDescription = it },
                                textStyle = Type.Body.copy(color = Ui.Muted),
                                cursorBrush = SolidColor(Ui.Accent),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    Box {
                                        if (editDescription.isEmpty()) {
                                            Text("Add a description…", style = Type.Body, color = Ui.Muted.copy(alpha = 0.5f))
                                        }
                                        inner()
                                    }
                                },
                            )
                        } else {
                            Text(
                                text = state.post?.title ?: "",
                                style = Type.Title,
                                color = Ui.TextPrimary,
                            )
                            if (!state.post?.description.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = state.post?.description ?: "",
                                    style = Type.Body,
                                    color = Ui.Muted,
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // Ideas count badge
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Ui.Accent.copy(alpha = 0.15f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = "${state.ideas.size} plan${if (state.ideas.size != 1) "s" else ""}",
                                    style = Type.Label,
                                    color = Ui.Accent,
                                )
                            }
                        }
                    }
                }


                // Heading tree groups
                items(displayHeadings, key = { it.id }) { heading ->
                    val subheadings = subheadingsByParent[heading.id].orEmpty()
                    HeadingTreeGroup(
                        heading = heading,
                        subheadings = subheadings,
                        cardShape = cardShape,
                        isEditing = isEditing,
                        activeEditingId = state.activeEditingIdeaId,
                        onHeadingLongClick = { viewModel.addSubheading(parentId = heading.id) },
                        onSubheadingLongClick = { child ->
                            viewModel.addSubheading(parentId = child.parentId ?: heading.id)
                        },
                        onDeleteIdea = { viewModel.deleteIdea(it) },
                        onUpdateIdeaContent = { idea, content ->
                            viewModel.updateIdeaContent(idea, content)
                        },
                        onClearEditing = { viewModel.clearActiveEditingIdeaId() },
                    )
                }

                // Empty ideas state
                if (state.ideas.isEmpty()) {
                    item(key = "empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Ui.Muted.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No plans yet",
                                style = Type.CardTitle,
                                color = Ui.Muted.copy(alpha = 0.5f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Type below to add a plan, then long-press to branch subheadings",
                                style = Type.Small,
                                color = Ui.Muted.copy(alpha = 0.3f),
                            )
                        }
                    }
                }

                // Bottom spacing for input bar
                item(key = "spacer") { Spacer(Modifier.height(80.dp)) }
            }

            // ── Input bar ───────────────────────────────────────────
            IdeaInputBar(
                value = newIdeaText,
                onValueChange = { newIdeaText = it },
                onSubmit = {
                    viewModel.addHeading(newIdeaText)
                    newIdeaText = ""
                },
                placeholder = "Add a plan / heading…",
            )
        }
    }
}

// ── Tree Components ─────────────────────────────────────────────────────

@Composable
private fun HeadingTreeGroup(
    heading: IdeaEntity,
    subheadings: List<IdeaEntity>,
    cardShape: SquircleShape,
    isEditing: Boolean,
    activeEditingId: String?,
    onHeadingLongClick: () -> Unit,
    onSubheadingLongClick: (IdeaEntity) -> Unit,
    onDeleteIdea: (IdeaEntity) -> Unit,
    onUpdateIdeaContent: (IdeaEntity, String) -> Unit,
    onClearEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // 1. Heading Card (Plan)
        IdeaCardItem(
            idea = heading,
            isHeading = true,
            isEditing = isEditing,
            isEditingInline = activeEditingId == heading.id,
            shape = cardShape,
            onLongClick = onHeadingLongClick,
            onDelete = { onDeleteIdea(heading) },
            onUpdateContent = { onUpdateIdeaContent(heading, it) },
            onClearEditing = onClearEditing,
        )

        // 2. Child Subheadings (if any)
        if (subheadings.isNotEmpty()) {
            val lineColor = Ui.CardBorder

            // Spacer with vertical line running down from heading dot at x = 20.dp
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .drawBehind {
                        val trunkX = 20.dp.toPx()
                        drawLine(
                            color = lineColor,
                            start = Offset(trunkX, 0f),
                            end = Offset(trunkX, size.height),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
            )

            subheadings.forEachIndexed { index, child ->
                val isLast = index == subheadings.lastIndex

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Branch line connector
                    Spacer(
                        modifier = Modifier
                            .width(36.dp)
                            .fillMaxHeight()
                            .drawBehind {
                                val strokeWidth = 2.dp.toPx()
                                val trunkX = 20.dp.toPx()
                                val centerY = size.height / 2f
                                val cornerRadius = 8.dp.toPx()

                                // Vertical line from top
                                val bottomY = if (isLast) centerY else size.height
                                drawLine(
                                    color = lineColor,
                                    start = Offset(trunkX, 0f),
                                    end = Offset(trunkX, bottomY),
                                    strokeWidth = strokeWidth,
                                    cap = StrokeCap.Round,
                                )

                                // Branch elbow into child card
                                val path = Path().apply {
                                    moveTo(trunkX, centerY - cornerRadius)
                                    quadraticTo(
                                        trunkX, centerY,
                                        trunkX + cornerRadius, centerY,
                                    )
                                    lineTo(size.width, centerY)
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                            }
                    )

                    // Subheading Card
                    IdeaCardItem(
                        idea = child,
                        isHeading = false,
                        isEditing = isEditing,
                        isEditingInline = activeEditingId == child.id,
                        shape = cardShape,
                        onLongClick = { onSubheadingLongClick(child) },
                        onDelete = { onDeleteIdea(child) },
                        onUpdateContent = { onUpdateIdeaContent(child, it) },
                        onClearEditing = onClearEditing,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Spacing between subheadings with vertical line running down
                if (!isLast) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .drawBehind {
                                val trunkX = 20.dp.toPx()
                                drawLine(
                                    color = lineColor,
                                    start = Offset(trunkX, 0f),
                                    end = Offset(trunkX, size.height),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                    )
                }
            }
        }
    }
}

// ── Idea Card Item (Heading & Subheading) ────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IdeaCardItem(
    idea: IdeaEntity,
    isHeading: Boolean,
    isEditing: Boolean,
    isEditingInline: Boolean,
    shape: SquircleShape,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
    onUpdateContent: (String) -> Unit,
    onClearEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    var inlineText by remember(idea.id) { mutableStateOf(idea.content) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingInline) {
        if (isEditingInline) {
            delay(100)
            runCatching { focusRequester.requestFocus() }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(source)
            .clip(shape)
            .background(if (isHeading) Ui.Card else Ui.Card.copy(alpha = 0.85f))
            .border(
                1.dp,
                if (isEditingInline) Ui.Accent.copy(alpha = 0.5f) else Ui.CardBorder,
                shape
            )
            .combinedClickable(
                interactionSource = source,
                indication = null,
                onClick = {},
                onLongClick = onLongClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Dot indicator
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isHeading) Ui.Accent else Ui.Accent.copy(alpha = 0.6f)),
        )
        Spacer(Modifier.width(12.dp))

        if (isEditingInline) {
            BasicTextField(
                value = inlineText,
                onValueChange = {
                    inlineText = it
                    onUpdateContent(it)
                },
                singleLine = true,
                textStyle = Type.Small.copy(color = Ui.TextPrimary),
                cursorBrush = SolidColor(Ui.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (inlineText.isBlank()) {
                        onDelete()
                    }
                    onClearEditing()
                }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { inner ->
                    Box {
                        if (inlineText.isEmpty()) {
                            Text(
                                if (isHeading) "Heading title…" else "Subheading…",
                                style = Type.Small,
                                color = Ui.Muted.copy(alpha = 0.5f),
                            )
                        }
                        inner()
                    }
                },
            )
        } else {
            Text(
                text = idea.content.ifEmpty { if (isHeading) "New Plan" else "New Subheading" },
                style = Type.Small,
                color = Ui.TextPrimary,
                modifier = Modifier.weight(1f),
            )
        }

        // Delete button visible ONLY when isEditing is active
        if (isEditing) {
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Remove idea",
                    tint = Ui.Danger.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// ── Input Bar ───────────────────────────────────────────────────────────

@Composable
private fun IdeaInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    placeholder: String = "Add a plan / heading…",
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Ui.Bg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = Type.Small.copy(color = Ui.TextPrimary),
            cursorBrush = SolidColor(Ui.Accent),
            modifier = Modifier
                .weight(1f)
                .clip(shape)
                .background(Ui.Field)
                .border(1.dp, Ui.CardBorder, shape)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(placeholder, style = Type.Small, color = Ui.Muted)
                    }
                    inner()
                }
            },
        )
        Spacer(Modifier.width(10.dp))
        IconButton(
            onClick = onSubmit,
            enabled = value.isNotBlank(),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (value.isNotBlank()) Ui.Accent else Ui.CardBorder),
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = "Add heading",
                tint = if (value.isNotBlank()) Ui.OnAccent else Ui.Muted,
            )
        }
    }
}
