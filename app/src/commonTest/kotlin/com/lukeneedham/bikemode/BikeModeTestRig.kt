package com.lukeneedham.bikemode

import com.lukeneedham.bikemode.bike.AudioFocus
import com.lukeneedham.bikemode.bike.BikeModeController
import com.lukeneedham.bikemode.bike.BikeModeForeground
import com.lukeneedham.bikemode.bike.BikeSettings
import com.lukeneedham.bikemode.bike.CommandExecutor
import com.lukeneedham.bikemode.bike.ConfirmationParser
import com.lukeneedham.bikemode.bike.ContactResolver
import com.lukeneedham.bikemode.bike.HeadsetMonitor
import com.lukeneedham.bikemode.bike.IntentParser
import com.lukeneedham.bikemode.bike.MessageRecorder
import com.lukeneedham.bikemode.bike.MusicController
import com.lukeneedham.bikemode.bike.NavigationLauncher
import com.lukeneedham.bikemode.bike.Phrase
import com.lukeneedham.bikemode.bike.RecordedMessage
import com.lukeneedham.bikemode.bike.SettingsRepository
import com.lukeneedham.bikemode.bike.SignalSender
import com.lukeneedham.bikemode.bike.Speaker
import com.lukeneedham.bikemode.bike.SpeechToText
import com.lukeneedham.bikemode.bike.VoiceMessageFlow
import com.lukeneedham.bikemode.bike.VoicePlayer
import com.lukeneedham.bikemode.llm.LlmAnswer
import com.lukeneedham.bikemode.llm.LlmClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope

/** A [BikeModeController] built on fakes that only record what they were asked. */
internal class BikeModeTestRig(scope: CoroutineScope, isHeadsetConnected: Boolean = true) {

    val speech = FakeSpeech()
    val speaker = FakeSpeaker()
    val focus = FakeFocus()
    val headset = FakeHeadset(isHeadsetConnected)
    val music = FakeMusic()
    val navigation = FakeNavigation()
    val settings = FakeSettings()

    val controller: BikeModeController

    init {
        val recorder = FakeRecorder()
        val player = FakePlayer()
        val signal = FakeSignal()
        val contacts = ContactResolver(settings)
        val executor = CommandExecutor(music, navigation, FakeForeground(), FakeLlm(), speaker, focus, contacts)
        controller = BikeModeController(
            speech = speech,
            recorder = recorder,
            speaker = speaker,
            player = player,
            signal = signal,
            focus = focus,
            headset = headset,
            intentParser = IntentParser(),
            confirmationParser = ConfirmationParser(),
            executor = executor,
            contacts = contacts,
            messages = VoiceMessageFlow(recorder, speaker, player, signal),
            scope = scope,
        )
    }

    class FakeSpeech : SpeechToText {
        var result = CompletableDeferred<String?>()
        var stopRequested = false
        override fun start() {
            result = CompletableDeferred()
        }

        override suspend fun awaitResult(): String? = result.await()
        override fun stopListening() {
            stopRequested = true
        }

        override fun cancel() {
            result.complete(null)
        }
    }

    class FakeSpeaker : Speaker {
        val said = mutableListOf<Phrase>()
        val texts = mutableListOf<String>()
        override suspend fun say(phrase: Phrase, vararg args: Any) {
            said += phrase
        }

        override suspend fun speakText(text: String) {
            texts += text
        }

        override fun stop() = Unit
    }

    class FakeFocus : AudioFocus {
        var isHeld = false
        override fun requestTransient() {
            isHeld = true
        }

        override fun abandon() {
            isHeld = false
        }
    }

    class FakeHeadset(private val connected: Boolean) : HeadsetMonitor {
        var onUnplugged: (() -> Unit)? = null
        override fun isConnected() = connected
        override fun start(onUnplugged: () -> Unit) {
            this.onUnplugged = onUnplugged
        }

        override fun stop() {
            onUnplugged = null
        }
    }

    class FakeMusic : MusicController {
        val calls = mutableListOf<String>()
        override fun pause() {
            calls += "pause"
        }

        override fun resume() {
            calls += "resume"
        }

        override suspend fun playFromSearch(query: String): Boolean {
            calls += "play $query"
            return true
        }
    }

    class FakeNavigation : NavigationLauncher {
        val destinations = mutableListOf<String>()
        override fun navigate(destination: String): Boolean {
            destinations += destination
            return true
        }
    }

    class FakeSettings(var value: BikeSettings = BikeSettings()) : SettingsRepository {
        override suspend fun load() = value
        override suspend fun save(settings: BikeSettings) {
            value = settings
        }
    }

    private class FakeRecorder : MessageRecorder {
        override fun start() = true
        override fun stop(): RecordedMessage? = null
        override fun cancel() = Unit
        override fun discard(message: RecordedMessage) = Unit
    }

    private class FakePlayer : VoicePlayer {
        override suspend fun play(filePath: String) = Unit
        override fun stop() = Unit
    }

    private class FakeSignal : SignalSender {
        override suspend fun send(contact: String, filePath: String) = true
        override fun cancel() = Unit
    }

    private class FakeForeground : BikeModeForeground {
        override fun bringToFront() = Unit
    }

    private class FakeLlm : LlmClient {
        override suspend fun ask(transcript: String): LlmAnswer = LlmAnswer.Reply("It is sunny.")
    }
}
