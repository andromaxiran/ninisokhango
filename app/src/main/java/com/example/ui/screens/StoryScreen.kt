package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppCatalog
import com.example.data.model.SoundEffectType
import com.example.data.model.StoryItem
import com.example.ui.NiniUiState
import com.example.ui.components.LocalArtImage
import com.example.ui.components.NiniTopBar
import com.example.ui.components.ToyCardButton
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StoryScreen(
    uiState: NiniUiState,
    onSpeakText: (String, SoundEffectType?) -> Unit,
    onStepReward: (String) -> Unit,
    onStoryCompleted: (String) -> Unit,
    onGentleRetry: () -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val selectedStory = activeStory
    val currentStep = selectedStory?.steps?.getOrNull(stepIndex)

    LaunchedEffect(selectedStory?.id, stepIndex) {
        if (currentStep != null) {
            onSpeakText("${currentStep.narrationFa} ${currentStep.promptFa}", SoundEffectType.WORD_PING)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE5F9E7), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = selectedStory?.titleFa ?: "قصه‌گویی تعاملی",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = {
                if (activeStory != null) {
                    activeStory = null
                    stepIndex = 0
                } else {
                    onBack()
                }
            },
            onToggleMute = onToggleMute,
            accentColor = GrassGreen
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (selectedStory == null || currentStep == null) {
                    // Story picker screen with generated 3D garden banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                        ) {
                            LocalArtImage(
                                drawableRes = R.drawable.img_story_garden,
                                contentDescription = "باغ قصه‌های خرگوش کوچولو",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x99000000))
                                        )
                                    )
                            )
                            Text(
                                text = "یک داستان شیرین انتخاب کن!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AppCatalog.stories.forEach { story ->
                            ToyCardButton(
                                onClick = {
                                    activeStory = story
                                    stepIndex = 0
                                },
                                containerColor = Color(story.cardColorHex),
                                shadowColor = Color(0xFFD8C9BC),
                                cornerRadius = 28.dp,
                                lipHeight = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("story_card_${story.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(CircleShape)
                                            .background(WarmSurface.copy(alpha = 0.85f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = story.coverEmoji, fontSize = 44.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = story.titleFa,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = story.subtitleFa,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = "شروع داستان",
                                        tint = GrassGreenDark,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Active interactive story step
                    val progress = (stepIndex + 1).toFloat() / selectedStory.steps.size.toFloat()
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = GrassGreen,
                        trackColor = Color(0xFFE0E8E2)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "صفحه ${stepIndex + 1} از ${selectedStory.steps.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val infinite = rememberInfiniteTransition(label = "story_float")
                    val floatY by infinite.animateFloat(
                        initialValue = -5f,
                        targetValue = 6f,
                        animationSpec = infiniteRepeatable(
                            tween(1600, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse
                        ),
                        label = "float_y"
                    )

                    // Animated scene box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        shadowElevation = 5.dp,
                        border = BorderStroke(3.dp, Color.White)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(currentStep.skyColorTop), Color(currentStep.skyColorBottom))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentStep.sceneEmoji,
                                    fontSize = 86.sp,
                                    modifier = Modifier.offset(y = floatY.dp)
                                )
                                Text(
                                    text = currentStep.secondaryEmoji,
                                    fontSize = 68.sp,
                                    modifier = Modifier.offset(y = (-floatY).dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Narration card
                    ToyCardButton(
                        onClick = {
                            onSpeakText("${currentStep.narrationFa} ${currentStep.promptFa}", SoundEffectType.WORD_PING)
                        },
                        containerColor = WarmSurface,
                        shadowColor = Color(0xFFDCD3C8),
                        cornerRadius = 26.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier.fillMaxWidth().testTag("story_narration_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = currentStep.narrationFa,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFFFF3D1)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "بازخوانی داستان",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${currentStep.promptFa} (یا بگو: ${currentStep.targetWordToSay})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Interactive choice buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        currentStep.options.forEach { option ->
                            ToyCardButton(
                                onClick = {
                                    if (option.isCorrect) {
                                        val isLastStep = stepIndex >= selectedStory.steps.lastIndex
                                        if (isLastStep) {
                                            onStoryCompleted(selectedStory.titleFa)
                                            scope.launch {
                                                delay(1600L)
                                                activeStory = null
                                                stepIndex = 0
                                            }
                                        } else {
                                            onStepReward(option.responseFa)
                                            scope.launch {
                                                delay(1350L)
                                                stepIndex += 1
                                            }
                                        }
                                    } else {
                                        onSpeakText(option.responseFa, SoundEffectType.GENTLE_TRY)
                                        onGentleRetry()
                                    }
                                },
                                containerColor = WarmSurface,
                                shadowColor = GrassGreen.copy(alpha = 0.45f),
                                cornerRadius = 26.dp,
                                lipHeight = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("story_option_${option.id}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = option.emoji, fontSize = 54.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = option.labelFa,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ToyPillButton(
                        text = "بازگشت به فهرست قصه‌ها",
                        onClick = {
                            activeStory = null
                            stepIndex = 0
                        },
                        containerColor = WarmSurface,
                        lipColor = Color(0xFFDFD3C7),
                        contentColor = InkPrimary,
                        testTag = "story_back_list_button"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
