package com.example.sozo.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    // ── Posts ────────────────────────────────────────────────────────────

    @Query("SELECT * FROM posts ORDER BY updatedAt DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getPostById(id: String): PostEntity?

    @Query(
        """
        SELECT * FROM posts 
        WHERE title LIKE '%' || :query || '%' ESCAPE '\'
           OR description LIKE '%' || :query || '%' ESCAPE '\'
        ORDER BY updatedAt DESC
        """
    )
    fun searchPosts(query: String): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Update
    suspend fun updatePost(post: PostEntity)

    @Delete
    suspend fun deletePost(post: PostEntity)

    @Query("DELETE FROM posts")
    suspend fun deleteAllPosts()

    @Query("SELECT COUNT(*) FROM posts")
    fun getPostCount(): Flow<Int>

    // ── Ideas ───────────────────────────────────────────────────────────

    @Query("SELECT * FROM ideas WHERE postId = :postId ORDER BY position ASC")
    fun getIdeasForPost(postId: String): Flow<List<IdeaEntity>>

    @Query("SELECT COUNT(*) FROM ideas WHERE postId = :postId")
    fun getIdeaCountForPost(postId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM ideas")
    fun getTotalIdeaCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity)

    @Update
    suspend fun updateIdea(idea: IdeaEntity)

    @Update
    suspend fun updateIdeas(ideas: List<IdeaEntity>)

    @Delete
    suspend fun deleteIdea(idea: IdeaEntity)

    @Query("DELETE FROM ideas WHERE postId = :postId")
    suspend fun deleteIdeasForPost(postId: String)

    @Query("DELETE FROM ideas")
    suspend fun deleteAllIdeas()

    @Query("DELETE FROM ideas WHERE parentId = :parentId")
    suspend fun deleteSubheadings(parentId: String)

    @Query("SELECT COALESCE(MAX(position), -1) FROM ideas WHERE postId = :postId")
    suspend fun getMaxPosition(postId: String): Int
}
