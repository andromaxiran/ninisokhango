package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.SoundEffectType
import com.example.data.model.WordItem
import com.example.ui.NiniUiState
import com.example.ui.components.FloatingBunnyAvatar
import com.example.ui.components.NiniTopBar
import com.example.ui.components.ToyCardButton
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class QuizRound(
    val target: WordItem,
    val options: List<WordItem>
)

private fun buildQuizRound(roundIndex: Int): QuizRound {
    val pool = AppCatalog.quizWords
    val target = pool[roundIndex % pool.size]
    val distractors = pool.filter { it.id != target.id }.shuffled().take(2)
    return QuizRound(
        target = target,
        options = (listOf(target) + distractors).shuffled()
    )
}

@Composable
fun ObjectQuizScreen(
    uiState: NiniUiState,
    onAskPrompt: (String) -> Unit,
    onCorrectAnswer: (WordItem) -> Unit,
    onGentleRetry: () -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var roundIndex by remember { mutableIntStateOf(0) }
    val round = remember(roundIndex) { buildQuizRound(roundIndex) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(roundIndex) {
        onAskPrompt("«${round.target.titleFa}» کجاست؟ آن را لمس کن!")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE0FBF6), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "شناخت اشیا",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = MintSecondary
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                // Question bubble
                ToyCardButton(
                    onClick = { onAskPrompt("«${round.target.titleFa}» کجاست؟ آن را لمس کن!") },
                    containerColor = WarmSurface,
                    shadowColor = MintSecondary.copy(alpha = 0.45f),
                    cornerRadius = 30.dp,
                    lipHeight = 6.dp,
                    modifier = Modifier.fillMaxWidth().testTag("quiz_prompt_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FloatingBunnyAvatar(size = 72.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "«${round.target.titleFa}» کجاست؟",
                                style = MaterialTheme.typography.headlineLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "پخش سوال",
                                    tint = MintSecondaryDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "برای شنیدن دوباره لمس کن",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MintSecondaryDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 3 large options
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    round.options.forEach { option ->
                        val shakeOffset = remember(option.id, roundIndex) { Animatable(0f) }
                        ToyCardButton(
                            onClick = {
                                if (option.id == round.target.id) {
                                    onCorrectAnswer(round.target)
                                    scope.launch {
                                        delay(1300L)
                                        roundIndex += 1
                                    }
                                } else {
                                    onGentleRetry()
                                    scope.launch {
                                        shakeOffset.animateTo(14f, tween(60))
                                        shakeOffset.animateTo(-14f, tween(70))
                                        shakeOffset.animateTo(8f, tween(60))
                                        shakeOffset.animateTo(0f, tween(60))
                                    }
                                }
                            },
                            containerColor = option.cardColor,
                            shadowColor = option.accentColor.copy(alpha = 0.55f),
                            cornerRadius = 30.dp,
                            lipHeight = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .testTag("quiz_option_${option.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(WarmSurface.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = option.emoji, fontSize = 52.sp)
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                Text(
                                    text = option.titleFa,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                ToyPillButton(
                    text = "سؤال بعدی",
                    onClick = { roundIndex += 1 },
                    containerColor = SkyBlue,
                    lipColor = SkyBlueDark,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "سؤال جدید",
                            tint = Color.White
                        )
                    },
                    testTag = "quiz_next_button"
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
