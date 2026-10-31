package com.example.sozo.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * An idea/branch that belongs to a topic.
 * Users add these from the detail screen to branch out their thinking.
 */
@Entity(
    tableName = "ideas",
    foreignKeys = [
        ForeignKey(
            entity = PostEntity::class,
            parentColumns = ["id"],
            childColumns = ["postId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("postId"), Index("parentId")],
)
data class IdeaEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val parentId: String? = null,
    val content: String,
    val createdAt: Long,
    val position: Int,
)
