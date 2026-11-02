package com.example.sozo.ui.library

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.example.sozo.domain.model.DropPosition

class DragDropState(
    val listState: LazyListState,
) {
    var draggedId by mutableStateOf<String?>(null)
        private set

    private var lastMoveTargetId: String? = null
    private var lastMovePosition: DropPosition? = null

    // Row id -> (Rect in root coords, isHeading, depth)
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
        lastMoveTargetId = null
        lastMovePosition = null
    }

    fun updateDrag(
        pointerY: Float,
        disallowedIds: Set<String>,
        onRealtimeMove: (draggedId: String, targetId: String, position: DropPosition) -> Unit,
    ) {
        val currentDragged = draggedId ?: return

        // Find row under pointerY
        val match = rowBounds.entries.firstOrNull { (_, meta) ->
            pointerY >= meta.rect.top && pointerY <= meta.rect.bottom
        }

        if (match == null || match.key == currentDragged || match.key in disallowedIds) {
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

        if (targetId != lastMoveTargetId || position != lastMovePosition) {
            lastMoveTargetId = targetId
            lastMovePosition = position
            onRealtimeMove(currentDragged, targetId, position)
        }
    }

    fun endDrag() {
        draggedId = null
        lastMoveTargetId = null
        lastMovePosition = null
    }

    fun cancelDrag() {
        draggedId = null
        lastMoveTargetId = null
        lastMovePosition = null
    }
}

@Composable
fun rememberDragDropState(listState: LazyListState): DragDropState {
    return remember(listState) { DragDropState(listState) }
}
