package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import com.example.data.model.SoundEffectType
import com.example.ui.NiniUiState
import com.example.ui.components.FloatingBunnyAvatar
import com.example.ui.components.NiniTopBar
import com.example.ui.components.ToyCardButton
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceGameScreen(
    uiState: NiniUiState,
    onSpeakText: (String, SoundEffectType?) -> Unit,
    onSentenceCompleted: (String) -> Unit,
    onGentleRetry: () -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sentences = AppCatalog.sentences
    var currentIndex by remember { mutableIntStateOf(0) }
    val sentence = sentences[currentIndex % sentences.size]

    val placedWords = remember(currentIndex) { mutableStateListOf<String>() }
    val shuffledChoices = remember(currentIndex) { sentence.words.shuffled() }
    val isComplete = placedWords.size == sentence.words.size

    LaunchedEffect(currentIndex) {
        onSpeakText("${sentence.hintFa} جمله را با هم بسازیم: ${sentence.fullSentence}", SoundEffectType.WORD_PING)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE4F2FF), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "جمله‌سازی",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = SkyBlue
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FloatingBunnyAvatar(size = 68.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = WarmSurface,
                        border = BorderStroke(2.dp, SkyBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = sentence.hintFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "کلمه‌ها را به ترتیب لمس کن!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Target Sentence Showcase
                ToyCardButton(
                    onClick = { onSpeakText(sentence.fullSentence, SoundEffectType.WORD_PING) },
                    containerColor = sentence.cardColor,
                    shadowColor = sentence.accentColor.copy(alpha = 0.5f),
                    cornerRadius = 32.dp,
                    lipHeight = 6.dp,
                    modifier = Modifier.fillMaxWidth().testTag("sentence_target_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(WarmSurface.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = sentence.emoji, fontSize = 54.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = sentence.fullSentence,
                            style = MaterialTheme.typography.headlineLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "شنیدن جمله",
                                tint = sentence.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "شنیدن جمله کامل",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sentence.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Train track / assembled slots
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = WarmSurface,
                    border = BorderStroke(2.5.dp, if (isComplete) GrassGreen else SkyBlue.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isComplete) "🎉 عالی ساخته شد!" else "قطار جمله:",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isComplete) GrassGreenDark else InkSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            sentence.words.forEachIndexed { idx, _ ->
                                val filled = placedWords.getOrNull(idx)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (filled != null) GrassGreen else Color(0xFFF3ECE4),
                                    border = BorderStroke(
                                        2.dp,
                                        if (filled != null) GrassGreenDark else Color(0xFFDFD2C5)
                                    )
                                ) {
                                    Text(
                                        text = filled ?: ".....",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (filled != null) Color.White else InkSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Word block buttons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    shuffledChoices.forEachIndexed { idx, wordText ->
                        val alreadyUsed = placedWords.contains(wordText)
                        if (!alreadyUsed) {
                            ToyCardButton(
                                onClick = {
                                    val expectedNext = sentence.words.getOrNull(placedWords.size)
                                    if (wordText == expectedNext) {
                                        placedWords.add(wordText)
                                        onSpeakText(wordText, SoundEffectType.POP)
                                        if (placedWords.size == sentence.words.size) {
                                            onSentenceCompleted(sentence.fullSentence)
                                        }
                                    } else {
                                        onSpeakText(wordText, SoundEffectType.GENTLE_TRY)
                                        onGentleRetry()
                                    }
                                },
                                containerColor = SkyBlue,
                                shadowColor = SkyBlueDark,
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier
                                    .widthIn(min = 104.dp)
                                    .testTag("sentence_word_$idx")
                            ) {
                                Text(
                                    text = wordText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToyPillButton(
                        text = "از اول",
                        onClick = { placedWords.clear() },
                        containerColor = WarmSurface,
                        lipColor = Color(0xFFDFD3C7),
                        contentColor = InkPrimary,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "شروع دوباره",
                                tint = InkPrimary
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "sentence_reset_button"
                    )
                    ToyPillButton(
                        text = "جمله بعدی",
                        onClick = { currentIndex = (currentIndex + 1) % sentences.size },
                        containerColor = GrassGreen,
                        lipColor = GrassGreenDark,
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "جمله بعدی",
                                tint = Color.White
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "sentence_next_button"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
