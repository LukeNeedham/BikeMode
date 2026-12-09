package com.lukeneedham.bikemode.bike

import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The state machine of Bike Mode. The headset button calls [onTrigger]; unplugging the headset (or the exit gesture) calls [exit]. It only
 * steps the parts in order: listening is [SpeechToText], commands are [CommandExecutor], voice messages are [VoiceMessageFlow].
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class BikeModeController(
    private val speech: SpeechToText,
    private val recorder: MessageRecorder,
    private val speaker: Speaker,
    private val player: VoicePlayer,
    private val signal: SignalSender,
    private val focus: AudioFocus,
    private val headset: HeadsetMonitor,
    private val intentParser: IntentParser,
    private val confirmationParser: ConfirmationParser,
    private val executor: CommandExecutor,
    private val contacts: ContactResolver,
    private val messages: VoiceMessageFlow,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(BikeModeState.Inactive)
    val state: StateFlow<BikeModeState> = _state.asStateFlow()

    private var kind = RecordingKind.Command
    private var job: Job? = null

    /** Starts Bike Mode. False, and nothing happens, when no wired headset is plugged in. */
    fun enter(): Boolean {
        if (_state.value != BikeModeState.Inactive) return true
        if (!headset.isConnected()) return false
        headset.start(::exit)
        _state.value = BikeModeState.IdleMusic
        return true
    }

    /** The headset button: starts recording, ends it, or cuts short what is being said. */
    fun onTrigger() {
        when (_state.value) {
            BikeModeState.IdleMusic -> startRecording(if (messages.hasPending) RecordingKind.Confirmation else RecordingKind.Command)
            BikeModeState.Recording -> stopRecording()
            BikeModeState.ExecutingAction -> interrupt()
            BikeModeState.Processing, BikeModeState.Inactive -> Unit
        }
    }

    /** Ends Bike Mode from any state. Safe to call again. */
    fun exit() {
        if (_state.value == BikeModeState.Inactive) return
        _state.value = BikeModeState.Inactive
        job?.cancel()
        job = null
        speech.cancel()
        recorder.cancel()
        speaker.stop()
        player.stop()
        signal.cancel()
        messages.discard()
        focus.abandon()
        headset.stop()
    }

    /** False when the voice message could not be recorded; the state is then [BikeModeState.ExecutingAction] again, for the caller to say so. */
    private fun startRecording(newKind: RecordingKind): Boolean {
        kind = newKind
        focus.requestTransient()
        _state.value = BikeModeState.Recording
        if (newKind == RecordingKind.VoiceMessage) {
            if (recorder.start()) return true
            _state.value = BikeModeState.ExecutingAction
            return false
        }
        speech.start()
        job = scope.launch { onTranscript(speech.awaitResult()) }
        return true
    }

    private suspend fun recordMessage() {
        if (!startRecording(RecordingKind.VoiceMessage)) speaker.say(Phrase.RecordFailed)
    }

    private fun stopRecording() {
        _state.value = BikeModeState.Processing
        if (kind == RecordingKind.VoiceMessage) {
            startJob { runAction { messages.finishRecording() } }
        } else {
            speech.stopListening()
        }
    }

    private fun interrupt() {
        job?.cancel()
        speaker.stop()
        player.stop()
        finish()
    }

    private suspend fun onTranscript(text: String?) {
        _state.value = BikeModeState.Processing
        if (text.isNullOrBlank()) {
            runAction { speaker.say(Phrase.NotUnderstood) }
            return
        }
        Logger.d("Heard: $text", tag = "BikeMode")
        if (kind == RecordingKind.Confirmation) {
            runAction { if (messages.handle(confirmationParser.parse(text))) recordMessage() }
        } else {
            val command = intentParser.parse(text)
            Logger.d("Command: $command", tag = "BikeMode")
            runAction {
                if (command is VoiceCommand.SendSignalVoice) {
                    messages.begin(contacts.contactName(command.contact))
                    recordMessage()
                } else {
                    executor.execute(command)
                }
            }
        }
    }

    private fun startJob(block: suspend () -> Unit) {
        job?.cancel()
        job = scope.launch { block() }
    }

    /** Runs [block] as the action of this turn, and goes back to idle after it unless it started a recording. */
    private suspend fun runAction(block: suspend () -> Unit) {
        _state.value = BikeModeState.ExecutingAction
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Action failed", e, tag = "BikeMode")
        }
        finish()
    }

    private fun finish() {
        val current = _state.value
        if (current == BikeModeState.ExecutingAction || current == BikeModeState.Processing) {
            focus.abandon()
            _state.value = BikeModeState.IdleMusic
        }
    }
}
