package com.lukeneedham.bikemode.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatResponseDto(
    val choices: List<ChatChoiceDto>? = null,
)
