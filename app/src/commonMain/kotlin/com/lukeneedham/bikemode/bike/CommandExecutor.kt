package com.lukeneedham.bikemode.bike

import com.lukeneedham.bikemode.llm.LlmAnswer
import com.lukeneedham.bikemode.llm.LlmClient
import kotlinx.coroutines.delay

/** Carries out a [VoiceCommand] other than the Signal voice message. The caller holds audio focus while it runs. */
class CommandExecutor(
    private val music: MusicController,
    private val navigation: NavigationLauncher,
    private val foreground: BikeModeForeground,
    private val llm: LlmClient,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val contacts: ContactResolver,
) {

    suspend fun execute(command: VoiceCommand) {
        when (command) {
            VoiceCommand.PauseMusic -> {
                // Pause while the focus is still ours, so that the player does not start again when we let go of it
                music.pause()
                delay(focusSettleMs)
                focus.abandon()
            }

            VoiceCommand.ResumeMusic -> {
                focus.abandon()
                delay(focusSettleMs)
                music.resume()
            }

            is VoiceCommand.PlaySong -> {
                focus.abandon()
                delay(focusSettleMs)
                if (!music.playFromSearch(command.query)) {
                    focus.requestTransient()
                    speaker.say(Phrase.NoMusicPlayer)
                }
            }

            is VoiceCommand.Navigate -> navigate(command.destination)
            is VoiceCommand.LlmFallback -> answer(command.transcript)
            is VoiceCommand.SendSignalVoice -> Unit // The controller records the message itself
        }
    }

    private suspend fun navigate(spoken: String) {
        val destination = contacts.destination(spoken)
        speaker.say(Phrase.Navigating, spoken)
        focus.abandon()
        if (navigation.navigate(destination)) {
            // Maps keeps guiding by voice from the background: the black screen comes back in front of it
            delay(mapsStartMs)
            foreground.bringToFront()
        } else {
            focus.requestTransient()
            speaker.say(Phrase.NavigationFailed)
        }
    }

    private suspend fun answer(transcript: String) {
        when (val answer = llm.ask(transcript)) {
            is LlmAnswer.Reply -> speaker.speakText(answer.text)
            LlmAnswer.NotConfigured -> speaker.say(Phrase.LlmNotConfigured)
            LlmAnswer.Failed -> speaker.say(Phrase.LlmFailed)
        }
    }

    private companion object {
        const val focusSettleMs = 300L
        const val mapsStartMs = 4000L
    }
}
