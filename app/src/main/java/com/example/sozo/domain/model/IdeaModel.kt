package com.example.sozo.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Idea(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val blocks: List<Block> = emptyList(),
)

@Serializable
sealed interface Block {
    val id: String
}

@Serializable
@SerialName("heading")
data class Heading(
    override val id: String = UUID.randomUUID().toString(),
    val text: String,
    val collapsed: Boolean = false,
    val children: List<Block> = emptyList(),
) : Block

@Serializable
@SerialName("text")
data class TextBlock(
    override val id: String = UUID.randomUUID().toString(),
    val text: String,
) : Block

@Serializable
@SerialName("checklist")
data class ChecklistBlock(
    override val id: String = UUID.randomUUID().toString(),
    val items: List<CheckItem> = emptyList(),
) : Block

@Serializable
data class CheckItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false,
)

@Serializable
@SerialName("link")
data class LinkBlock(
    override val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
) : Block
