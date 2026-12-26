package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppCatalog
import com.example.data.model.WordItem
import com.example.ui.NiniUiState
import com.example.ui.components.FloatingBunnyAvatar
import com.example.ui.components.NiniTopBar
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.ToyCardButton
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralPrimaryDark
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface

@Composable
fun RepeatWordScreen(
    uiState: NiniUiState,
    onSpeakWord: (WordItem) -> Unit,
    onStartSpeechListen: (WordItem) -> Unit,
    onStopSpeechListen: () -> Unit,
    onStartEchoRecord: (WordItem) -> Unit,
    onStopEchoRecord: (WordItem) -> Unit,
    onPlayEcho: () -> Unit,
    onManualPraise: (WordItem) -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val words = AppCatalog.repeatWords
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentWord = words[currentIndex % words.size]
    var permissionDeniedHint by remember { mutableStateOf(false) }

    val useEchoMode = uiState.settings.childRecordingConsent
    val isActiveMic = uiState.speechState.isListening || uiState.isEchoRecording
    val activeAmp = if (uiState.isEchoRecording) uiState.echoAmplitude else uiState.speechState.rmsLevel

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedHint = false
            if (useEchoMode) {
                onStartEchoRecord(currentWord)
            } else {
                onStartSpeechListen(currentWord)
            }
        } else {
            permissionDeniedHint = true
        }
    }

    LaunchedEffect(currentWord.id) {
        onSpeakWord(currentWord)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopSpeechListen()
            if (uiState.isEchoRecording) onStopEchoRecord(currentWord)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF0E6), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "تکرار کلمات",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = CoralPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FloatingBunnyAvatar(size = 76.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = WarmSurface,
                        border = BorderStroke(2.dp, CoralPrimary.copy(alpha = 0.25f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isActiveMic) {
                                "آفرین! بلند بگو «${currentWord.titleFa}»..."
                            } else {
                                "خرگوش می‌گه: «${currentWord.titleFa}»! حالا تو بگو!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Big central word stage
                ToyCardButton(
                    onClick = { onSpeakWord(currentWord) },
                    containerColor = currentWord.cardColor,
                    shadowColor = currentWord.accentColor.copy(alpha = 0.55f),
                    cornerRadius = 36.dp,
                    lipHeight = 7.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repeat_word_stage")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(WarmSurface.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = currentWord.emoji, fontSize = 78.sp)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = currentWord.titleFa,
                            style = MaterialTheme.typography.displayLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WarmSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "تکرار صدا",
                                    tint = currentWord.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "دوباره بشنو",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Sound wave live feedback
                SoundWaveVisualizer(
                    amplitude = activeAmp,
                    isActive = isActiveMic,
                    barColor = if (useEchoMode) MintSecondary else CoralPrimary
                )

                if (uiState.speechState.heardText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "شنیدم: «${uiState.speechState.heardText}»",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MintSecondaryDark,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main mic button (if enabled by parent)
                if (uiState.settings.micEnabled) {
                    ToyPillButton(
                        text = when {
                            uiState.isEchoRecording -> "بسه، گوش بدیم!"
                            uiState.speechState.isListening -> "دارم گوش میدم..."
                            useEchoMode -> "ضبط صدای من"
                            else -> "بزن و بگو!"
                        },
                        onClick = {
                            if (uiState.isEchoRecording) {
                                onStopEchoRecord(currentWord)
                            } else if (uiState.speechState.isListening) {
                                onStopSpeechListen()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    permissionDeniedHint = false
                                    if (useEchoMode) {
                                        onStartEchoRecord(currentWord)
                                    } else {
                                        onStartSpeechListen(currentWord)
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        containerColor = if (isActiveMic) GrassGreen else CoralPrimary,
                        lipColor = if (isActiveMic) GrassGreenDark else CoralPrimaryDark,
                        icon = {
                            Icon(
                                imageVector = if (isActiveMic) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = "میکروفون",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        },
                        testTag = "repeat_mic_button"
                    )

                    if (useEchoMode && uiState.hasChildEcho) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ToyPillButton(
                            text = "صدای خودم را پخش کن!",
                            onClick = onPlayEcho,
                            containerColor = SkyBlue,
                            lipColor = SkyBlueDark,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "پخش صدای کودک",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            },
                            testTag = "repeat_play_echo_button"
                        )
                    }

                    if (permissionDeniedHint) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "برای گوش دادن به صدای کودک، اجازه میکروفون را بدهید یا از دکمه پایین استفاده کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralPrimaryDark,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmSurface,
                        border = BorderStroke(1.5.dp, Color(0xFFEBDFD3))
                    ) {
                        Text(
                            text = "میکروفون توسط والدین خاموش است. کودک می‌تواند همراه خرگوش تکرار کند!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Effort praise button (so kids always win!)
                ToyPillButton(
                    text = "من گفتم! ستاره بگیرم",
                    onClick = { onManualPraise(currentWord) },
                    containerColor = MintSecondary,
                    lipColor = MintSecondaryDark,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "تشویق",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    },
                    testTag = "repeat_praise_button"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Next / Previous navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToyPillButton(
                        text = "قبلی",
                        onClick = {
                            currentIndex = if (currentIndex == 0) words.lastIndex else currentIndex - 1
                        },
                        containerColor = WarmSurface,
                        lipColor = Color(0xFFDFD3C7),
                        contentColor = InkPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "کلمه قبلی",
                                tint = InkPrimary
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "repeat_prev_button"
                    )
                    ToyPillButton(
                        text = "کلمه بعدی",
                        onClick = {
                            currentIndex = (currentIndex + 1) % words.size
                        },
                        containerColor = SkyBlue,
                        lipColor = SkyBlueDark,
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "کلمه بعدی",
                                tint = Color.White
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "repeat_next_button"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
