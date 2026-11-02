package com.example.sozo.data.repo

import android.content.Context
import android.net.Uri
import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.data.db.PostDao
import com.example.sozo.data.db.PostEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.io.IOException
import java.util.UUID

class PostRepository(context: Context, private val dao: PostDao) {
    private val markdownStore = MarkdownStore(context)

    suspend fun syncMarkdownFiles() {
        withContext(Dispatchers.IO) {
            dao.getAllPosts().first().forEach { post ->
                markdownStore.write(post, dao.getIdeasForPost(post.id).first())
            }
        }
    }

    fun storageLocationLabel(): String = markdownStore.selectedLocationLabel()

    suspend fun markdownForExport(postId: String): String? {
        val post = dao.getPostById(postId) ?: return null
        return markdownStore.markdown(post, dao.getIdeasForPost(postId).first())
    }

    suspend fun setStorageLocation(uri: Uri): Boolean {
        return try {
            markdownStore.setStorageUri(uri)
            importMarkdownFiles()
            syncMarkdownFiles()
            true
        } catch (_: SecurityException) {
            markdownStore.clearStorageUri()
            false
        } catch (_: IOException) {
            markdownStore.clearStorageUri()
            false
        } catch (_: IllegalArgumentException) {
            markdownStore.clearStorageUri()
            false
        } catch (_: IllegalStateException) {
            markdownStore.clearStorageUri()
            false
        } catch (_: UnsupportedOperationException) {
            markdownStore.clearStorageUri()
            false
        }
    }

    private suspend fun importMarkdownFiles() {
        withContext(Dispatchers.IO) {
            markdownStore.readAll().forEach { (fileId, content) ->
                val lines = content.lines()
                val title = lines.firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()
                    ?: return@forEach
                val description = lines
                    .dropWhile { !it.startsWith("# ") }
                    .drop(1)
                    .takeWhile { !it.startsWith("## ") }
                    .joinToString("\n")
                    .trim()
                val now = System.currentTimeMillis()
                val postId = fileId.ifBlank { java.util.UUID.randomUUID().toString() }
                val post = PostEntity(postId, title, description, now, now)
                dao.insertPost(post)
                dao.deleteIdeasForPost(postId)

                var position = 0
                var parentId: String? = null
                lines.dropWhile { !it.startsWith("## ") }.forEach { line ->
                    when {
                        line.startsWith("## ") -> {
                            val idea = IdeaEntity(
                                id = java.util.UUID.randomUUID().toString(),
                                postId = postId,
                                parentId = null,
                                content = line.removePrefix("## ").trim(),
                                createdAt = now,
                                position = position++,
                            )
                            dao.insertIdea(idea)
                            parentId = idea.id
                        }
                        line.startsWith("### ") && parentId != null -> {
                            dao.insertIdea(
                                IdeaEntity(
                                    id = java.util.UUID.randomUUID().toString(),
                                    postId = postId,
                                    parentId = parentId,
                                    content = line.removePrefix("### ").trim(),
                                    createdAt = now,
                                    position = position++,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
    // ── Posts ────────────────────────────────────────────────────────────

    fun getAllPosts(): Flow<List<PostEntity>> = dao.getAllPosts()

    fun searchPosts(query: String): Flow<List<PostEntity>> {
        val escaped = query
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
        return dao.searchPosts(escaped)
    }

    suspend fun getPostById(id: String): PostEntity? = dao.getPostById(id)

    suspend fun getIdea(id: String): com.example.sozo.domain.model.Idea? {
        val post = dao.getPostById(id) ?: return null
        var blocks = com.example.sozo.domain.model.IdeaSerializer.decodeBlocks(post.blocksJson)
        if (blocks.any { it.id.startsWith("h_lvl") || it.id == "h_sys2" }) {
            blocks = emptyList()
            dao.updatePost(post.copy(blocksJson = "[]"))
        }
        return com.example.sozo.domain.model.Idea(
            id = post.id,
            title = post.title,
            updatedAt = post.updatedAt,
            blocks = blocks
        )
    }

    suspend fun saveIdea(idea: com.example.sozo.domain.model.Idea) {
        val post = dao.getPostById(idea.id) ?: return
        val updated = post.copy(
            title = idea.title,
            blocksJson = com.example.sozo.domain.model.IdeaSerializer.encodeBlocks(idea.blocks),
            updatedAt = idea.updatedAt
        )
        dao.updatePost(updated)
    }

    suspend fun createPost(title: String, description: String): PostEntity {
        val now = System.currentTimeMillis()
        val post = PostEntity(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            createdAt = now,
            updatedAt = now,
        )
        dao.insertPost(post)
        return post
    }

    suspend fun updatePost(post: PostEntity) {
        val updated = post.copy(updatedAt = System.currentTimeMillis())
        dao.updatePost(updated)
    }

    suspend fun deletePost(post: PostEntity) {
        dao.deleteIdeasForPost(post.id)
        dao.deletePost(post)
    }

    suspend fun deleteAllPosts() {
        dao.deleteAllIdeas()
        dao.deleteAllPosts()
    }

    fun getPostCount(): Flow<Int> = dao.getPostCount()

    // ── Ideas ───────────────────────────────────────────────────────────

    fun getIdeasForPost(postId: String): Flow<List<IdeaEntity>> =
        dao.getIdeasForPost(postId)

    fun getIdeaCountForPost(postId: String): Flow<Int> =
        dao.getIdeaCountForPost(postId)

    fun getTotalIdeaCount(): Flow<Int> = dao.getTotalIdeaCount()

    suspend fun addIdea(postId: String, content: String, parentId: String? = null): IdeaEntity {
        val position = dao.getMaxPosition(postId) + 1
        val idea = IdeaEntity(
            id = UUID.randomUUID().toString(),
            postId = postId,
            parentId = parentId,
            content = content,
            createdAt = System.currentTimeMillis(),
            position = position,
        )
        dao.insertIdea(idea)
        // Touch the parent post's updatedAt so it floats to the top
        dao.getPostById(postId)?.let { post ->
            val updated = post.copy(updatedAt = System.currentTimeMillis())
            dao.updatePost(updated)
        }
        return idea
    }

    suspend fun deleteIdea(idea: IdeaEntity) {
        if (idea.parentId == null) {
            dao.deleteSubheadings(idea.id)
        }
        dao.deleteIdea(idea)
    }

    suspend fun updateIdea(idea: IdeaEntity) {
        dao.updateIdea(idea)
    }

    suspend fun reorderIdeas(ideas: List<IdeaEntity>) {
        if (ideas.isEmpty()) return
        val sortedPositions = ideas.map { it.position }.sorted()
        dao.updateIdeas(ideas.mapIndexed { index, idea -> idea.copy(position = sortedPositions[index]) })
    }
}
