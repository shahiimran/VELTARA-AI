package com.veltara.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Push-to-talk over the recognizer installed on the phone. Call only from the main thread. */
class VoiceController(
    private val context: Context,
    private val onChange: () -> Unit = {},
    private val onResult: (String) -> Unit,
) {
    var listening by mutableStateOf(false)
        private set
    var partial by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val available: Boolean get() = SpeechRecognizer.isRecognitionAvailable(context)
    private var recognizer: SpeechRecognizer? = null

    fun start(locale: String) {
        cancel()
        error = null
        partial = ""
        if (!available) {
            error = "এই ফোনে speech recognition service নেই। নিচে লিখে command দিন।"
            onChange()
            return
        }
        val session = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = session
        session.setRecognitionListener(object : RecognitionListener {
            // Callbacks of a cancelled session are ignored.
            private fun current() = recognizer === session

            override fun onResults(results: Bundle?) {
                if (!current()) return
                val text = results.firstText()
                release()
                if (text.isBlank()) {
                    error = "কিছু শোনা যায়নি"
                    onChange()
                } else {
                    onChange()
                    onResult(text)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (!current()) return
                partial = partialResults.firstText()
                onChange()
            }

            override fun onError(code: Int) {
                if (!current()) return
                release()
                error = describe(code)
                onChange()
            }

            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        listening = true
        onChange()
        session.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        )
    }

    /** Ends recording and waits for the transcript. */
    fun finish() {
        recognizer?.stopListening()
    }

    /** Ends recording and discards it. */
    fun cancel() {
        recognizer?.cancel()
        release()
        partial = ""
        onChange()
    }

    private fun release() {
        val old = recognizer
        recognizer = null
        old?.destroy()
        listening = false
    }

    private fun Bundle?.firstText(): String =
        this?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

    private fun describe(code: Int) = when (code) {
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission নেই"
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Recognition-এর জন্য network দরকার"
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "কথা বোঝা যায়নি, আবার বলুন"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer ব্যস্ত, একটু পরে চেষ্টা করুন"
        12, 13 -> "বাছাই করা ভাষা এই recognizer-এ নেই (Settings থেকে বদলান)"
        else -> "Speech recognition error ($code)"
    }
}
