package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.SoundEffectType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

data class AudioStatus(
    val ttsReady: Boolean = false,
    val persianVoiceAvailable: Boolean = false,
    val ttsEnginePackage: String = "",
    val systemMediaMuted: Boolean = false,
    val isRecording: Boolean = false,
    val recordingTargetId: String? = null,
    val isPlayingCustom: Boolean = false
)

/**
 * Unified offline audio manager handling:
 * 1) Persian TTS narration with automatic multi-engine & voice fallback discovery
 * 2) Cheerful ultra-lightweight synthesized marimba background music (auto-ducked)
 * 3) Parent-recorded custom audio override (local private storage only)
 * 4) Parent-consented child echo recording & playback (local temp file only)
 * 5) Synthesized joyful SFX
 */
class AudioEngine(private val context: Context) {

    private val synthesizer = SoundSynthesizer()
    private val bgMusic = BackgroundMusicPlayer()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var tts: TextToSpeech? = null
    private var triedEnginePackages = mutableSetOf<String>()
    private var pendingSpeechText: String? = null
    private var delayedSpeakRunnable: Runnable? = null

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
        initTts(preferredEnginePackage = null)
    }

    private fun isPersianLocale(locale: Locale?): Boolean {
        val lang = locale?.language?.lowercase(Locale.US) ?: return false
        return lang == "fa" || lang == "fas" || lang == "pes" || lang == "prs" || lang == "per"
    }

    private fun initTts(preferredEnginePackage: String?) {
        runCatching {
            tts?.shutdown()
        }
        tts = null

        val listener = TextToSpeech.OnInitListener { initStatus ->
            if (initStatus != TextToSpeech.SUCCESS) {
                tryNextEngineOrFinish()
                return@OnInitListener
            }

            val engine = tts ?: return@OnInitListener
            val enginePkg = engine.defaultEngine.orEmpty()
            if (preferredEnginePackage != null) {
                triedEnginePackages.add(preferredEnginePackage)
            } else if (enginePkg.isNotBlank()) {
                triedEnginePackages.add(enginePkg)
            }

            configureAudioAttributes(engine)
            val hasPersian = configurePersianVoice(engine)

            if (!hasPersian) {
                val nextEngine = findAlternativeEngine(engine)
                if (nextEngine != null) {
                    triedEnginePackages.add(nextEngine)
                    mainHandler.post { initTts(nextEngine) }
                    return@OnInitListener
                }
                // Bind device default working voice (e.g. en-US) so phonetic fallback speaks aloud
                bindFallbackVoice(engine)
            }

            engine.setSpeechRate(if (hasPersian) 0.90f else 0.84f)
            engine.setPitch(1.10f)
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

            _status.value = _status.value.copy(
                ttsReady = true,
                persianVoiceAvailable = hasPersian,
                ttsEnginePackage = preferredEnginePackage ?: enginePkg,
                systemMediaMuted = isSystemMediaVolumeZero()
            )

            // Speak anything queued while TTS was initializing
            val queued = pendingSpeechText
            pendingSpeechText = null
            if (!queued.isNullOrBlank()) {
                speak(queued, flushQueue = true)
            }
        }

        runCatching {
            tts = if (preferredEnginePackage != null) {
                TextToSpeech(context.applicationContext, listener, preferredEnginePackage)
            } else {
                TextToSpeech(context.applicationContext, listener)
            }
        }.onFailure {
            tryNextEngineOrFinish()
        }
    }

    private fun tryNextEngineOrFinish() {
        val candidate = runCatching {
            tts?.engines?.firstOrNull { !triedEnginePackages.contains(it.name) }?.name
        }.getOrNull()
        if (candidate != null) {
            triedEnginePackages.add(candidate)
            mainHandler.post { initTts(candidate) }
        } else {
            _status.value = _status.value.copy(
                ttsReady = false,
                persianVoiceAvailable = false,
                systemMediaMuted = isSystemMediaVolumeZero()
            )
        }
    }

    private fun findAlternativeEngine(engine: TextToSpeech): String? {
        return runCatching {
            val allEngines = engine.engines.map { it.name }
            // Prefer Google TTS first if available and not tried yet
            val googleTts = "com.google.android.tts"
            if (allEngines.contains(googleTts) && !triedEnginePackages.contains(googleTts)) {
                return@runCatching googleTts
            }
            allEngines.firstOrNull { !triedEnginePackages.contains(it) }
        }.getOrNull()
    }

    private fun configureAudioAttributes(engine: TextToSpeech) {
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
    }

    /**
     * Attempts to bind the best available Persian voice (offline preferred, then any fa/prs/pes voice).
     */
    private fun configurePersianVoice(engine: TextToSpeech): Boolean {
        val faLocale = Locale.forLanguageTag("fa-IR")
        val faResult = runCatching { engine.setLanguage(faLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        var available = faResult != TextToSpeech.LANG_MISSING_DATA &&
            faResult != TextToSpeech.LANG_NOT_SUPPORTED

        if (!available) {
            val faShort = Locale.forLanguageTag("fa")
            val shortResult = runCatching { engine.setLanguage(faShort) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            available = shortResult != TextToSpeech.LANG_MISSING_DATA &&
                shortResult != TextToSpeech.LANG_NOT_SUPPORTED
        }

        // Explicitly pick a matching Voice object (helps on Samsung/Xiaomi/Google TTS builds)
        val bestVoice: Voice? = runCatching {
            val persianVoices = engine.voices
                ?.filter { isPersianLocale(it.locale) }
                .orEmpty()
            persianVoices.firstOrNull { !it.isNetworkConnectionRequired }
                ?: persianVoices.firstOrNull()
        }.getOrNull()

        if (bestVoice != null) {
            val setOk = runCatching { engine.setVoice(bestVoice) == TextToSpeech.SUCCESS }.getOrDefault(false)
            if (setOk) {
                available = true
            }
        }
        return available
    }

    private fun bindFallbackVoice(engine: TextToSpeech) {
        runCatching {
            val usResult = engine.setLanguage(Locale.US)
            if (usResult == TextToSpeech.LANG_MISSING_DATA || usResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val defaultVoice = engine.defaultVoice ?: engine.voices?.firstOrNull()
                if (defaultVoice != null) {
                    engine.setVoice(defaultVoice)
                }
            }
        }
    }

    private fun isSystemMediaVolumeZero(): Boolean {
        return runCatching {
            val am = audioManager ?: return false
            am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        }.getOrDefault(false)
    }

    /**
     * Re-checks installed voices and system media volume when returning to the app
     * (e.g. right after the parent installs Persian voice data in Android settings).
     */
    fun recheckTtsAndVolume() {
        val mutedNow = isSystemMediaVolumeZero()
        val engine = tts
        if (engine == null || !_status.value.ttsReady) {
            triedEnginePackages.clear()
            initTts(preferredEnginePackage = null)
            return
        }
        val hasPersian = configurePersianVoice(engine)
        _status.value = _status.value.copy(
            persianVoiceAvailable = hasPersian,
            systemMediaMuted = mutedNow
        )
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
        if (inForeground) {
            recheckTtsAndVolume()
        } else {
            cancelDelayedSpeak()
        }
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

    fun speak(
        text: String,
        flushQueue: Boolean = true,
        phoneticFallback: String? = null
    ) {
        cancelDelayedSpeak()
        if (isMuted || volumePercent <= 0 || text.isBlank()) return
        stopCustomPlayer()

        _status.value = _status.value.copy(systemMediaMuted = isSystemMediaVolumeZero())

        val engine = tts
        if (engine == null || !_status.value.ttsReady) {
            pendingSpeechText = text
            return
        }

        // Re-check Persian voice dynamically in case user just enabled it in Settings
        var hasPersian = _status.value.persianVoiceAvailable
        if (!hasPersian) {
            hasPersian = configurePersianVoice(engine)
            if (hasPersian) {
                engine.setSpeechRate(0.90f)
                engine.setPitch(1.10f)
                _status.value = _status.value.copy(persianVoiceAvailable = true)
            } else {
                bindFallbackVoice(engine)
                engine.setSpeechRate(0.84f)
                engine.setPitch(1.10f)
            }
        }

        val textToSpeak = if (hasPersian) {
            text
        } else {
            phoneticFallback?.takeIf { it.isNotBlank() } ?: PersianPhonetics.forText(text)
        }

        bgMusic.setDucked(true)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volumeFloat())
        }
        val mode = if (flushQueue) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val utteranceId = "nini_${System.currentTimeMillis()}"
        runCatching {
            val result = engine.speak(textToSpeak, mode, params, utteranceId)
            if (result == TextToSpeech.ERROR) {
                engine.speak(textToSpeak, mode, null, utteranceId)
            }
        }.onFailure {
            bgMusic.setDucked(false)
        }
    }

    private fun cancelDelayedSpeak() {
        delayedSpeakRunnable?.let { mainHandler.removeCallbacks(it) }
        delayedSpeakRunnable = null
    }

    /**
     * Plays parent's custom recorded voice if present; otherwise plays the SFX briefly
     * and speaks clearly with Persian TTS (or phonetic fallback if Persian pack is absent).
     */
    fun playWordOrFallback(
        parentAudioPath: String?,
        fallbackSpeechText: String,
        soundEffect: SoundEffectType? = null,
        phoneticFallback: String? = null
    ) {
        cancelDelayedSpeak()
        if (isMuted || volumePercent <= 0) return

        val file = parentAudioPath?.let { File(it) }
        val hasCustomAudio = file != null && file.exists() && file.length() > 100L

        if (soundEffect != null) {
            playSfx(soundEffect)
        }

        val delayMs = sfxLeadDelayMs(soundEffect)
        if (hasCustomAudio && file != null) {
            if (delayMs > 0L) {
                val runnable = Runnable { playAudioFile(file) }
                delayedSpeakRunnable = runnable
                mainHandler.postDelayed(runnable, delayMs)
            } else {
                playAudioFile(file)
            }
        } else {
            if (delayMs > 0L) {
                val runnable = Runnable {
                    speak(
                        text = fallbackSpeechText,
                        flushQueue = true,
                        phoneticFallback = phoneticFallback
                    )
                }
                delayedSpeakRunnable = runnable
                mainHandler.postDelayed(runnable, delayMs)
            } else {
                speak(
                    text = fallbackSpeechText,
                    flushQueue = true,
                    phoneticFallback = phoneticFallback
                )
            }
        }
    }

    private fun sfxLeadDelayMs(soundEffect: SoundEffectType?): Long = when (soundEffect) {
        null, SoundEffectType.POP, SoundEffectType.WORD_PING, SoundEffectType.STAR_CHIME -> 0L
        SoundEffectType.CAT, SoundEffectType.DOG, SoundEffectType.BIRD,
        SoundEffectType.DOORBELL, SoundEffectType.CAR, SoundEffectType.LAUGH -> 380L
        SoundEffectType.COW, SoundEffectType.SHEEP, SoundEffectType.LION,
        SoundEffectType.TRAIN, SoundEffectType.AIRPLANE, SoundEffectType.AMBULANCE,
        SoundEffectType.RAIN, SoundEffectType.APPLAUSE -> 520L
        SoundEffectType.CELEBRATION, SoundEffectType.GENTLE_TRY -> 220L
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
        cancelDelayedSpeak()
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
        cancelDelayedSpeak()
        stopRecording()
        stopAllPlayback()
        bgMusic.release()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        /**
         * Opens Android's TTS voice installer or TTS settings screen cleanly
         * so parents can enable/download Persian speech in one tap.
         */
        fun openTtsSettings(context: Context) {
            val candidates = listOf(
                Intent("com.android.settings.TTS_SETTINGS"),
                Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
                Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
            )
            for (intent in candidates) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val opened = runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
                if (opened) return
            }
        }
    }
}
