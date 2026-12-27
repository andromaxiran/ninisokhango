package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.SoundEffectType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

data class AudioStatus(
    val ttsReady: Boolean = false,
    val persianVoiceAvailable: Boolean = false,
    val isRecording: Boolean = false,
    val recordingTargetId: String? = null,
    val isPlayingCustom: Boolean = false
)

/**
 * Unified offline audio manager handling:
 * 1) Persian TTS narration tuned warm for toddlers
 * 2) Parent-recorded custom audio override (local private storage only)
 * 3) Parent-consented child echo recording & playback (local temp file only)
 * 4) Synthesized joyful SFX
 */
class AudioEngine(private val context: Context) {

    private val synthesizer = SoundSynthesizer()
    private val bgMusic = BackgroundMusicPlayer()
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var mediaRecorder: MediaRecorder? = null

    private var volumePercent: Int = 90
    private var isMuted: Boolean = false
    private var bgMusicEnabled: Boolean = true
    private var temporarilyPausedForUi: Boolean = false

    private val _status = MutableStateFlow(AudioStatus())
    val status: StateFlow<AudioStatus> = _status.asStateFlow()

    private val parentAudioDir: File by lazy {
        File(context.filesDir, "parent_audio").apply { mkdirs() }
    }

    private val childEchoFile: File by lazy {
        val dir = File(context.filesDir, "child_echo").apply { mkdirs() }
        File(dir, "latest_echo.m4a")
    }

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { initStatus ->
                if (initStatus == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val faLocale = Locale.forLanguageTag("fa-IR")
                    val faResult = engine.setLanguage(faLocale)
                    val hasPersian = faResult != TextToSpeech.LANG_MISSING_DATA &&
                        faResult != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!hasPersian) {
                        val faShort = Locale.forLanguageTag("fa")
                        val shortResult = engine.setLanguage(faShort)
                        val shortOk = shortResult != TextToSpeech.LANG_MISSING_DATA &&
                            shortResult != TextToSpeech.LANG_NOT_SUPPORTED
                        engine.setSpeechRate(0.88f)
                        engine.setPitch(1.12f)
                        _status.value = _status.value.copy(
                            ttsReady = true,
                            persianVoiceAvailable = shortOk
                        )
                    } else {
                        engine.setSpeechRate(0.88f)
                        engine.setPitch(1.12f)
                        _status.value = _status.value.copy(
                            ttsReady = true,
                            persianVoiceAvailable = true
                        )
                    }
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            bgMusic.setDucked(true)
                        }

                        override fun onDone(utteranceId: String?) {
                            bgMusic.setDucked(false)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            bgMusic.setDucked(false)
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            bgMusic.setDucked(false)
                        }
                    })
                }
            }
        }
    }

    fun updateVolume(volumePercent: Int, isMuted: Boolean, bgMusicEnabled: Boolean = this.bgMusicEnabled) {
        this.volumePercent = volumePercent.coerceIn(0, 100)
        this.isMuted = isMuted
        this.bgMusicEnabled = bgMusicEnabled
        bgMusic.updateSettings(enabled = bgMusicEnabled, muted = isMuted, volumePercent = this.volumePercent)
        if (isMuted) {
            stopAllPlayback()
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        bgMusic.setAppForeground(inForeground)
    }

    fun setMusicPausedForOverlay(paused: Boolean) {
        temporarilyPausedForUi = paused
        val shouldPause = paused || _status.value.isRecording
        bgMusic.setTemporarilyPaused(shouldPause)
    }

    private fun volumeFloat(): Float = if (isMuted) 0f else (volumePercent / 100f).coerceIn(0f, 1f)

    fun playSfx(type: SoundEffectType) {
        synthesizer.play(type, volumeFloat(), isMuted)
    }

    fun speak(text: String, flushQueue: Boolean = true) {
        if (isMuted || volumePercent <= 0 || text.isBlank()) return
        stopCustomPlayer()
        val engine = tts
        if (engine != null && _status.value.ttsReady) {
            bgMusic.setDucked(true)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volumeFloat())
            }
            val mode = if (flushQueue) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            runCatching {
                engine.speak(text, mode, params, "nini_${System.currentTimeMillis()}")
            }
        }
    }

    /**
     * Plays parent's custom recorded voice if present; otherwise falls back to Persian TTS.
     */
    fun playWordOrFallback(
        parentAudioPath: String?,
        fallbackSpeechText: String,
        soundEffect: SoundEffectType? = null
    ) {
        if (isMuted || volumePercent <= 0) return
        if (soundEffect != null) {
            playSfx(soundEffect)
        }
        val file = parentAudioPath?.let { File(it) }
        if (file != null && file.exists() && file.length() > 100L) {
            playAudioFile(file)
        } else {
            speak(fallbackSpeechText, flushQueue = true)
        }
    }

    fun playAudioFile(file: File, onComplete: () -> Unit = {}) {
        if (isMuted || volumePercent <= 0 || !file.exists()) {
            onComplete()
            return
        }
        stopAllPlayback()
        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setVolume(volumeFloat(), volumeFloat())
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (mediaPlayer === mp) mediaPlayer = null
                    _status.value = _status.value.copy(isPlayingCustom = false)
                    bgMusic.setDucked(false)
                    onComplete()
                }
                setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (mediaPlayer === mp) mediaPlayer = null
                    _status.value = _status.value.copy(isPlayingCustom = false)
                    bgMusic.setDucked(false)
                    onComplete()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            bgMusic.setDucked(true)
            _status.value = _status.value.copy(isPlayingCustom = true)
        }.onFailure {
            _status.value = _status.value.copy(isPlayingCustom = false)
            bgMusic.setDucked(false)
            onComplete()
        }
    }

    fun startParentRecording(wordId: String): String? {
        stopAllPlayback()
        stopRecording()
        val outputFile = File(parentAudioDir, "parent_${wordId}.m4a")
        return startRecordingTo(outputFile, targetId = wordId)
    }

    fun startChildEchoRecording(): Boolean {
        stopAllPlayback()
        stopRecording()
        if (childEchoFile.exists()) {
            runCatching { childEchoFile.delete() }
        }
        return startRecordingTo(childEchoFile, targetId = "child_echo") != null
    }

    fun hasChildEchoRecording(): Boolean = childEchoFile.exists() && childEchoFile.length() > 250L

    fun playChildEchoRecording(onComplete: () -> Unit = {}) {
        if (hasChildEchoRecording()) {
            playAudioFile(childEchoFile, onComplete)
        } else {
            onComplete()
        }
    }

    fun clearChildEchoRecording() {
        runCatching { if (childEchoFile.exists()) childEchoFile.delete() }
    }

    private fun startRecordingTo(file: File, targetId: String): String? {
        return runCatching {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            bgMusic.setTemporarilyPaused(true)
            _status.value = _status.value.copy(isRecording = true, recordingTargetId = targetId)
            file.absolutePath
        }.getOrNull()
    }

    fun getCurrentRecordingAmplitude(): Float {
        return runCatching {
            val amp = mediaRecorder?.maxAmplitude ?: 0
            (amp / 12000f).coerceIn(0f, 1f)
        }.getOrDefault(0f)
    }

    fun stopRecording(): String? {
        val currentTarget = _status.value.recordingTargetId
        val recorder = mediaRecorder ?: return null
        mediaRecorder = null
        val path = when (currentTarget) {
            "child_echo" -> childEchoFile.absolutePath
            null -> null
            else -> File(parentAudioDir, "parent_${currentTarget}.m4a").absolutePath
        }
        runCatching {
            recorder.stop()
        }
        runCatching {
            recorder.release()
        }
        _status.value = _status.value.copy(isRecording = false, recordingTargetId = null)
        bgMusic.setTemporarilyPaused(temporarilyPausedForUi)
        return path?.takeIf { File(it).exists() && File(it).length() > 150L }
    }

    fun stopAllPlayback() {
        runCatching { tts?.stop() }
        stopCustomPlayer()
        bgMusic.setDucked(false)
    }

    private fun stopCustomPlayer() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        _status.value = _status.value.copy(isPlayingCustom = false)
        bgMusic.setDucked(false)
    }

    fun release() {
        stopRecording()
        stopAllPlayback()
        bgMusic.release()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
