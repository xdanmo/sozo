package com.example.sozo.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.repo.PostRepository
import com.example.sozo.domain.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BreadcrumbItem(
    val id: String?,
    val label: String,
)

sealed interface Destination {
    val name: String
    val id: String?

    data class Root(val ideaTitle: String) : Destination {
        override val name: String = ideaTitle.ifBlank { "Idea" }
        override val id: String? = null
    }

    data class HeadingTarget(override val id: String, val headingTitle: String) : Destination {
        override val name: String = headingTitle.ifBlank { "Heading" }
    }
}

data class EditorUiState(
    val idea: Idea? = null,
    val selectedId: String? = null,
    val isEditMode: Boolean = false,
    val destination: Destination = Destination.Root("Idea"),
    val activePathIds: Set<String> = emptySet(),
    val breadcrumbs: List<BreadcrumbItem> = emptyList(),
    val canUndo: Boolean = false,
    val transientMessage: String? = null,
    val flatRows: List<FlatRow> = emptyList(),
)

class PostDetailViewModel(
    private val repository: PostRepository,
    private val postId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<List<Block>>()
    private val maxUndoSnapshots = 40

    private var saveJob: Job? = null

    init {
        viewModelScope.launch {
            val idea = repository.getIdea(postId)
            if (idea != null) {
                updateIdeaState(idea, recordUndo = false)
            }
        }
    }

    private fun updateIdeaState(newIdea: Idea, recordUndo: Boolean = true) {
        val currentBlocks = _uiState.value.idea?.blocks
        if (recordUndo && currentBlocks != null) {
            undoStack.addLast(currentBlocks)
            if (undoStack.size > maxUndoSnapshots) {
                undoStack.removeFirst()
            }
        }

        val blocks = newIdea.blocks
        val selectedId = _uiState.value.selectedId

        val destination = computeDestination(newIdea, selectedId)
        val activePath = computeActivePath(blocks, selectedId)
        val breadcrumbs = computeBreadcrumbs(newIdea, destination)
        val flatRows = TreeOperations.flatten(blocks)

        _uiState.update { current ->
            current.copy(
                idea = newIdea,
                destination = destination,
                activePathIds = activePath,
                breadcrumbs = breadcrumbs,
                canUndo = undoStack.isNotEmpty(),
                flatRows = flatRows,
            )
        }

        debounceSave(newIdea)
    }

    private fun computeDestination(idea: Idea, selectedId: String?): Destination {
        if (selectedId == null) {
            return Destination.Root(idea.title)
        }
        val block = TreeOperations.find(idea.blocks, selectedId) ?: return Destination.Root(idea.title)
        return when (block) {
            is Heading -> Destination.HeadingTarget(block.id, block.text)
            else -> {
                val path = TreeOperations.pathTo(idea.blocks, selectedId)
                val parentHeading = path.dropLast(1).lastOrNull { it is Heading } as? Heading
                if (parentHeading != null) {
                    Destination.HeadingTarget(parentHeading.id, parentHeading.text)
                } else {
                    Destination.Root(idea.title)
                }
            }
        }
    }

    private fun computeActivePath(blocks: List<Block>, selectedId: String?): Set<String> {
        if (selectedId == null) return emptySet()
        return TreeOperations.pathTo(blocks, selectedId).map { it.id }.toSet()
    }

    private fun computeBreadcrumbs(idea: Idea, destination: Destination): List<BreadcrumbItem> {
        val rootCrumb = BreadcrumbItem(id = null, label = idea.title.ifBlank { "Idea" })
        if (destination is Destination.HeadingTarget) {
            val path = TreeOperations.pathTo(idea.blocks, destination.id)
            val headingCrumbs = path.filterIsInstance<Heading>().map {
                BreadcrumbItem(id = it.id, label = it.text.ifBlank { "Untitled" })
            }
            return listOf(rootCrumb) + headingCrumbs
        }
        return listOf(rootCrumb)
    }

    private fun debounceSave(idea: Idea) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            repository.saveIdea(idea)
        }
    }

    fun selectBlock(id: String?) {
        val currentIdea = _uiState.value.idea ?: return
        val targetId = if (id != null && _uiState.value.selectedId == id) null else id
        val destination = computeDestination(currentIdea, targetId)
        val activePath = computeActivePath(currentIdea.blocks, targetId)
        val breadcrumbs = computeBreadcrumbs(currentIdea, destination)

        _uiState.update {
            it.copy(
                selectedId = targetId,
                destination = destination,
                activePathIds = activePath,
                breadcrumbs = breadcrumbs,
            )
        }
    }

    fun toggleEditMode() {
        _uiState.update { it.copy(isEditMode = !it.isEditMode) }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val previousBlocks = undoStack.removeLast()
        val currentIdea = _uiState.value.idea ?: return
        val restored = currentIdea.copy(blocks = previousBlocks, updatedAt = System.currentTimeMillis())

        val destination = computeDestination(restored, _uiState.value.selectedId)
        val activePath = computeActivePath(previousBlocks, _uiState.value.selectedId)
        val breadcrumbs = computeBreadcrumbs(restored, destination)
        val flatRows = TreeOperations.flatten(previousBlocks)

        _uiState.update { current ->
            current.copy(
                idea = restored,
                destination = destination,
                activePathIds = activePath,
                breadcrumbs = breadcrumbs,
                canUndo = undoStack.isNotEmpty(),
                flatRows = flatRows,
                transientMessage = "Undone",
            )
        }
        debounceSave(restored)
    }

    fun updateTitle(newTitle: String) {
        val current = _uiState.value.idea ?: return
        val updated = current.copy(title = newTitle, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated, recordUndo = false)
    }

    fun addBlock(destinationId: String?, block: Block) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.addInside(current.blocks, destinationId, block)
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated)
    }

    fun indent(id: String) {
        val current = _uiState.value.idea ?: return
        when (val result = TreeOperations.indent(current.blocks, id)) {
            is IndentResult.Success -> {
                val updated = current.copy(blocks = result.blocks, updatedAt = System.currentTimeMillis())
                updateIdeaState(updated)
            }
            is IndentResult.Error -> {
                _uiState.update { it.copy(transientMessage = result.message) }
            }
        }
    }

    fun outdent(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.outdent(current.blocks, id)
        if (updatedBlocks != current.blocks) {
            val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
            updateIdeaState(updated)
        }
    }

    fun moveUp(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.moveUp(current.blocks, id)
        if (updatedBlocks != current.blocks) {
            val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
            updateIdeaState(updated)
        }
    }

    fun moveDown(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.moveDown(current.blocks, id)
        if (updatedBlocks != current.blocks) {
            val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
            updateIdeaState(updated)
        }
    }

    fun recordDragUndo() {
        val currentBlocks = _uiState.value.idea?.blocks ?: return
        undoStack.addLast(currentBlocks)
        if (undoStack.size > maxUndoSnapshots) {
            undoStack.removeFirst()
        }
        _uiState.update { it.copy(canUndo = true) }
    }

    fun moveBlock(id: String, targetId: String, position: DropPosition, recordUndo: Boolean = true) {
        val current = _uiState.value.idea ?: return
        when (val result = TreeOperations.move(current.blocks, id, targetId, position)) {
            is MoveResult.Success -> {
                val updated = current.copy(blocks = result.blocks, updatedAt = System.currentTimeMillis())
                updateIdeaState(updated, recordUndo = recordUndo)
            }
            is MoveResult.Error -> {
                if (recordUndo) {
                    _uiState.update { it.copy(transientMessage = result.message) }
                }
            }
        }
    }

    fun deleteBlock(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.delete(current.blocks, id)
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        val newSelected = if (_uiState.value.selectedId == id) null else _uiState.value.selectedId

        _uiState.update { it.copy(selectedId = newSelected) }
        updateIdeaState(updated)
        _uiState.update { it.copy(transientMessage = "Deleted block") }
    }

    fun toggleCollapse(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.toggleCollapse(current.blocks, id)
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())

        // If collapse hides the selected node, select the heading instead
        val resolvedSelection = TreeOperations.resolveSelectionAfterCollapse(
            updatedBlocks,
            collapsedHeadingId = id,
            currentSelectedId = _uiState.value.selectedId
        )
        _uiState.update { it.copy(selectedId = resolvedSelection) }
        updateIdeaState(updated, recordUndo = false)
    }

    fun collapseAllInside(id: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.collapseAllInside(current.blocks, id)
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())

        val resolvedSelection = TreeOperations.resolveSelectionAfterCollapse(
            updatedBlocks,
            collapsedHeadingId = id,
            currentSelectedId = _uiState.value.selectedId
        )
        _uiState.update { it.copy(selectedId = resolvedSelection) }
        updateIdeaState(updated, recordUndo = false)
    }

    fun editBlockText(id: String, newText: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.editBlock(current.blocks, id) { b ->
            when (b) {
                is Heading -> b.copy(text = newText)
                is TextBlock -> b.copy(text = newText)
                is LinkBlock -> b.copy(title = newText)
                else -> b
            }
        }
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated, recordUndo = false)
    }

    fun toggleCheckItem(checklistId: String, itemId: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.editBlock(current.blocks, checklistId) { b ->
            if (b is ChecklistBlock) {
                b.copy(items = b.items.map { item ->
                    if (item.id == itemId) item.copy(done = !item.done) else item
                })
            } else b
        }
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated)
    }

    fun updateCheckItemText(checklistId: String, itemId: String, newText: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.editBlock(current.blocks, checklistId) { b ->
            if (b is ChecklistBlock) {
                b.copy(items = b.items.map { item ->
                    if (item.id == itemId) item.copy(text = newText) else item
                })
            } else b
        }
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated, recordUndo = false)
    }

    fun addCheckItem(checklistId: String, afterItemId: String? = null) {
        val current = _uiState.value.idea ?: return
        val newItem = CheckItem(text = "", done = false)
        val updatedBlocks = TreeOperations.editBlock(current.blocks, checklistId) { b ->
            if (b is ChecklistBlock) {
                val mutable = b.items.toMutableList()
                val idx = if (afterItemId != null) mutable.indexOfFirst { it.id == afterItemId } else -1
                if (idx != -1) mutable.add(idx + 1, newItem) else mutable.add(newItem)
                b.copy(items = mutable)
            } else b
        }
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated)
    }

    fun removeCheckItem(checklistId: String, itemId: String) {
        val current = _uiState.value.idea ?: return
        val updatedBlocks = TreeOperations.editBlock(current.blocks, checklistId) { b ->
            if (b is ChecklistBlock) {
                b.copy(items = b.items.filterNot { it.id == itemId })
            } else b
        }
        val updated = current.copy(blocks = updatedBlocks, updatedAt = System.currentTimeMillis())
        updateIdeaState(updated)
    }

    fun clearTransientMessage() {
        _uiState.update { it.copy(transientMessage = null) }
    }

    fun deletePost(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val post = repository.getPostById(postId)
            if (post != null) {
                repository.deletePost(post)
                onDeleted()
            }
        }
    }

    class Factory(
        private val repository: PostRepository,
        private val postId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PostDetailViewModel(repository, postId) as T
    }
}
