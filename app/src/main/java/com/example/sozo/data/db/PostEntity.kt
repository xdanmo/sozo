package com.example.sozo.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A topic/post — the top-level container in the idea organizer.
 * Users create these with just a title and description.
 */
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val blocksJson: String = "[]",
)
