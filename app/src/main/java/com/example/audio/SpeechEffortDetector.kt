package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SpeechListenState(
    val isListening: Boolean = false,
    val rmsLevel: Float = 0f,
    val heardText: String = "",
    val detectedEffort: Boolean = false,
    val matchedTarget: Boolean = false,
    val engineAvailable: Boolean = true
)

/**
 * Offline-first speech recognizer wrapper designed specifically for toddlers.
 * Uses EXTRA_PREFER_OFFLINE=true and evaluates voice effort so young children
 * are rewarded for speaking even if pronunciation is imperfect or offline STT pack is absent.
 */
class SpeechEffortDetector(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null
    private var currentTarget: String = ""
    private var peakRmsSeen: Float = 0f
    private var onResultCallback: ((SpeechListenState) -> Unit)? = null

    private val _state = MutableStateFlow(
        SpeechListenState(engineAvailable = SpeechRecognizer.isRecognitionAvailable(context))
    )
    val state: StateFlow<SpeechListenState> = _state.asStateFlow()

    fun startListening(targetWord: String, onFinished: (SpeechListenState) -> Unit) {
        stopListening()
        currentTarget = targetWord.trim()
        peakRmsSeen = 0f
        onResultCallback = onFinished

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = SpeechListenState(isListening = false, engineAvailable = false)
            onFinished(_state.value)
            return
        }

        runCatching {
            val sr = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = SpeechListenState(isListening = true, engineAvailable = true)
                }

                override fun onBeginningOfSpeech() {
                    _state.value = _state.value.copy(isListening = true, detectedEffort = true)
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    if (normalized > peakRmsSeen) peakRmsSeen = normalized
                    val effort = peakRmsSeen > 0.25f || _state.value.detectedEffort
                    _state.value = _state.value.copy(
                        rmsLevel = normalized,
                        detectedEffort = effort
                    )
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(isListening = false)
                }

                override fun onError(error: Int) {
                    val finalState = _state.value.copy(
                        isListening = false,
                        detectedEffort = peakRmsSeen > 0.22f || _state.value.detectedEffort
                    )
                    _state.value = finalState
                    onResultCallback?.invoke(finalState)
                    onResultCallback = null
                }

                override fun onResults(results: Bundle?) {
                    val matches = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                    val best = matches.firstOrNull().orEmpty()
                    val matched = matches.any { candidate ->
                        candidate.contains(currentTarget, ignoreCase = true) ||
                            currentTarget.contains(candidate.trim(), ignoreCase = true)
                    }
                    val finalState = SpeechListenState(
                        isListening = false,
                        rmsLevel = 0f,
                        heardText = best,
                        detectedEffort = true,
                        matchedTarget = matched,
                        engineAvailable = true
                    )
                    _state.value = finalState
                    onResultCallback?.invoke(finalState)
                    onResultCallback = null
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _state.value = _state.value.copy(
                            heardText = partial,
                            detectedEffort = true
                        )
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            recognizer = sr
            sr.startListening(intent)
        }.onFailure {
            _state.value = SpeechListenState(isListening = false, engineAvailable = false)
            onFinished(_state.value)
        }
    }

    fun stopListening() {
        recognizer?.let { sr ->
            runCatching { sr.stopListening() }
            runCatching { sr.cancel() }
            runCatching { sr.destroy() }
        }
        recognizer = null
        _state.value = _state.value.copy(isListening = false, rmsLevel = 0f)
    }

    fun release() {
        stopListening()
    }
}
