package com.lukeneedham.bikemode.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessageDto(
    val role: String? = null,
    val content: String? = null,
)
