package com.example.sozo.domain.model

enum class DropPosition { BEFORE, AFTER, INTO }

sealed class IndentResult {
    data class Success(val blocks: List<Block>) : IndentResult()
    data class Error(val message: String) : IndentResult()
}

sealed class MoveResult {
    data class Success(val blocks: List<Block>) : MoveResult()
    data class Error(val message: String) : MoveResult()
}

data class FlatRow(
    val block: Block,
    val depth: Int,
    val parentHeadingId: String?,
    val isLastSibling: Boolean,
    val hiddenDescendantCount: Int = 0,
)

object TreeOperations {

    fun find(blocks: List<Block>, id: String): Block? {
        for (b in blocks) {
            if (b.id == id) return b
            if (b is Heading) {
                val found = find(b.children, id)
                if (found != null) return found
            }
        }
        return null
    }

    fun pathTo(blocks: List<Block>, id: String): List<Block> {
        val path = mutableListOf<Block>()
        fun search(list: List<Block>): Boolean {
            for (b in list) {
                path.add(b)
                if (b.id == id) return true
                if (b is Heading && search(b.children)) return true
                path.removeAt(path.lastIndex)
            }
            return false
        }
        search(blocks)
        return path
    }

    fun isDescendant(blocks: List<Block>, parentId: String, targetId: String): Boolean {
        val parent = find(blocks, parentId) as? Heading ?: return false
        return find(parent.children, targetId) != null
    }

    fun addInside(blocks: List<Block>, parentId: String?, block: Block): List<Block> {
        if (parentId.isNullOrEmpty()) {
            return blocks + block
        }
        return blocks.map { b ->
            if (b.id == parentId && b is Heading) {
                b.copy(collapsed = false, children = b.children + block)
            } else if (b is Heading) {
                b.copy(children = addInside(b.children, parentId, block))
            } else {
                b
            }
        }
    }

    fun delete(blocks: List<Block>, id: String): List<Block> {
        return blocks.mapNotNull { b ->
            if (b.id == id) null
            else if (b is Heading) b.copy(children = delete(b.children, id))
            else b
        }
    }

    fun toggleCollapse(blocks: List<Block>, id: String): List<Block> {
        return blocks.map { b ->
            if (b.id == id && b is Heading) {
                b.copy(collapsed = !b.collapsed)
            } else if (b is Heading) {
                b.copy(children = toggleCollapse(b.children, id))
            } else {
                b
            }
        }
    }

    fun collapseAllInside(blocks: List<Block>, id: String): List<Block> {
        fun collapseAll(heading: Heading): Heading {
            return heading.copy(
                collapsed = true,
                children = heading.children.map { child ->
                    if (child is Heading) collapseAll(child) else child
                }
            )
        }
        return blocks.map { b ->
            if (b.id == id && b is Heading) {
                collapseAll(b)
            } else if (b is Heading) {
                b.copy(children = collapseAllInside(b.children, id))
            } else {
                b
            }
        }
    }

    fun editBlock(blocks: List<Block>, id: String, transform: (Block) -> Block): List<Block> {
        return blocks.map { b ->
            if (b.id == id) transform(b)
            else if (b is Heading) b.copy(children = editBlock(b.children, id, transform))
            else b
        }
    }

    fun indent(blocks: List<Block>, id: String): IndentResult {
        val target = find(blocks, id) ?: return IndentResult.Error("Block not found")
        var errorMsg: String? = null

        fun process(list: List<Block>): List<Block> {
            val idx = list.indexOfFirst { it.id == id }
            if (idx != -1) {
                if (idx == 0) {
                    errorMsg = "Cannot indent: no previous sibling"
                    return list
                }
                val prev = list[idx - 1]
                if (prev !is Heading) {
                    errorMsg = "Cannot indent: previous item is not a heading"
                    return list
                }
                val updatedPrev = prev.copy(collapsed = false, children = prev.children + target)
                val mutable = list.toMutableList()
                mutable[idx - 1] = updatedPrev
                mutable.removeAt(idx)
                return mutable
            }
            return list.map { b ->
                if (b is Heading) b.copy(children = process(b.children)) else b
            }
        }

        val updated = process(blocks)
        return if (errorMsg != null) IndentResult.Error(errorMsg!!)
        else IndentResult.Success(updated)
    }

    fun outdent(blocks: List<Block>, id: String): List<Block> {
        val target = find(blocks, id) ?: return blocks

        // If target is already at root level, cannot outdent
        if (blocks.any { it.id == id }) return blocks

        fun process(list: List<Block>): List<Block> {
            val idx = list.indexOfFirst { it is Heading && it.children.any { c -> c.id == id } }
            if (idx != -1) {
                val parent = list[idx] as Heading
                val updatedChildren = parent.children.filterNot { it.id == id }
                val updatedParent = parent.copy(children = updatedChildren)
                val mutable = list.toMutableList()
                mutable[idx] = updatedParent
                mutable.add(idx + 1, target)
                return mutable
            }
            return list.map { b ->
                if (b is Heading) b.copy(children = process(b.children)) else b
            }
        }

        return process(blocks)
    }

    fun moveUp(blocks: List<Block>, id: String): List<Block> {
        fun process(list: List<Block>): List<Block> {
            val idx = list.indexOfFirst { it.id == id }
            if (idx > 0) {
                val mutable = list.toMutableList()
                val item = mutable.removeAt(idx)
                mutable.add(idx - 1, item)
                return mutable
            }
            return list.map { b ->
                if (b is Heading) b.copy(children = process(b.children)) else b
            }
        }
        return process(blocks)
    }

    fun moveDown(blocks: List<Block>, id: String): List<Block> {
        fun process(list: List<Block>): List<Block> {
            val idx = list.indexOfFirst { it.id == id }
            if (idx != -1 && idx < list.lastIndex) {
                val mutable = list.toMutableList()
                val item = mutable.removeAt(idx)
                mutable.add(idx + 1, item)
                return mutable
            }
            return list.map { b ->
                if (b is Heading) b.copy(children = process(b.children)) else b
            }
        }
        return process(blocks)
    }

    fun move(blocks: List<Block>, id: String, targetId: String, position: DropPosition): MoveResult {
        if (id == targetId) return MoveResult.Success(blocks)
        if (isDescendant(blocks, parentId = id, targetId = targetId)) {
            return MoveResult.Error("Cannot move a block into its own descendants")
        }

        val itemToMove = find(blocks, id) ?: return MoveResult.Error("Source block not found")
        val target = find(blocks, targetId) ?: return MoveResult.Error("Target block not found")
        val withoutItem = delete(blocks, id)

        if (position == DropPosition.INTO) {
            if (target !is Heading) {
                return MoveResult.Error("Cannot drop INTO a non-heading block")
            }
            fun insertInto(list: List<Block>): List<Block> {
                return list.map { b ->
                    if (b.id == targetId && b is Heading) {
                        b.copy(collapsed = false, children = listOf(itemToMove) + b.children)
                    } else if (b is Heading) {
                        b.copy(children = insertInto(b.children))
                    } else {
                        b
                    }
                }
            }
            return MoveResult.Success(insertInto(withoutItem))
        }

        fun insertRelative(list: List<Block>): List<Block> {
            val idx = list.indexOfFirst { it.id == targetId }
            if (idx != -1) {
                val mutable = list.toMutableList()
                val insertIndex = if (position == DropPosition.BEFORE) idx else idx + 1
                mutable.add(insertIndex, itemToMove)
                return mutable
            }
            return list.map { b ->
                if (b is Heading) b.copy(children = insertRelative(b.children)) else b
            }
        }

        return MoveResult.Success(insertRelative(withoutItem))
    }

    fun resolveSelectionAfterCollapse(blocks: List<Block>, collapsedHeadingId: String, currentSelectedId: String?): String? {
        if (currentSelectedId != null && isDescendant(blocks, collapsedHeadingId, currentSelectedId)) {
            return collapsedHeadingId
        }
        return currentSelectedId
    }

    fun countDescendants(blocks: List<Block>): Int {
        var count = 0
        for (b in blocks) {
            count++
            if (b is Heading) {
                count += countDescendants(b.children)
            }
        }
        return count
    }

    fun flatten(blocks: List<Block>, depth: Int = 0, parentHeadingId: String? = null): List<FlatRow> {
        val result = mutableListOf<FlatRow>()
        blocks.forEachIndexed { index, block ->
            val isLast = index == blocks.lastIndex
            if (block is Heading) {
                val hiddenCount = if (block.collapsed) countDescendants(block.children) else 0
                result.add(
                    FlatRow(
                        block = block,
                        depth = depth,
                        parentHeadingId = parentHeadingId,
                        isLastSibling = isLast,
                        hiddenDescendantCount = hiddenCount,
                    )
                )
                if (!block.collapsed) {
                    result.addAll(flatten(block.children, depth + 1, block.id))
                }
            } else {
                result.add(
                    FlatRow(
                        block = block,
                        depth = depth,
                        parentHeadingId = parentHeadingId,
                        isLastSibling = isLast,
                    )
                )
            }
        }
        return result
    }

    fun exportToAiMarkdown(idea: Idea): String {
        val sb = StringBuilder()
        val title = idea.title.ifBlank { "Plan" }
        sb.appendLine("# $title")
        sb.appendLine()
        sb.appendLine("> Plan generated for AI Agent execution.")
        sb.appendLine()

        var totalTasks = 0
        var completedTasks = 0

        fun renderBlocks(blocks: List<Block>, depth: Int) {
            val headingPrefix = "#".repeat((depth + 2).coerceAtMost(6))
            for (block in blocks) {
                when (block) {
                    is Heading -> {
                        sb.appendLine("$headingPrefix ${block.text.ifBlank { "Section" }}")
                        sb.appendLine()
                        renderBlocks(block.children, depth + 1)
                    }
                    is TextBlock -> {
                        if (block.text.isNotBlank()) {
                            sb.appendLine(block.text)
                            sb.appendLine()
                        }
                    }
                    is ChecklistBlock -> {
                        for (item in block.items) {
                            totalTasks++
                            if (item.done) completedTasks++
                            val check = if (item.done) "x" else " "
                            sb.appendLine("- [$check] ${item.text.ifBlank { "Task" }}")
                        }
                        sb.appendLine()
                    }
                    is LinkBlock -> {
                        sb.appendLine("- Reference: [${block.title.ifBlank { block.url }}](${block.url})")
                        sb.appendLine()
                    }
                }
            }
        }

        renderBlocks(idea.blocks, 0)

        if (totalTasks > 0) {
            sb.appendLine("---")
            sb.appendLine("### Plan Summary")
            sb.appendLine("- Total Tasks: $totalTasks")
            sb.appendLine("- Completed: $completedTasks")
            sb.appendLine("- Pending: ${totalTasks - completedTasks}")
        }

        return sb.toString().trimEnd() + "\n"
    }
}
