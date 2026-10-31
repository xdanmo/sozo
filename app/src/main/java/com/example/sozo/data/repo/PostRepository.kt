package com.example.sozo.data.repo

import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.data.db.PostDao
import com.example.sozo.data.db.PostEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PostRepository(private val dao: PostDao) {

    // ── Posts ────────────────────────────────────────────────────────────

    fun getAllPosts(): Flow<List<PostEntity>> = dao.getAllPosts()

    fun searchPosts(query: String): Flow<List<PostEntity>> = dao.searchPosts(query)

    suspend fun getPostById(id: String): PostEntity? = dao.getPostById(id)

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
        dao.updatePost(post.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deletePost(post: PostEntity) = dao.deletePost(post)

    suspend fun deleteAllPosts() = dao.deleteAllPosts()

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
            dao.updatePost(post.copy(updatedAt = System.currentTimeMillis()))
        }
        return idea
    }

    suspend fun deleteIdea(idea: IdeaEntity) {
        if (idea.parentId == null) {
            dao.deleteSubheadings(idea.id)
        }
        dao.deleteIdea(idea)
    }

    suspend fun updateIdea(idea: IdeaEntity) = dao.updateIdea(idea)
}
