package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.model.WordItem
import com.example.ui.NiniUiState
import com.example.ui.components.LocalArtImage
import com.example.ui.components.NiniTopBar
import com.example.ui.components.ToyCardButton
import com.example.ui.components.TtsStatusBanner
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.StarGoldDark
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface

@Composable
fun WordGridScreen(
    title: String,
    heroImageRes: Int,
    helperText: String,
    words: List<WordItem>,
    uiState: NiniUiState,
    accentColor: Color,
    onWordTap: (WordItem) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onOpenParentStudio: () -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWord by remember { mutableStateOf<WordItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = title,
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = accentColor
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 780.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero banner image
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        LocalArtImage(
                            drawableRes = heroImageRes,
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0x88000000))
                                    )
                                )
                        )
                        Text(
                            text = selectedWord?.spokenText ?: helperText,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!uiState.audioStatus.persianVoiceAvailable || uiState.audioStatus.systemMediaMuted) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TtsStatusBanner(
                        persianVoiceAvailable = uiState.audioStatus.persianVoiceAvailable,
                        systemMediaMuted = uiState.audioStatus.systemMediaMuted,
                        onOpenTtsSettings = onOpenTtsSettings,
                        onOpenParentStudio = onOpenParentStudio
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Responsive word cards grid
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    val rows = words.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { word ->
                                    val progress = uiState.wordProgress[word.id]
                                    val isSelected = selectedWord?.id == word.id
                                    WordLearnCard(
                                        word = word,
                                        listenCount = progress?.listenCount ?: 0,
                                        hasParentVoice = !progress?.parentAudioPath.isNullOrBlank(),
                                        isSelected = isSelected,
                                        onClick = {
                                            selectedWord = word
                                            onWordTap(word)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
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
private fun WordLearnCard(
    word: WordItem,
    listenCount: Int,
    hasParentVoice: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ToyCardButton(
        onClick = onClick,
        containerColor = if (isSelected) WarmSurface else word.cardColor,
        shadowColor = word.accentColor.copy(alpha = 0.55f),
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        modifier = modifier.testTag("word_card_${word.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.02f)
                .padding(12.dp)
        ) {
            // Top badges
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (listenCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFF5D1),
                        border = BorderStroke(1.dp, StarGoldDark.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "تمرین شده",
                                tint = StarGoldDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = listenCount.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }

                Surface(
                    shape = CircleShape,
                    color = if (hasParentVoice) CoralPrimary else WarmSurface.copy(alpha = 0.85f)
                ) {
                    Icon(
                        imageVector = if (hasParentVoice) Icons.Rounded.Mic else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (hasParentVoice) "صدای والدین" else "پخش صدا",
                        tint = if (hasParentVoice) Color.White else word.accentColor,
                        modifier = Modifier.padding(6.dp).size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(WarmSurface.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = word.emoji, fontSize = 46.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = word.titleFa,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                if (word.soundLabelFa.isNotBlank()) {
                    Text(
                        text = word.soundLabelFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = word.accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
