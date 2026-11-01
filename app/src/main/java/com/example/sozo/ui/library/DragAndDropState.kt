package com.example.sozo.ui.library

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.example.sozo.domain.model.DropPosition

data class DragHoverInfo(
    val targetId: String,
    val position: DropPosition,
    val targetRect: Rect,
    val targetDepth: Int,
)

class DragDropState(
    val listState: LazyListState,
) {
    var draggedId by mutableStateOf<String?>(null)
        private set

    var hoverInfo by mutableStateOf<DragHoverInfo?>(null)
        private set

    // Row id -> (Rect relative to LazyColumn, isHeading, depth)
    private val rowBounds = mutableMapOf<String, RowMeta>()

    data class RowMeta(
        val rect: Rect,
        val isHeading: Boolean,
        val depth: Int,
    )

    fun registerBounds(id: String, rect: Rect, isHeading: Boolean, depth: Int) {
        rowBounds[id] = RowMeta(rect, isHeading, depth)
    }

    fun unregisterBounds(id: String) {
        rowBounds.remove(id)
    }

    fun startDragging(id: String) {
        draggedId = id
        hoverInfo = null
    }

    fun updateDrag(pointerY: Float, disallowedIds: Set<String>) {
        val currentDragged = draggedId ?: return
        // Find row under pointerY
        val match = rowBounds.entries.firstOrNull { (_, meta) ->
            pointerY >= meta.rect.top && pointerY <= meta.rect.bottom
        }

        if (match == null || match.key == currentDragged || match.key in disallowedIds) {
            hoverInfo = null
            return
        }

        val targetId = match.key
        val meta = match.value
        val height = meta.rect.height.coerceAtLeast(1f)
        val fraction = (pointerY - meta.rect.top) / height

        val position = if (meta.isHeading) {
            when {
                fraction < 0.30f -> DropPosition.BEFORE
                fraction > 0.70f -> DropPosition.AFTER
                else -> DropPosition.INTO
            }
        } else {
            if (fraction < 0.50f) DropPosition.BEFORE else DropPosition.AFTER
        }

        hoverInfo = DragHoverInfo(
            targetId = targetId,
            position = position,
            targetRect = meta.rect,
            targetDepth = meta.depth,
        )
    }

    fun endDrag(onDrop: (draggedId: String, targetId: String, position: DropPosition) -> Unit) {
        val dragged = draggedId
        val hover = hoverInfo
        if (dragged != null && hover != null) {
            onDrop(dragged, hover.targetId, hover.position)
        }
        draggedId = null
        hoverInfo = null
    }

    fun cancelDrag() {
        draggedId = null
        hoverInfo = null
    }
}

@Composable
fun rememberDragDropState(listState: LazyListState): DragDropState {
    return remember(listState) { DragDropState(listState) }
}
