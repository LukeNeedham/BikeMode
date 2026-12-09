package com.lukeneedham.bikemode.llm

sealed interface LlmAnswer {
    data class Reply(val text: String) : LlmAnswer
    data object NotConfigured : LlmAnswer
    data object Failed : LlmAnswer
}
