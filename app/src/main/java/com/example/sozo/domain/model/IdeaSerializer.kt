package com.example.sozo.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object IdeaSerializer {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun encodeBlocks(blocks: List<Block>): String {
        return json.encodeToString(blocks)
    }

    fun decodeBlocks(rawJson: String?): List<Block> {
        if (rawJson.isNullOrBlank() || rawJson == "[]") return emptyList()
        return runCatching {
            json.decodeFromString<List<Block>>(rawJson)
        }.getOrElse { emptyList() }
    }
}
