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

    fun createSampleBlocks(): List<Block> {
        return listOf(
            Heading(
                id = "h_lvl1",
                text = "Autonomous Agents Architecture",
                children = listOf(
                    Heading(
                        id = "h_lvl2",
                        text = "Perception & World Model",
                        children = listOf(
                            Heading(
                                id = "h_lvl3",
                                text = "Sensory Inputs",
                                children = listOf(
                                    Heading(
                                        id = "h_lvl4",
                                        text = "Multimodal Streams",
                                        children = listOf(
                                            Heading(
                                                id = "h_lvl5",
                                                text = "Real-time Video & Audio",
                                                children = listOf(
                                                    TextBlock(
                                                        id = "txt_deep",
                                                        text = "Processes 30fps frames with low-latency visual encoder.",
                                                    ),
                                                    ChecklistBlock(
                                                        id = "chk_stream",
                                                        items = listOf(
                                                            CheckItem(id = "ci_1", text = "Spatial grounding", done = true),
                                                            CheckItem(id = "ci_2", text = "Temporal consistency", done = false),
                                                            CheckItem(id = "ci_3", text = "Motion vector alignment", done = false),
                                                        ),
                                                    ),
                                                    LinkBlock(
                                                        id = "lnk_doc",
                                                        title = "Vision-Language Grounding Paper",
                                                        url = "https://arxiv.org/abs/2304.08485",
                                                    ),
                                                ),
                                            ),
                                            TextBlock(
                                                id = "txt_audio",
                                                text = "Binaural audio cues for acoustic localization.",
                                            ),
                                        ),
                                    ),
                                    TextBlock(
                                        id = "txt_text",
                                        text = "Natural language context and tool responses.",
                                    ),
                                ),
                            ),
                            TextBlock(
                                id = "txt_world",
                                text = "Latent spatial representation updated on every step.",
                            ),
                        ),
                    ),
                    Heading(
                        id = "h_lvl2_exec",
                        text = "Execution Engine",
                        children = listOf(
                            ChecklistBlock(
                                id = "chk_engine",
                                items = listOf(
                                    CheckItem(id = "ci_e1", text = "Deterministic tool validation", done = true),
                                    CheckItem(id = "ci_e2", text = "Sandbox isolation", done = true),
                                    CheckItem(id = "ci_e3", text = "Dynamic backtracking", done = false),
                                ),
                            ),
                            LinkBlock(
                                id = "lnk_engine",
                                title = "Actor-Critic Tool Architecture",
                                url = "https://github.com/google-deepmind",
                            ),
                        ),
                    ),
                ),
            ),
            Heading(
                id = "h_sys2",
                text = "Verification & Self-Critique",
                children = listOf(
                    TextBlock(
                        id = "txt_critique",
                        text = "Evaluates draft outputs against grounded facts before final emission.",
                    ),
                ),
            ),
        )
    }
}
