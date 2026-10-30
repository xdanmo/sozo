package com.example.sozo.ui.library

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.ui.components.pressScale
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui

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
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .statusBarsPadding(),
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
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Delete topic",
                        tint = Ui.Danger.copy(alpha = 0.7f),
                    )
                }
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
                                    text = "${state.ideas.size} idea${if (state.ideas.size != 1) "s" else ""}",
                                    style = Type.Label,
                                    color = Ui.Accent,
                                )
                            }
                        }
                    }
                }

                // Idea cards
                items(state.ideas, key = { it.id }) { idea ->
                    IdeaCard(
                        idea = idea,
                        shape = cardShape,
                        onDelete = { viewModel.deleteIdea(idea) },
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
                                "No ideas yet",
                                style = Type.CardTitle,
                                color = Ui.Muted.copy(alpha = 0.5f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Type below to branch out your thinking",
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
                    viewModel.addIdea(newIdeaText)
                    newIdeaText = ""
                },
            )
        }
    }
}

// ── Idea Card ───────────────────────────────────────────────────────────

@Composable
private fun IdeaCard(
    idea: IdeaEntity,
    shape: SquircleShape,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(source)
            .clip(shape)
            .background(Ui.Card)
            .border(1.dp, Ui.CardBorder, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Branch indicator dot
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Ui.Accent.copy(alpha = 0.6f)),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = idea.content,
            style = Type.Small,
            color = Ui.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Remove idea",
                tint = Ui.Muted.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

// ── Input Bar ───────────────────────────────────────────────────────────

@Composable
private fun IdeaInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Ui.Bg)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .navigationBarsPadding(),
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
                        Text("Add an idea…", style = Type.Small, color = Ui.Muted)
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
                contentDescription = "Add idea",
                tint = if (value.isNotBlank()) Ui.OnAccent else Ui.Muted,
            )
        }
    }
}
