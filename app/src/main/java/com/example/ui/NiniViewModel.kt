package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.audio.AudioStatus
import com.example.audio.PersianPhonetics
import com.example.audio.SpeechEffortDetector
import com.example.audio.SpeechListenState
import com.example.data.local.DailyUsageEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.AppCatalog
import com.example.data.model.SoundEffectType
import com.example.data.model.WordItem
import com.example.data.repository.NiniRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CelebrationEvent(
    val id: Long = System.currentTimeMillis(),
    val messageFa: String,
    val starsEarned: Int = 1
)

data class NiniUiState(
    val settings: ParentSettingsEntity = ParentSettingsEntity(),
    val wordProgress: Map<String, WordProgressEntity> = emptyMap(),
    val unlockedRewards: Set<String> = emptySet(),
    val todayUsage: DailyUsageEntity = DailyUsageEntity(dateKey = ""),
    val recentUsage: List<DailyUsageEntity> = emptyList(),
    val audioStatus: AudioStatus = AudioStatus(),
    val speechState: SpeechListenState = SpeechListenState(),
    val isTimeLimitReached: Boolean = false,
    val isSleepOverrideUnlockedForSession: Boolean = false,
    val celebration: CelebrationEvent? = null,
    val hasChildEcho: Boolean = false,
    val isEchoRecording: Boolean = false,
    val echoAmplitude: Float = 0f,
    val bunnySpeechBubble: String = "سلام دوست کوچولوی من! بیا با هم بازی کنیم!"
)

class NiniViewModel(
    private val repository: NiniRepository,
    private val audioEngine: AudioEngine,
    private val speechDetector: SpeechEffortDetector
) : ViewModel() {

    private val _celebration = MutableStateFlow<CelebrationEvent?>(null)
    private val _sleepOverride = MutableStateFlow(false)
    private val _echoRecording = MutableStateFlow(false)
    private val _echoAmplitude = MutableStateFlow(0f)
    private val _hasChildEcho = MutableStateFlow(audioEngine.hasChildEchoRecording())
    private val _bunnyBubble = MutableStateFlow("سلام دوست کوچولوی من! بیا با هم بازی کنیم!")

    private var timerJob: Job? = null
    private var echoPollJob: Job? = null
    private var isInParentZone: Boolean = false

    val uiState: StateFlow<NiniUiState> = combine(
        combine(
            repository.settings,
            repository.wordProgressMap,
            repository.unlockedRewardIds,
            repository.todayUsage,
            repository.recentUsage
        ) { settings, progress, rewards, today, recent ->
            audioEngine.updateVolume(settings.volumePercent, settings.isMuted, settings.bgMusicEnabled)
            Quintuple(settings, progress, rewards, today, recent)
        },
        audioEngine.status,
        speechDetector.state,
        combine(
            _celebration,
            _sleepOverride,
            _echoRecording,
            _echoAmplitude,
            combine(_hasChildEcho, _bunnyBubble) { hasEcho, bubble -> hasEcho to bubble }
        ) { cel, overrideSleep, echoRec, echoAmp, pair ->
            LocalOverlayState(cel, overrideSleep, echoRec, echoAmp, pair.first, pair.second)
        }
    ) { dbState, audioStatus, speechState, local ->
        val limitSeconds = dbState.settings.dailyTimeLimitMinutes * 60
        val reached = !local.sleepOverride &&
            limitSeconds > 0 &&
            dbState.today.secondsPlayed >= limitSeconds
        audioEngine.setMusicPausedForOverlay(
            reached || speechState.isListening || local.isEchoRecording
        )
        NiniUiState(
            settings = dbState.settings,
            wordProgress = dbState.progress,
            unlockedRewards = dbState.rewards,
            todayUsage = dbState.today,
            recentUsage = dbState.recent,
            audioStatus = audioStatus,
            speechState = speechState,
            isTimeLimitReached = reached,
            isSleepOverrideUnlockedForSession = local.sleepOverride,
            celebration = local.celebration,
            hasChildEcho = local.hasChildEcho,
            isEchoRecording = local.isEchoRecording,
            echoAmplitude = local.echoAmplitude,
            bunnySpeechBubble = local.bunnyBubble
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NiniUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaults()
        }
    }

    fun setInParentZone(active: Boolean) {
        isInParentZone = active
    }

    fun startSessionTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(5000L)
                if (!isInParentZone && !uiState.value.isTimeLimitReached) {
                    repository.addPlaySeconds(5)
                }
            }
        }
    }

    fun stopSessionTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun setAppForeground(inForeground: Boolean) {
        audioEngine.setAppForeground(inForeground)
    }

    fun greetChild() {
        val text = "سلام دوست کوچولوی من! بیا با هم بازی کنیم!"
        _bunnyBubble.value = text
        audioEngine.playSfx(SoundEffectType.STAR_CHIME)
        audioEngine.speak(text)
    }

    fun onWordCardTapped(word: WordItem, encourageRepeat: Boolean = true) {
        viewModelScope.launch {
            repository.recordListen(word.id)
        }
        val parentPath = uiState.value.wordProgress[word.id]?.parentAudioPath
        val speech = if (encourageRepeat) {
            "${word.spokenText} ${word.repeatPrompt}"
        } else {
            word.spokenText
        }
        val phonetic = PersianPhonetics.forWordId(
            wordId = word.id,
            includeRepeatPrompt = encourageRepeat,
            titleFa = word.titleFa
        )
        _bunnyBubble.value = word.spokenText
        audioEngine.playWordOrFallback(
            parentAudioPath = parentPath,
            fallbackSpeechText = speech,
            soundEffect = word.soundType ?: SoundEffectType.WORD_PING,
            phoneticFallback = phonetic
        )
    }

    fun playOnlySoundEffect(word: WordItem) {
        viewModelScope.launch {
            repository.recordListen(word.id)
        }
        audioEngine.playSfx(word.soundType ?: SoundEffectType.WORD_PING)
    }

    fun speakText(text: String, sfx: SoundEffectType? = null) {
        _bunnyBubble.value = text
        if (sfx != null) audioEngine.playSfx(sfx)
        audioEngine.speak(text)
    }

    fun toggleMute() {
        val current = uiState.value.settings
        viewModelScope.launch {
            repository.updateSettings { it.copy(isMuted = !current.isMuted) }
        }
        if (current.isMuted) {
            audioEngine.playSfx(SoundEffectType.POP)
        }
    }

    fun toggleBgMusic() {
        val current = uiState.value.settings
        viewModelScope.launch {
            repository.updateSettings { it.copy(bgMusicEnabled = !current.bgMusicEnabled) }
        }
        if (!current.bgMusicEnabled) {
            audioEngine.playSfx(SoundEffectType.STAR_CHIME)
        }
    }

    fun setBgMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(bgMusicEnabled = enabled) }
        }
    }

    fun updateVolume(percent: Int) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(volumePercent = percent.coerceIn(0, 100), isMuted = false) }
        }
    }

    fun updateDailyTimeLimit(minutes: Int) {
        _sleepOverride.value = false
        viewModelScope.launch {
            repository.updateSettings { it.copy(dailyTimeLimitMinutes = minutes) }
        }
    }

    fun resetTodayTimer() {
        _sleepOverride.value = false
        viewModelScope.launch {
            repository.resetTodayUsage()
        }
    }

    fun extendPlaySessionBy5Minutes() {
        _sleepOverride.value = false
        viewModelScope.launch {
            repository.updateSettings {
                val currentLimit = if (it.dailyTimeLimitMinutes == 0) 15 else it.dailyTimeLimitMinutes
                it.copy(dailyTimeLimitMinutes = currentLimit + 5)
            }
        }
    }

    fun updateMicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    micEnabled = enabled,
                    childRecordingConsent = if (!enabled) false else it.childRecordingConsent
                )
            }
        }
        if (!enabled) {
            audioEngine.clearChildEchoRecording()
            _hasChildEcho.value = false
        }
    }

    fun updateChildRecordingConsent(consented: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(childRecordingConsent = consented) }
        }
        if (!consented) {
            audioEngine.clearChildEchoRecording()
            _hasChildEcho.value = false
        }
    }

    // Repeat word game: speech recognition effort + optional local echo recording
    fun startSpeechListening(word: WordItem) {
        speechDetector.startListening(word.titleFa) { result ->
            val msg = if (result.matchedTarget) {
                "آفرین! خیلی دقیق گفتی «${word.titleFa}»!"
            } else {
                AppCatalog.encouragingPhrases.random()
            }
            rewardRepeatAttempt(word, stars = if (result.matchedTarget) 2 else 1, message = msg)
        }
    }

    fun stopSpeechListening() {
        speechDetector.stopListening()
    }

    fun startChildEchoRecord(word: WordItem) {
        val started = audioEngine.startChildEchoRecording()
        if (started) {
            _echoRecording.value = true
            echoPollJob?.cancel()
            echoPollJob = viewModelScope.launch {
                var peakAmp = 0f
                val startTime = System.currentTimeMillis()
                while (isActive && System.currentTimeMillis() - startTime < 4000L) {
                    val amp = audioEngine.getCurrentRecordingAmplitude()
                    if (amp > peakAmp) peakAmp = amp
                    _echoAmplitude.value = amp
                    delay(80L)
                }
                if (_echoRecording.value) {
                    stopChildEchoRecord(word, peakAmp)
                }
            }
        }
    }

    fun stopChildEchoRecord(word: WordItem, observedPeak: Float = _echoAmplitude.value) {
        echoPollJob?.cancel()
        echoPollJob = null
        val path = audioEngine.stopRecording()
        _echoRecording.value = false
        _echoAmplitude.value = 0f
        _hasChildEcho.value = path != null && audioEngine.hasChildEchoRecording()
        val msg = if (observedPeak > 0.1f || path != null) {
            "هورا! چه صدای قشنگی! بیا دوباره گوشش بدیم!"
        } else {
            AppCatalog.encouragingPhrases.random()
        }
        rewardRepeatAttempt(word, stars = 1, message = msg)
    }

    fun playChildEcho() {
        audioEngine.playChildEchoRecording()
    }

    fun rewardRepeatAttempt(
        word: WordItem,
        stars: Int = 1,
        message: String = AppCatalog.encouragingPhrases.random()
    ) {
        viewModelScope.launch {
            repository.recordRepeatAttempt(word.id, starsToAdd = stars)
        }
        triggerCelebration(message, stars)
    }

    fun rewardQuizCorrect(word: WordItem) {
        viewModelScope.launch {
            repository.recordQuizCorrect(word.id, starsToAdd = 2)
        }
        triggerCelebration(AppCatalog.encouragingPhrases.random(), 2)
    }

    fun gentleTryAgain() {
        val msg = AppCatalog.gentleRetryPhrases.random()
        _bunnyBubble.value = msg
        audioEngine.playSfx(SoundEffectType.GENTLE_TRY)
        audioEngine.speak(msg)
    }

    fun rewardSentenceCompleted(sentenceText: String) {
        viewModelScope.launch {
            repository.recordSentenceCompleted(starsToAdd = 2)
        }
        triggerCelebration("آفرین! جمله قشنگ «$sentenceText» را ساختی!", 2)
    }

    fun rewardStoryStep(message: String) {
        viewModelScope.launch {
            repository.addStars(1)
        }
        triggerCelebration(message, 1)
    }

    fun rewardStoryCompleted(storyTitle: String) {
        viewModelScope.launch {
            repository.recordStoryCompleted(starsToAdd = 3)
        }
        triggerCelebration("هورا! قصه «$storyTitle» را تموم کردی! ۳ ستاره گرفتی!", 3)
    }

    private fun triggerCelebration(message: String, stars: Int) {
        _bunnyBubble.value = message
        audioEngine.playSfx(SoundEffectType.CELEBRATION)
        audioEngine.speak(message, flushQueue = false)
        val event = CelebrationEvent(messageFa = message, starsEarned = stars)
        _celebration.value = event
        viewModelScope.launch {
            delay(2100L)
            if (_celebration.value?.id == event.id) {
                _celebration.value = null
            }
        }
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    // Parent custom audio studio
    fun startParentAudioRecording(wordId: String) {
        audioEngine.startParentRecording(wordId)
    }

    fun stopAndSaveParentAudio(wordId: String) {
        val path = audioEngine.stopRecording()
        if (path != null) {
            viewModelScope.launch {
                repository.saveParentAudioPath(wordId, path)
            }
            audioEngine.playSfx(SoundEffectType.STAR_CHIME)
        }
    }

    fun playParentAudio(wordId: String, fallbackText: String) {
        val path = uiState.value.wordProgress[wordId]?.parentAudioPath
        audioEngine.playWordOrFallback(path, fallbackText)
    }

    fun deleteParentAudio(wordId: String) {
        viewModelScope.launch {
            repository.saveParentAudioPath(wordId, null)
        }
        audioEngine.playSfx(SoundEffectType.POP)
    }

    override fun onCleared() {
        super.onCleared()
        stopSessionTimer()
        echoPollJob?.cancel()
        audioEngine.stopRecording()
        audioEngine.stopAllPlayback()
        speechDetector.stopListening()
    }

    private data class Quintuple<A, B, C, D, E>(
        val settings: A,
        val progress: B,
        val rewards: C,
        val today: D,
        val recent: E
    )

    private data class LocalOverlayState(
        val celebration: CelebrationEvent?,
        val sleepOverride: Boolean,
        val isEchoRecording: Boolean,
        val echoAmplitude: Float,
        val hasChildEcho: Boolean,
        val bunnyBubble: String
    )
}

class NiniViewModelFactory(
    private val repository: NiniRepository,
    private val audioEngine: AudioEngine,
    private val speechDetector: SpeechEffortDetector
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NiniViewModel(repository, audioEngine, speechDetector) as T
    }
}
