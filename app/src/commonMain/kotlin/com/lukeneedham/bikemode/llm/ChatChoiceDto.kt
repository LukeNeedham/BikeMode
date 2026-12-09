package com.lukeneedham.bikemode.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatChoiceDto(
    val message: ChatMessageDto? = null,
)
