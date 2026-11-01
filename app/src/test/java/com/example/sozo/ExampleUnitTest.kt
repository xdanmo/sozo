package com.example.sozo

import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.data.db.PostEntity
import com.example.sozo.data.repo.MarkdownStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun markdownFormatting_preservesHeadingAndSubheadingHierarchy() {
        val post = PostEntity(
            id = "p1",
            title = "Launch Checklist",
            description = "Items for release",
            createdAt = 1000L,
            updatedAt = 1000L,
        )
        val ideas = listOf(
            IdeaEntity("h1", "p1", null, "Design Review", 1000L, 0),
            IdeaEntity("s1", "p1", "h1", "Dark mode colors", 1000L, 1),
            IdeaEntity("s2", "p1", "h1", "Squircle cards", 1000L, 2),
            IdeaEntity("h2", "p1", null, "Backend Setup", 1000L, 3),
        )

        val markdown = MarkdownStore.formatMarkdown(post, ideas)

        assertTrue(markdown.contains("# Launch Checklist"))
        assertTrue(markdown.contains("Items for release"))
        assertTrue(markdown.contains("## Design Review"))
        assertTrue(markdown.contains("### Dark mode colors"))
        assertTrue(markdown.contains("### Squircle cards"))
        assertTrue(markdown.contains("## Backend Setup"))
    }

    @Test
    fun markdownFormatting_preservesOrphanedSubheadings() {
        val post = PostEntity(
            id = "p1",
            title = "Orphan Test",
            description = "",
            createdAt = 1000L,
            updatedAt = 1000L,
        )
        val ideas = listOf(
            IdeaEntity("s_orphan", "p1", "non_existent_parent", "Leftover plan", 1000L, 0),
        )

        val markdown = MarkdownStore.formatMarkdown(post, ideas)

        assertTrue(markdown.contains("# Orphan Test"))
        assertTrue(markdown.contains("## Leftover plan"))
    }

    @Test
    fun reordering_preservesPositionSlotsWithoutBallooning() {
        val original = listOf(
            IdeaEntity("s1", "p1", "h1", "First", 1000L, position = 2),
            IdeaEntity("s2", "p1", "h1", "Second", 1000L, position = 5),
            IdeaEntity("s3", "p1", "h1", "Third", 1000L, position = 9),
        )

        // User dragged "Third" to the top: [s3, s1, s2]
        val reordered = listOf(original[2], original[0], original[1])
        val sortedPositions = reordered.map { it.position }.sorted()
        val result = reordered.mapIndexed { index, idea -> idea.copy(position = sortedPositions[index]) }

        assertEquals(listOf(2, 5, 9), result.map { it.position })
        assertEquals("Third", result[0].content)
        assertEquals(2, result[0].position)
        assertEquals("First", result[1].content)
        assertEquals(5, result[1].position)
        assertEquals("Second", result[2].content)
        assertEquals(9, result[2].position)
    }
}
