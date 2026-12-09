package com.lukeneedham.bikemode.bike

/** What a transcript asks for. */
sealed interface VoiceCommand {
    data object PauseMusic : VoiceCommand
    data object ResumeMusic : VoiceCommand
    data class PlaySong(val query: String) : VoiceCommand
    data class Navigate(val destination: String) : VoiceCommand
    data class SendSignalVoice(val contact: String) : VoiceCommand
    data class LlmFallback(val transcript: String) : VoiceCommand
}
