package com.lukeneedham.bikemode.platform

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.lukeneedham.bikemode.bike.SpeechToText
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CompletableDeferred

/** Speech recognition on the device when the phone offers it. Only used on the main thread. */
class AndroidSpeechToText(private val context: Context) : SpeechToText {

    private var recognizer: SpeechRecognizer? = null
    private var result = CompletableDeferred<String?>()
    private var partial: String? = null

    override fun start() {
        cancel()
        result = CompletableDeferred()
        partial = null
        val created = createRecognizer()
        if (created == null) {
            Logger.w("No speech recognizer on this phone", tag = "BikeMode")
            result.complete(null)
            return
        }
        recognizer = created
        created.setRecognitionListener(listener)
        created.startListening(recognizerIntent())
    }

    override suspend fun awaitResult(): String? = result.await()

    override fun stopListening() {
        recognizer?.stopListening()
    }

    override fun cancel() {
        recognizer?.cancel()
        finish(null)
    }

    private fun finish(text: String?) {
        recognizer?.destroy()
        recognizer = null
        result.complete(text)
    }

    private fun createRecognizer(): SpeechRecognizer? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && SpeechRecognizer.isOnDeviceRecognitionAvailable(context) ->
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context)

        SpeechRecognizer.isRecognitionAvailable(context) -> SpeechRecognizer.createSpeechRecognizer(context)
        else -> null
    }

    private fun recognizerIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        // Hints: the rider ends the recording with the button, so the recognizer should wait
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            partial = partialResults?.firstTranscript() ?: partial
        }

        override fun onResults(results: Bundle?) {
            finish(results?.firstTranscript() ?: partial)
        }

        override fun onError(error: Int) {
            Logger.w("Speech recognition error $error", tag = "BikeMode")
            finish(partial)
        }
    }

    private fun Bundle.firstTranscript(): String? =
        getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()

    private companion object {
        const val silenceMs = 30_000L
    }
}
