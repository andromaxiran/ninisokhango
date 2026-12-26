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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.ui.theme.BerryPink
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldDark
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface

@Composable
fun RewardsScreen(
    uiState: NiniUiState,
    onSpeakText: (String, SoundEffectType?) -> Unit,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stars = uiState.settings.totalStars

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFE9F1), SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "اتاق جایزه‌ها",
            stars = stars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = BerryPink
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = WarmSurface,
                    border = BorderStroke(3.dp, StarGold),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FloatingBunnyAvatar(size = 86.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ستاره‌های طلایی تو",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "ستاره",
                                    tint = StarGoldDark,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$stars ستاره",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "هر چقدر بازی کنی، برچسب‌های قشنگ‌تری باز می‌شن!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val cols = if (maxWidth >= 600.dp) 3 else 2
                    val rows = AppCatalog.stickers.chunked(cols)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { sticker ->
                                    val unlocked = stars >= sticker.requiredStars || uiState.unlockedRewards.contains(sticker.id)
                                    ToyCardButton(
                                        onClick = {
                                            if (unlocked) {
                                                onSpeakText("هورا! جایزه «${sticker.titleFa}» مال توئه! آفرین!", SoundEffectType.CELEBRATION)
                                            } else {
                                                val needed = sticker.requiredStars - stars
                                                onSpeakText("فقط $needed ستاره دیگه لازمه تا «${sticker.titleFa}» باز بشه!", SoundEffectType.STAR_CHIME)
                                            }
                                        },
                                        containerColor = if (unlocked) Color(sticker.bgColorHex) else Color(0xFFEEEAE6),
                                        shadowColor = if (unlocked) StarGoldDark.copy(alpha = 0.5f) else Color(0xFFD2CCC6),
                                        cornerRadius = 28.dp,
                                        lipHeight = 6.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("reward_${sticker.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                                .alpha(if (unlocked) 1f else 0.7f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(76.dp)
                                                    .clip(CircleShape)
                                                    .background(WarmSurface.copy(alpha = 0.85f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (unlocked) {
                                                    Text(text = sticker.emoji, fontSize = 44.sp)
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = "قفل شده",
                                                        tint = InkSecondary,
                                                        modifier = Modifier.size(34.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = sticker.titleFa,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (unlocked) "باز شد! 🎉" else "${sticker.requiredStars} ستاره لازم است",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (unlocked) Color(0xFF16A34A) else InkSecondary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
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

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
