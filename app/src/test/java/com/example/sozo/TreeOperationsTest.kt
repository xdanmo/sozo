package com.example.sozo

import com.example.sozo.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class TreeOperationsTest {

    private val sampleTree: List<Block> = listOf(
        Heading(
            id = "h1",
            text = "Architecture",
            children = listOf(
                Heading(
                    id = "h1_1",
                    text = "Frontend",
                    children = listOf(
                        TextBlock(id = "t1", text = "Jetpack Compose"),
                        ChecklistBlock(
                            id = "c1",
                            items = listOf(
                                CheckItem(id = "ci1", text = "State hoisting", done = true),
                                CheckItem(id = "ci2", text = "Lazy layout", done = false),
                            ),
                        ),
                    ),
                ),
                TextBlock(id = "t2", text = "Backend"),
            ),
        ),
        Heading(id = "h2", text = "Design System"),
    )

    @Test
    fun testFind() {
        val found = TreeOperations.find(sampleTree, "t1")
        assertNotNull(found)
        assertTrue(found is TextBlock)
        assertEquals("Jetpack Compose", (found as TextBlock).text)

        assertNull(TreeOperations.find(sampleTree, "nonexistent"))
    }

    @Test
    fun testPathTo() {
        val path = TreeOperations.pathTo(sampleTree, "t1")
        assertEquals(listOf("h1", "h1_1", "t1"), path.map { it.id })

        val rootPath = TreeOperations.pathTo(sampleTree, "h1")
        assertEquals(listOf("h1"), rootPath.map { it.id })

        val missing = TreeOperations.pathTo(sampleTree, "missing")
        assertTrue(missing.isEmpty())
    }

    @Test
    fun testAddInsideRoot() {
        val newBlock = TextBlock(id = "t_new", text = "Brand new")
        val updated = TreeOperations.addInside(sampleTree, null, newBlock)
        assertEquals(3, updated.size)
        assertEquals("t_new", updated.last().id)
    }

    @Test
    fun testAddInsideHeading() {
        val newBlock = TextBlock(id = "t_new", text = "New child")
        val updated = TreeOperations.addInside(sampleTree, "h1_1", newBlock)
        val h1_1 = TreeOperations.find(updated, "h1_1") as Heading
        assertEquals(3, h1_1.children.size)
        assertEquals("t_new", h1_1.children.last().id)
    }

    @Test
    fun testIndentSuccess() {
        // In sampleTree, h2 is at index 1 of root, previous is h1 (which is a Heading).
        // Indenting h2 should make it the last child of h1.
        val result = TreeOperations.indent(sampleTree, "h2")
        assertTrue(result is IndentResult.Success)
        val updated = (result as IndentResult.Success).blocks
        assertEquals(1, updated.size)
        val h1 = updated[0] as Heading
        assertEquals("h2", h1.children.last().id)
    }

    @Test
    fun testIndentFailsWhenFirstChild() {
        val result = TreeOperations.indent(sampleTree, "h1")
        assertTrue(result is IndentResult.Error)
    }

    @Test
    fun testIndentFailsWhenPreviousSiblingNotHeading() {
        // Under h1_1: children are [t1, c1]. c1's previous sibling is t1 (TextBlock).
        val result = TreeOperations.indent(sampleTree, "c1")
        assertTrue(result is IndentResult.Error)
        assertEquals("Cannot indent: previous item is not a heading", (result as IndentResult.Error).message)
    }

    @Test
    fun testOutdent() {
        // Under h1: children are [h1_1, t2].
        // Outdenting t2 should make it a sibling of h1 at the root level, inserted immediately after h1.
        val updated = TreeOperations.outdent(sampleTree, "t2")
        assertEquals(3, updated.size)
        assertEquals("h1", updated[0].id)
        assertEquals("t2", updated[1].id)
        assertEquals("h2", updated[2].id)

        val h1 = updated[0] as Heading
        assertEquals(1, h1.children.size)
        assertEquals("h1_1", h1.children[0].id)
    }

    @Test
    fun testOutdentAtRootIsNoOp() {
        val updated = TreeOperations.outdent(sampleTree, "h1")
        assertEquals(sampleTree, updated)
    }

    @Test
    fun testMoveUpAndDown() {
        val movedDown = TreeOperations.moveDown(sampleTree, "h1")
        assertEquals(listOf("h2", "h1"), movedDown.map { it.id })

        val movedUp = TreeOperations.moveUp(movedDown, "h1")
        assertEquals(listOf("h1", "h2"), movedUp.map { it.id })
    }

    @Test
    fun testMoveIntoHeading() {
        // Move h2 INTO h1_1 as first child
        val result = TreeOperations.move(sampleTree, "h2", "h1_1", DropPosition.INTO)
        assertTrue(result is MoveResult.Success)
        val updated = (result as MoveResult.Success).blocks
        val h1_1 = TreeOperations.find(updated, "h1_1") as Heading
        assertEquals("h2", h1_1.children.first().id)
    }

    @Test
    fun testMoveRejectsOwnDescendants() {
        // Trying to move h1 INTO h1_1 (which is inside h1) must be rejected
        val result = TreeOperations.move(sampleTree, "h1", "h1_1", DropPosition.INTO)
        assertTrue(result is MoveResult.Error)
        assertEquals("Cannot move a block into its own descendants", (result as MoveResult.Error).message)
    }

    @Test
    fun testMoveToMissingTargetReturnsError() {
        val result = TreeOperations.move(sampleTree, "h2", "non_existent_target", DropPosition.AFTER)
        assertTrue(result is MoveResult.Error)
        assertEquals("Target block not found", (result as MoveResult.Error).message)
    }

    @Test
    fun testDelete() {
        val updated = TreeOperations.delete(sampleTree, "t1")
        assertNull(TreeOperations.find(updated, "t1"))
        val h1_1 = TreeOperations.find(updated, "h1_1") as Heading
        assertEquals(1, h1_1.children.size)
        assertEquals("c1", h1_1.children[0].id)
    }

    @Test
    fun testToggleCollapseAndFlatten() {
        // Initially not collapsed: flatten shows all nodes
        val flatInitial = TreeOperations.flatten(sampleTree)
        assertEquals(6, flatInitial.size)

        // Collapse h1
        val collapsed = TreeOperations.toggleCollapse(sampleTree, "h1")
        val flatCollapsed = TreeOperations.flatten(collapsed)
        // flatCollapsed only shows h1 and h2
        assertEquals(2, flatCollapsed.size)
        assertEquals("h1", flatCollapsed[0].block.id)
        assertEquals("h2", flatCollapsed[1].block.id)
        // h1 should indicate 4 hidden descendants (h1_1, t1, c1, t2)
        assertEquals(4, flatCollapsed[0].hiddenDescendantCount)
    }

    @Test
    fun testResolveSelectionAfterCollapse() {
        // If "t1" is selected and "h1" is collapsed, selection should move to "h1"
        val resolved = TreeOperations.resolveSelectionAfterCollapse(sampleTree, "h1", "t1")
        assertEquals("h1", resolved)

        // If "h2" is selected and "h1" is collapsed, selection should remain "h2"
        val unchanged = TreeOperations.resolveSelectionAfterCollapse(sampleTree, "h1", "h2")
        assertEquals("h2", unchanged)
    }

    @Test
    fun testUndoStack() {
        var current = sampleTree
        val undoStack = ArrayDeque<List<Block>>()

        // Step 1: add a block
        undoStack.addLast(current)
        val added = TreeOperations.addInside(current, null, TextBlock(id = "undo_test", text = "Added"))
        current = added
        assertEquals(3, current.size)

        // Step 2: delete a block
        undoStack.addLast(current)
        val deleted = TreeOperations.delete(current, "h2")
        current = deleted
        assertEquals(2, current.size)

        // Undo step 2
        val prev1 = undoStack.removeLast()
        current = prev1
        assertEquals(3, current.size)
        assertNotNull(TreeOperations.find(current, "h2"))

        // Undo step 1
        val prev2 = undoStack.removeLast()
        current = prev2
        assertEquals(sampleTree, current)
    }

    @Test
    fun testExportToAiMarkdown() {
        val idea = Idea(
            id = "test_export",
            title = "Agent Plan",
            blocks = listOf(
                Heading(
                    id = "h1",
                    text = "1. Intro",
                    children = listOf(
                        Heading(
                            id = "h1_1",
                            text = "1.1 Scope",
                            children = listOf(
                                ChecklistBlock(
                                    id = "c1",
                                    items = listOf(
                                        CheckItem(id = "ci1", text = "Done item", done = true),
                                        CheckItem(id = "ci2", text = "Pending item", done = false),
                                    ),
                                ),
                                LinkBlock(id = "l1", title = "Test Link", url = "https://example.com"),
                            ),
                        ),
                    ),
                ),
            ),
        )
        val md = TreeOperations.exportToAiMarkdown(idea)
        assertTrue(md.startsWith("# Agent Plan"))
        assertTrue(md.contains("## 1. Intro"))
        assertTrue(md.contains("### 1.1 Scope"))
        assertTrue(md.contains("- [x] Done item"))
        assertTrue(md.contains("- [ ] Pending item"))
        assertTrue(md.contains("Reference: [Test Link](https://example.com)"))
        assertTrue(md.contains("### Plan Summary"))
        assertTrue(md.contains("Total Tasks: 2"))
        assertTrue(md.contains("Completed: 1"))
        assertTrue(md.contains("Pending: 1"))
    }
}
