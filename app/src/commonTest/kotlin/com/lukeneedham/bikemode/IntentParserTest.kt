package com.lukeneedham.bikemode

import com.lukeneedham.bikemode.bike.ConfirmationAnswer
import com.lukeneedham.bikemode.bike.ConfirmationParser
import com.lukeneedham.bikemode.bike.IntentParser
import com.lukeneedham.bikemode.bike.VoiceCommand
import kotlin.test.Test
import kotlin.test.assertEquals

class IntentParserTest {

    private val parser = IntentParser()

    @Test
    fun pauseAndResume() {
        assertEquals(VoiceCommand.PauseMusic, parser.parse("Pause the music"))
        assertEquals(VoiceCommand.PauseMusic, parser.parse("stop music."))
        assertEquals(VoiceCommand.ResumeMusic, parser.parse("Resume music"))
        assertEquals(VoiceCommand.ResumeMusic, parser.parse("play"))
    }

    @Test
    fun playASong() {
        assertEquals(VoiceCommand.PlaySong("daft punk"), parser.parse("Play Daft Punk on Spotify"))
        assertEquals(VoiceCommand.PlaySong("one more time"), parser.parse("play one more time"))
    }

    @Test
    fun navigate() {
        assertEquals(VoiceCommand.Navigate("judith's house"), parser.parse("Navigate to Judith's house"))
        assertEquals(VoiceCommand.Navigate("the station"), parser.parse("take me to the station"))
    }

    @Test
    fun aSignalVoiceMessage() {
        assertEquals(VoiceCommand.SendSignalVoice("judith"), parser.parse("Send a voice message to Judith"))
        assertEquals(VoiceCommand.SendSignalVoice("judith"), parser.parse("send voice note to judith"))
    }

    @Test
    fun everythingElseGoesToTheLanguageModel() {
        assertEquals(VoiceCommand.LlmFallback("What is the capital of France?"), parser.parse("What is the capital of France?"))
    }

    @Test
    fun theAnswerToAVoiceMessage() {
        val confirmation = ConfirmationParser()
        assertEquals(ConfirmationAnswer.Hear, confirmation.parse("hear it"))
        assertEquals(ConfirmationAnswer.Send, confirmation.parse("send it"))
        assertEquals(ConfirmationAnswer.Rerecord, confirmation.parse("record it again"))
        assertEquals(ConfirmationAnswer.Cancel, confirmation.parse("cancel"))
        assertEquals(ConfirmationAnswer.Cancel, confirmation.parse("don't send it"))
        assertEquals(ConfirmationAnswer.Unknown, confirmation.parse("banana"))
    }
}
