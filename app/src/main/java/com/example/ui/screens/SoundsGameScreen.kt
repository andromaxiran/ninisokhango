package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.WordCategory
import com.example.data.model.WordItem
import com.example.ui.NiniUiState
import com.example.ui.components.NiniTopBar
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.ToyCardButton
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SoundsGameScreen(
    uiState: NiniUiState,
    onPlaySoundCard: (WordItem) -> Unit,
    onPlayOnlySfx: (WordItem) -> Unit,
    onQuizCorrect: (WordItem) -> Unit,
    onGentleRetry: () -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filterCategory by remember { mutableStateOf<WordCategory?>(null) }
    var isGuessMode by remember { mutableStateOf(false) }
    var guessRound by remember { mutableIntStateOf(0) }
    var playingId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val filteredSounds = remember(filterCategory) {
        when (filterCategory) {
            null -> AppCatalog.soundWords
            else -> AppCatalog.soundWords.filter { it.category == filterCategory }
        }
    }

    val guessTarget = remember(guessRound) { AppCatalog.soundWords[guessRound % AppCatalog.soundWords.size] }
    val guessOptions = remember(guessRound) {
        val others = AppCatalog.soundWords.filter { it.id != guessTarget.id }.shuffled().take(2)
        (listOf(guessTarget) + others).shuffled()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFEEEAFF), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "بازی صداها",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = LavenderSoft
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mode switch buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToyPillButton(
                        text = "گوش دادن به صداها",
                        onClick = { isGuessMode = false },
                        containerColor = if (!isGuessMode) LavenderSoft else WarmSurface,
                        lipColor = if (!isGuessMode) LavenderDark else Color(0xFFDFD3C7),
                        contentColor = if (!isGuessMode) Color.White else InkPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "صفحه صداها",
                                tint = if (!isGuessMode) Color.White else InkPrimary
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "sounds_explore_tab"
                    )
                    ToyPillButton(
                        text = "حدس بزن!",
                        onClick = {
                            isGuessMode = true
                            onPlayOnlySfx(guessTarget)
                        },
                        containerColor = if (isGuessMode) MintSecondary else WarmSurface,
                        lipColor = if (isGuessMode) MintSecondaryDark else Color(0xFFDFD3C7),
                        contentColor = if (isGuessMode) Color.White else InkPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = "بازی حدس صدا",
                                tint = if (isGuessMode) Color.White else InkPrimary
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "sounds_guess_tab"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!isGuessMode) {
                    // Category filter chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SoundFilterChip("همه", filterCategory == null, { filterCategory = null }, Modifier.weight(1f))
                        SoundFilterChip("حیوانات", filterCategory == WordCategory.ANIMALS, { filterCategory = WordCategory.ANIMALS }, Modifier.weight(1f))
                        SoundFilterChip("وسایل نقلیه", filterCategory == WordCategory.SOUNDS_VEHICLE, { filterCategory = WordCategory.SOUNDS_VEHICLE }, Modifier.weight(1f))
                        SoundFilterChip("محیطی", filterCategory == WordCategory.SOUNDS_ENV, { filterCategory = WordCategory.SOUNDS_ENV }, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth >= 600.dp) 3 else 2
                        val rows = filteredSounds.chunked(cols)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        val isPlaying = playingId == item.id
                                        ToyCardButton(
                                            onClick = {
                                                playingId = item.id
                                                onPlaySoundCard(item)
                                                scope.launch {
                                                    delay(900L)
                                                    if (playingId == item.id) playingId = null
                                                }
                                            },
                                            containerColor = if (isPlaying) WarmSurface else item.cardColor,
                                            shadowColor = item.accentColor.copy(alpha = 0.55f),
                                            cornerRadius = 26.dp,
                                            lipHeight = 5.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("sound_card_${item.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(66.dp)
                                                        .clip(CircleShape)
                                                        .background(WarmSurface.copy(alpha = 0.8f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = item.emoji, fontSize = 40.sp)
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = item.titleFa,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = InkPrimary,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = item.soundLabelFa,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = item.accentColor,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    repeat(cols - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Guess the sound mini-game
                    ToyCardButton(
                        onClick = {
                            playingId = guessTarget.id
                            onPlayOnlySfx(guessTarget)
                            scope.launch {
                                delay(950L)
                                playingId = null
                            }
                        },
                        containerColor = LavenderSoft,
                        shadowColor = LavenderDark,
                        cornerRadius = 32.dp,
                        lipHeight = 6.dp,
                        modifier = Modifier.fillMaxWidth().testTag("sounds_play_mystery_button")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "پخش صدای معما",
                                tint = Color.White,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "این صدای چیه؟",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SoundWaveVisualizer(
                                amplitude = if (playingId != null) 0.7f else 0.1f,
                                isActive = playingId != null,
                                barColor = Color.White
                            )
                            Text(
                                text = "برای شنیدن دوباره لمس کن",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        guessOptions.forEach { option ->
                            ToyCardButton(
                                onClick = {
                                    if (option.id == guessTarget.id) {
                                        onQuizCorrect(guessTarget)
                                        scope.launch {
                                            delay(1300L)
                                            guessRound += 1
                                            onPlayOnlySfx(AppCatalog.soundWords[guessRound % AppCatalog.soundWords.size])
                                        }
                                    } else {
                                        onGentleRetry()
                                    }
                                },
                                containerColor = option.cardColor,
                                shadowColor = option.accentColor.copy(alpha = 0.55f),
                                cornerRadius = 26.dp,
                                lipHeight = 6.dp,
                                modifier = Modifier.fillMaxWidth().testTag("sounds_guess_option_${option.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(WarmSurface.copy(alpha = 0.85f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = option.emoji, fontSize = 42.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        text = option.titleFa,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SoundFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) LavenderSoft else WarmSurface,
        border = BorderStroke(2.dp, if (selected) LavenderDark else Color(0xFFE9DFD5)),
        shadowElevation = if (selected) 3.dp else 1.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) Color.White else InkPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
