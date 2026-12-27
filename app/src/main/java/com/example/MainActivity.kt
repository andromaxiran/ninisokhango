package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audio.AudioEngine
import com.example.data.model.AppCatalog
import com.example.ui.NiniViewModel
import com.example.ui.NiniViewModelFactory
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.SleepyBunnyOverlay
import com.example.ui.screens.AppRoute
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ObjectQuizScreen
import com.example.ui.screens.ParentZoneScreen
import com.example.ui.screens.RepeatWordScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SentenceGameScreen
import com.example.ui.screens.SoundsGameScreen
import com.example.ui.screens.StoryScreen
import com.example.ui.screens.WordGridScreen
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.NiniSokhangoTheme
import com.example.ui.theme.SkyBlue

class MainActivity : ComponentActivity() {

    private val viewModel: NiniViewModel by viewModels {
        val container = (application as NiniApp).container
        NiniViewModelFactory(
            repository = container.repository,
            audioEngine = container.audioEngine,
            speechDetector = container.speechDetector
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NiniSokhangoTheme {
                NiniSokhangoApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NiniSokhangoApp(viewModel: NiniViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause session play timer when app goes into background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.startSessionTimer()
                    viewModel.setAppForeground(true)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.stopSessionTimer()
                    viewModel.setAppForeground(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopSessionTimer()
            viewModel.setAppForeground(false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = AppRoute.HOME.route
        ) {
            composable(AppRoute.HOME.route) {
                HomeScreen(
                    uiState = uiState,
                    onNavigate = { target ->
                        navController.navigate(target.route)
                    },
                    onGreetTap = { viewModel.greetChild() },
                    onToggleMute = { viewModel.toggleMute() },
                    onToggleBgMusic = { viewModel.toggleBgMusic() },
                    onOpenTtsSettings = { AudioEngine.openTtsSettings(context) }
                )
            }

            composable(AppRoute.ANIMALS.route) {
                WordGridScreen(
                    title = "نام حیوانات",
                    heroImageRes = R.drawable.img_category_animals,
                    helperText = "هر حیوان را لمس کن تا نام و صدایش را بشنوی!",
                    words = AppCatalog.animals,
                    uiState = uiState,
                    accentColor = CoralPrimary,
                    onWordTap = { word -> viewModel.onWordCardTapped(word, encourageRepeat = true) },
                    onOpenTtsSettings = { AudioEngine.openTtsSettings(context) },
                    onOpenParentStudio = { navController.navigate(AppRoute.PARENTS.route) },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.EVERYDAY.route) {
                WordGridScreen(
                    title = "کلمات روزمره",
                    heroImageRes = R.drawable.img_category_everyday,
                    helperText = "روی هر تصویر بزن و کلمه‌اش را تکرار کن!",
                    words = AppCatalog.everydayWords,
                    uiState = uiState,
                    accentColor = SkyBlue,
                    onWordTap = { word -> viewModel.onWordCardTapped(word, encourageRepeat = true) },
                    onOpenTtsSettings = { AudioEngine.openTtsSettings(context) },
                    onOpenParentStudio = { navController.navigate(AppRoute.PARENTS.route) },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.REPEAT.route) {
                RepeatWordScreen(
                    uiState = uiState,
                    onSpeakWord = { word -> viewModel.onWordCardTapped(word, encourageRepeat = true) },
                    onStartSpeechListen = { word -> viewModel.startSpeechListening(word) },
                    onStopSpeechListen = { viewModel.stopSpeechListening() },
                    onStartEchoRecord = { word -> viewModel.startChildEchoRecord(word) },
                    onStopEchoRecord = { word -> viewModel.stopChildEchoRecord(word) },
                    onPlayEcho = { viewModel.playChildEcho() },
                    onManualPraise = { word -> viewModel.rewardRepeatAttempt(word) },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.QUIZ.route) {
                ObjectQuizScreen(
                    uiState = uiState,
                    onAskPrompt = { text -> viewModel.speakText(text) },
                    onCorrectAnswer = { word -> viewModel.rewardQuizCorrect(word) },
                    onGentleRetry = { viewModel.gentleTryAgain() },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.SENTENCES.route) {
                SentenceGameScreen(
                    uiState = uiState,
                    onSpeakText = { text, sfx -> viewModel.speakText(text, sfx) },
                    onSentenceCompleted = { text -> viewModel.rewardSentenceCompleted(text) },
                    onGentleRetry = { viewModel.gentleTryAgain() },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.SOUNDS.route) {
                SoundsGameScreen(
                    uiState = uiState,
                    onPlaySoundCard = { word -> viewModel.onWordCardTapped(word, encourageRepeat = false) },
                    onPlayOnlySfx = { word -> viewModel.playOnlySoundEffect(word) },
                    onQuizCorrect = { word -> viewModel.rewardQuizCorrect(word) },
                    onGentleRetry = { viewModel.gentleTryAgain() },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.STORIES.route) {
                StoryScreen(
                    uiState = uiState,
                    onSpeakText = { text, sfx -> viewModel.speakText(text, sfx) },
                    onStepReward = { msg -> viewModel.rewardStoryStep(msg) },
                    onStoryCompleted = { title -> viewModel.rewardStoryCompleted(title) },
                    onGentleRetry = { viewModel.gentleTryAgain() },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.REWARDS.route) {
                RewardsScreen(
                    uiState = uiState,
                    onSpeakText = { text, sfx -> viewModel.speakText(text, sfx) },
                    onBack = { navController.popBackStack() },
                    onToggleMute = { viewModel.toggleMute() }
                )
            }

            composable(AppRoute.PARENTS.route) {
                ParentZoneScreen(
                    uiState = uiState,
                    onEnterParentZone = { active -> viewModel.setInParentZone(active) },
                    onVolumeChange = { vol -> viewModel.updateVolume(vol) },
                    onToggleMute = { viewModel.toggleMute() },
                    onBgMusicEnabledChange = { enabled -> viewModel.setBgMusicEnabled(enabled) },
                    onTimeLimitChange = { min -> viewModel.updateDailyTimeLimit(min) },
                    onResetTodayTimer = { viewModel.resetTodayTimer() },
                    onExtend5Minutes = { viewModel.extendPlaySessionBy5Minutes() },
                    onMicEnabledChange = { enabled -> viewModel.updateMicEnabled(enabled) },
                    onChildConsentChange = { consented -> viewModel.updateChildRecordingConsent(consented) },
                    onStartParentRecord = { id -> viewModel.startParentAudioRecording(id) },
                    onStopAndSaveParentRecord = { id -> viewModel.stopAndSaveParentAudio(id) },
                    onPlayParentPreview = { id, fallback -> viewModel.playParentAudio(id, fallback) },
                    onDeleteParentAudio = { id -> viewModel.deleteParentAudio(id) },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Friendly Sleepy Bunny bedtime screen when time limit reached (except inside Parent Zone)
        val currentRoute = navController.currentBackStackEntryFlow
            .collectAsStateWithLifecycle(initialValue = null).value?.destination?.route
        if (uiState.isTimeLimitReached && currentRoute != AppRoute.PARENTS.route) {
            SleepyBunnyOverlay(
                onOpenParentZone = {
                    navController.navigate(AppRoute.PARENTS.route)
                }
            )
        }

        // Global celebration confetti & praise overlay
        CelebrationOverlay(
            event = uiState.celebration,
            onDismiss = { viewModel.dismissCelebration() }
        )
    }
}
