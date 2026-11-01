package com.example.sozo.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sozo.domain.model.*
import kotlinx.coroutines.launch

@Composable
fun PostDetailScreen(
    viewModel: PostDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Transient message snackbar
    LaunchedEffect(state.transientMessage) {
        state.transientMessage?.let { message ->
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = if (state.canUndo) "Undo" else null,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undo()
                }
            }
            viewModel.clearTransientMessage()
        }
    }

    // Intercept back gesture / hardware back when an item is selected to deselect it first
    BackHandler(enabled = state.selectedId != null) {
        viewModel.selectBlock(null)
    }

    val handleBack = {
        if (state.selectedId != null) {
            viewModel.selectBlock(null)
        } else {
            onBack()
        }
    }

    PostDetailContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = handleBack,
        onUpdateTitle = viewModel::updateTitle,
        onToggleEditMode = viewModel::toggleEditMode,
        onUndo = viewModel::undo,
        onSelectBlock = viewModel::selectBlock,
        onToggleCollapse = viewModel::toggleCollapse,
        onCollapseAllInside = viewModel::collapseAllInside,
        onDeleteBlock = viewModel::deleteBlock,
        onEditBlockText = viewModel::editBlockText,
        onIndent = viewModel::indent,
        onOutdent = viewModel::outdent,
        onMoveUp = viewModel::moveUp,
        onMoveDown = viewModel::moveDown,
        onMoveBlock = viewModel::moveBlock,
        onAddBlock = viewModel::addBlock,
        onToggleCheckItem = viewModel::toggleCheckItem,
        onUpdateCheckItem = viewModel::updateCheckItemText,
        onAddCheckItem = viewModel::addCheckItem,
        onRemoveCheckItem = viewModel::removeCheckItem,
        modifier = modifier,
    )
}

@Composable
fun PostDetailContent(
    state: EditorUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onToggleEditMode: () -> Unit,
    onUndo: () -> Unit,
    onSelectBlock: (String?) -> Unit,
    onToggleCollapse: (String) -> Unit,
    onCollapseAllInside: (String) -> Unit,
    onDeleteBlock: (String) -> Unit,
    onEditBlockText: (String, String) -> Unit,
    onIndent: (String) -> Unit,
    onOutdent: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onMoveBlock: (String, String, DropPosition) -> Unit,
    onAddBlock: (destinationId: String?, Block) -> Unit,
    onToggleCheckItem: (checklistId: String, itemId: String) -> Unit,
    onUpdateCheckItem: (checklistId: String, itemId: String, text: String) -> Unit,
    onAddCheckItem: (checklistId: String, afterItemId: String) -> Unit,
    onRemoveCheckItem: (checklistId: String, itemId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val dragDropState = rememberDragDropState(listState)

    var showAddSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var activeMoreBlockId by remember { mutableStateOf<String?>(null) }
    var editingBlock by remember { mutableStateOf<Block?>(null) }

    val liftedSubtreeIds = remember(dragDropState.draggedId, state.idea) {
        val dragged = dragDropState.draggedId
        val idea = state.idea
        if (dragged != null && idea != null) {
            val draggedNode = TreeOperations.find(idea.blocks, dragged)
            val childIds = if (draggedNode is Heading) {
                TreeOperations.flatten(draggedNode.children).map { it.block.id }
            } else emptyList()
            setOf(dragged) + childIds
        } else emptySet()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(EditorColors.Bg),
        containerColor = EditorColors.Bg,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { snackbarData ->
                    Snackbar(
                        snackbarData = snackbarData,
                        containerColor = EditorColors.SheetBg,
                        contentColor = EditorColors.Primary,
                        actionColor = EditorColors.Primary,
                    )
                }
            )
        },
        bottomBar = {
            BottomComposer(
                breadcrumbs = state.breadcrumbs,
                destinationName = state.destination.name,
                onSelectCrumb = onSelectBlock,
                onPlusClick = { showAddSheet = true },
                onSendText = { text ->
                    val newBlock = TextBlock(text = text)
                    onAddBlock(state.destination.id, newBlock)
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Header Bar
            EditorHeader(
                title = state.idea?.title.orEmpty(),
                isEditMode = state.isEditMode,
                canUndo = state.canUndo,
                onBack = onBack,
                onTitleClick = { onSelectBlock(null) },
                onUpdateTitle = onUpdateTitle,
                onUndo = onUndo,
                onToggleEditMode = onToggleEditMode,
            )

            // Outline Tree
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 48.dp),
            ) {
                items(
                    items = state.flatRows,
                    key = { it.block.id },
                ) { flatRow ->
                    val isSelected = flatRow.block.id == state.selectedId
                    val isLifted = flatRow.block.id in liftedSubtreeIds

                    OutlineRow(
                        flatRow = flatRow,
                        isSelected = isSelected,
                        isEditMode = state.isEditMode,
                        activePathIds = state.activePathIds,
                        isLifted = isLifted,
                        hoverInfo = dragDropState.hoverInfo,
                        dragDropState = dragDropState,
                        ancestorIdsOfLifted = liftedSubtreeIds,
                        onSelect = { onSelectBlock(flatRow.block.id) },
                        onToggleCollapse = { onToggleCollapse(flatRow.block.id) },
                        onDelete = { onDeleteBlock(flatRow.block.id) },
                        onTextChange = { onEditBlockText(flatRow.block.id, it) },
                        onToggleCheckItem = onToggleCheckItem,
                        onUpdateCheckItem = onUpdateCheckItem,
                        onAddCheckItem = onAddCheckItem,
                        onRemoveCheckItem = onRemoveCheckItem,
                        onDrop = { dragged, target, pos -> onMoveBlock(dragged, target, pos) },
                        onActionAdd = {
                            onSelectBlock(flatRow.block.id)
                            showAddSheet = true
                        },
                        onActionOutdent = { onOutdent(flatRow.block.id) },
                        onActionIndent = { onIndent(flatRow.block.id) },
                        onActionMore = {
                            activeMoreBlockId = flatRow.block.id
                            showMoreSheet = true
                        },
                    )
                }

                // Empty space click target to deselect
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                onSelectBlock(null)
                            }
                    )
                }
            }
        }
    }

    // Add block bottom sheet
    if (showAddSheet) {
        val isRoot = state.destination.id == null
        AddBlockBottomSheet(
            destinationName = state.destination.name,
            isRootDestination = isRoot,
            onAddHeading = {
                onAddBlock(null, Heading(text = "", collapsed = false))
            },
            onAddSubheading = {
                onAddBlock(state.destination.id, Heading(text = "", collapsed = false))
            },
            onAddText = {
                onAddBlock(state.destination.id, TextBlock(text = ""))
            },
            onAddChecklist = {
                onAddBlock(
                    state.destination.id,
                    ChecklistBlock(items = listOf(CheckItem(text = "", done = false)))
                )
            },
            onAddLink = { title, url ->
                onAddBlock(state.destination.id, LinkBlock(title = title, url = url))
            },
            onDismiss = { showAddSheet = false },
        )
    }

    // More sheet
    if (showMoreSheet && activeMoreBlockId != null) {
        val blockId = activeMoreBlockId!!
        MoreBottomSheet(
            onEdit = {
                editingBlock = state.idea?.let { idea -> TreeOperations.find(idea.blocks, blockId) }
            },
            onMoveUp = {
                onMoveUp(blockId)
            },
            onMoveDown = {
                onMoveDown(blockId)
            },
            onCollapseAll = {
                onCollapseAllInside(blockId)
            },
            onDismiss = {
                showMoreSheet = false
                activeMoreBlockId = null
            },
        )
    }

    // Rename / Edit Dialog
    if (editingBlock != null) {
        val blockToEdit = editingBlock!!
        val initialText = when (blockToEdit) {
            is Heading -> blockToEdit.text
            is TextBlock -> blockToEdit.text
            is LinkBlock -> blockToEdit.title
            else -> ""
        }
        var currentEditText by remember(blockToEdit.id) { mutableStateOf(initialText) }

        AlertDialog(
            onDismissRequest = { editingBlock = null },
            containerColor = EditorColors.SheetBg,
            titleContentColor = EditorColors.Primary,
            textContentColor = EditorColors.Primary,
            title = {
                Text(
                    text = if (blockToEdit is Heading) "Edit Heading" else "Edit Text",
                    style = TextStyle(
                        fontFamily = EditorFonts.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                )
            },
            text = {
                BasicTextField(
                    value = currentEditText,
                    onValueChange = { currentEditText = it },
                    textStyle = TextStyle(
                        fontFamily = EditorFonts.Sans,
                        fontSize = 16.sp,
                        color = EditorColors.Primary,
                    ),
                    cursorBrush = SolidColor(EditorColors.Primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (currentEditText.isEmpty()) {
                                Text("Enter text...", color = EditorColors.Secondary, fontSize = 16.sp)
                            }
                            innerTextField()
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditBlockText(blockToEdit.id, currentEditText)
                        editingBlock = null
                    }
                ) {
                    Text("Save", color = EditorColors.Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBlock = null }) {
                    Text("Cancel", color = EditorColors.Secondary)
                }
            }
        )
    }
}

@Composable
private fun EditorHeader(
    title: String,
    isEditMode: Boolean,
    canUndo: Boolean,
    onBack: () -> Unit,
    onTitleClick: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUndo: () -> Unit,
    onToggleEditMode: () -> Unit,
) {
    var titleText by remember(title) { mutableStateOf(title) }
    LaunchedEffect(title) {
        if (title != titleText) titleText = title
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = EditorColors.Primary,
                modifier = Modifier.size(22.dp),
            )
        }

        // Editable Serif Title
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    onUpdateTitle(it)
                },
                textStyle = TextStyle(
                    fontFamily = EditorFonts.Serif,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditorColors.Primary,
                ),
                cursorBrush = SolidColor(EditorColors.Primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) onTitleClick() },
                decorationBox = { innerTextField ->
                    Box {
                        if (titleText.isEmpty()) {
                            Text(
                                text = "Idea Title",
                                style = TextStyle(
                                    fontFamily = EditorFonts.Serif,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EditorColors.Secondary.copy(alpha = 0.5f),
                                ),
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }

        // Undo button
        IconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo change",
                tint = if (canUndo) EditorColors.Primary else EditorColors.Secondary.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp),
            )
        }

        // Edit / Done toggle
        TextButton(
            onClick = onToggleEditMode,
            modifier = Modifier.defaultMinSize(minWidth = 56.dp, minHeight = 48.dp),
        ) {
            Text(
                text = if (isEditMode) "Done" else "Edit",
                style = TextStyle(
                    fontFamily = EditorFonts.Sans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isEditMode) EditorColors.Primary else EditorColors.Secondary,
                ),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

private val previewIdea = Idea(
    id = "idea_1",
    title = "Next-Gen Architecture",
    updatedAt = System.currentTimeMillis(),
    blocks = listOf(
        Heading(
            id = "h1",
            text = "1. Core Philosophy",
            collapsed = false,
            children = listOf(
                TextBlock(id = "t1", text = "Simplicity is prerequisite for reliability."),
                Heading(
                    id = "h1_1",
                    text = "1.1 Data Flow",
                    collapsed = false,
                    children = listOf(
                        Heading(
                            id = "h1_1_1",
                            text = "1.1.1 Immutable Models",
                            collapsed = false,
                            children = listOf(
                                Heading(
                                    id = "h1_1_1_1",
                                    text = "1.1.1.1 Deep Tree Serialization",
                                    collapsed = false,
                                    children = listOf(
                                        TextBlock(id = "t2", text = "Polymorphic kotlinx.serialization."),
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        Heading(
            id = "h2",
            text = "2. Milestones",
            collapsed = false,
            children = listOf(
                ChecklistBlock(
                    id = "c1",
                    items = listOf(
                        CheckItem("c1_1", "Draft schema", done = true),
                        CheckItem("c1_2", "Pure Kotlin operations", done = true),
                        CheckItem("c1_3", "Compose UI implementation", done = false),
                    )
                ),
                LinkBlock(id = "l1", title = "Compose Guidelines", url = "https://developer.android.com"),
            )
        )
    )
)

@Preview(name = "Outline Deep Nesting", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewOutlineDeepNesting() {
    val flatRows = TreeOperations.flatten(previewIdea.blocks)
    PostDetailContent(
        state = EditorUiState(
            idea = previewIdea,
            selectedId = null,
            flatRows = flatRows,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onBack = {},
        onUpdateTitle = {},
        onToggleEditMode = {},
        onUndo = {},
        onSelectBlock = {},
        onToggleCollapse = {},
        onCollapseAllInside = {},
        onDeleteBlock = {},
        onEditBlockText = { _, _ -> },
        onIndent = {},
        onOutdent = {},
        onMoveUp = {},
        onMoveDown = {},
        onMoveBlock = { _, _, _ -> },
        onAddBlock = { _, _ -> },
        onToggleCheckItem = { _, _ -> },
        onUpdateCheckItem = { _, _, _ -> },
        onAddCheckItem = { _, _ -> },
        onRemoveCheckItem = { _, _ -> },
    )
}

@Preview(name = "Selected Heading with Action Row", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewSelectedHeadingWithActionRow() {
    val flatRows = TreeOperations.flatten(previewIdea.blocks)
    PostDetailContent(
        state = EditorUiState(
            idea = previewIdea,
            selectedId = "h1",
            destination = Destination.HeadingTarget("h1", "1. Core Philosophy"),
            activePathIds = setOf("h1"),
            breadcrumbs = listOf(
                BreadcrumbItem(null, "Next-Gen Architecture"),
                BreadcrumbItem("h1", "1. Core Philosophy")
            ),
            flatRows = flatRows,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onBack = {},
        onUpdateTitle = {},
        onToggleEditMode = {},
        onUndo = {},
        onSelectBlock = {},
        onToggleCollapse = {},
        onCollapseAllInside = {},
        onDeleteBlock = {},
        onEditBlockText = { _, _ -> },
        onIndent = {},
        onOutdent = {},
        onMoveUp = {},
        onMoveDown = {},
        onMoveBlock = { _, _, _ -> },
        onAddBlock = { _, _ -> },
        onToggleCheckItem = { _, _ -> },
        onUpdateCheckItem = { _, _, _ -> },
        onAddCheckItem = { _, _ -> },
        onRemoveCheckItem = { _, _ -> },
    )
}

@Preview(name = "Edit Mode with Delete Buttons", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewEditMode() {
    val flatRows = TreeOperations.flatten(previewIdea.blocks)
    PostDetailContent(
        state = EditorUiState(
            idea = previewIdea,
            isEditMode = true,
            canUndo = true,
            flatRows = flatRows,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onBack = {},
        onUpdateTitle = {},
        onToggleEditMode = {},
        onUndo = {},
        onSelectBlock = {},
        onToggleCollapse = {},
        onCollapseAllInside = {},
        onDeleteBlock = {},
        onEditBlockText = { _, _ -> },
        onIndent = {},
        onOutdent = {},
        onMoveUp = {},
        onMoveDown = {},
        onMoveBlock = { _, _, _ -> },
        onAddBlock = { _, _ -> },
        onToggleCheckItem = { _, _ -> },
        onUpdateCheckItem = { _, _, _ -> },
        onAddCheckItem = { _, _ -> },
        onRemoveCheckItem = { _, _ -> },
    )
}

@Preview(name = "Add Bottom Sheet", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewAddBottomSheet() {
    AddBlockBottomSheet(
        destinationName = "1. Core Philosophy",
        isRootDestination = false,
        onAddHeading = {},
        onAddSubheading = {},
        onAddText = {},
        onAddChecklist = {},
        onAddLink = { _, _ -> },
        onDismiss = {},
    )
}
