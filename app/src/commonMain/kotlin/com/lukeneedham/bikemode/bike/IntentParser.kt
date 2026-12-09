package com.lukeneedham.bikemode.bike

/** Turns a transcript into a [VoiceCommand] with fixed patterns: free, offline and predictable. Anything else is left to the language model. */
class IntentParser {

    fun parse(transcript: String): VoiceCommand {
        val text = normalize(transcript)

        if (pausePattern.matches(text)) return VoiceCommand.PauseMusic
        if (resumePattern.matches(text)) return VoiceCommand.ResumeMusic

        voiceMessagePattern.matchEntire(text)?.let { match ->
            return VoiceCommand.SendSignalVoice(match.groupValues[1])
        }
        navigatePattern.matchEntire(text)?.let { match ->
            return VoiceCommand.Navigate(match.groupValues[1])
        }
        playPattern.matchEntire(text)?.let { match ->
            val query = match.groupValues[1].replace(onSpotifySuffix, "").trim()
            if (query.isNotEmpty()) return VoiceCommand.PlaySong(query)
        }
        return VoiceCommand.LlmFallback(transcript.trim())
    }

    private fun normalize(transcript: String): String =
        transcript.lowercase().replace(punctuation, "").replace(spaces, " ").trim()

    private companion object {
        val punctuation = Regex("[.,!?]")
        val spaces = Regex("\\s+")
        val onSpotifySuffix = Regex(" on spotify$")
        val pausePattern = Regex("^(?:please )?(?:pause|stop)(?: the)?(?: music| song| playback)?$")
        val resumePattern = Regex("^(?:please )?(?:resume|unpause|continue|play)(?: the)?(?: music| song| playback)?$")
        val voiceMessagePattern =
            Regex("^(?:send|record)(?: a| an)?(?: signal)? voice (?:message|note)(?: to| for) (.+)$")
        val navigatePattern = Regex("^(?:navigate|take me|directions|route|cycle|go) to (.+)$")
        val playPattern = Regex("^play (.+)$")
    }
}
