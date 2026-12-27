package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NiniUiState
import com.example.ui.components.LocalArtImage
import com.example.ui.components.StarCounterChip
import com.example.ui.components.ToyCardButton
import com.example.ui.components.TtsStatusBanner
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralPrimaryDark
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderDark
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldDark
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface

enum class AppRoute(val route: String) {
    HOME("home"),
    ANIMALS("animals"),
    EVERYDAY("everyday"),
    REPEAT("repeat"),
    QUIZ("quiz"),
    SENTENCES("sentences"),
    SOUNDS("sounds"),
    STORIES("stories"),
    REWARDS("rewards"),
    PARENTS("parents")
}

private data class MenuTileData(
    val route: AppRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val emoji: String,
    val bgColor: Color,
    val lipColor: Color,
    val artRes: Int? = null
)

@Composable
fun HomeScreen(
    uiState: NiniUiState,
    onNavigate: (AppRoute) -> Unit,
    onGreetTap: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleBgMusic: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuItems = listOf(
        MenuTileData(
            route = AppRoute.ANIMALS,
            title = "نام حیوانات",
            subtitle = "گربه، سگ، گاو، شیر...",
            icon = Icons.Rounded.Pets,
            emoji = "🦁",
            bgColor = Color(0xFFFFE6D0),
            lipColor = Color(0xFFE7B88D),
            artRes = R.drawable.img_category_animals
        ),
        MenuTileData(
            route = AppRoute.EVERYDAY,
            title = "کلمات روزمره",
            subtitle = "مامان، بابا، آب، توپ...",
            icon = Icons.Rounded.Toys,
            emoji = "⚽",
            bgColor = Color(0xFFDDEEFF),
            lipColor = Color(0xFF9AC2EE),
            artRes = R.drawable.img_category_everyday
        ),
        MenuTileData(
            route = AppRoute.REPEAT,
            title = "تکرار کلمات",
            subtitle = "با میکروفون بگو!",
            icon = Icons.Rounded.Mic,
            emoji = "🎤",
            bgColor = CoralPrimary,
            lipColor = CoralPrimaryDark
        ),
        MenuTileData(
            route = AppRoute.QUIZ,
            title = "شناخت اشیا",
            subtitle = "توپ کجاست؟",
            icon = Icons.Rounded.Quiz,
            emoji = "🔎",
            bgColor = MintSecondary,
            lipColor = MintSecondaryDark
        ),
        MenuTileData(
            route = AppRoute.SENTENCES,
            title = "جمله‌سازی",
            subtitle = "من آب می‌خواهم!",
            icon = Icons.Rounded.RecordVoiceOver,
            emoji = "🚂",
            bgColor = SkyBlue,
            lipColor = SkyBlueDark
        ),
        MenuTileData(
            route = AppRoute.SOUNDS,
            title = "بازی صداها",
            subtitle = "حیوانات و ماشین‌ها",
            icon = Icons.Rounded.GraphicEq,
            emoji = "🔊",
            bgColor = LavenderSoft,
            lipColor = LavenderDark
        ),
        MenuTileData(
            route = AppRoute.STORIES,
            title = "قصه‌گویی",
            subtitle = "داستان‌های تعاملی",
            icon = Icons.Rounded.AutoStories,
            emoji = "📖",
            bgColor = GrassGreen,
            lipColor = GrassGreenDark,
            artRes = R.drawable.img_story_garden
        ),
        MenuTileData(
            route = AppRoute.REWARDS,
            title = "جایزه‌ها",
            subtitle = "ستاره‌ها و برچسب‌ها",
            icon = Icons.Rounded.EmojiEvents,
            emoji = "🏆",
            bgColor = BerryPink,
            lipColor = BerryPinkDark
        )
    )

    val infinite = rememberInfiniteTransition(label = "mascot_bob")
    val mascotBob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            tween(2100, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "mascot_y"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SoftSkyBg, WarmCreamBg, Color(0xFFFFF3E4))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top HUD row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StarCounterChip(
                            stars = uiState.settings.totalStars,
                            modifier = Modifier
                                .clickable { onNavigate(AppRoute.REWARDS) }
                                .testTag("home_stars_chip")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = WarmSurface,
                            shadowElevation = 3.dp,
                            border = BorderStroke(2.dp, Color(0xFFF0E4D7))
                        ) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("home_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.settings.isMuted) {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = "تنظیم صدا",
                                    tint = if (uiState.settings.isMuted) InkSecondary else CoralPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = WarmSurface,
                            shadowElevation = 3.dp,
                            border = BorderStroke(
                                2.dp,
                                if (uiState.settings.bgMusicEnabled && !uiState.settings.isMuted) {
                                    MintSecondary.copy(alpha = 0.55f)
                                } else {
                                    Color(0xFFF0E4D7)
                                }
                            )
                        ) {
                            IconButton(
                                onClick = onToggleBgMusic,
                                modifier = Modifier.testTag("home_music_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.settings.bgMusicEnabled) {
                                        Icons.Rounded.MusicNote
                                    } else {
                                        Icons.Rounded.MusicOff
                                    },
                                    contentDescription = if (uiState.settings.bgMusicEnabled) "قطع آهنگ زمینه" else "پخش آهنگ زمینه",
                                    tint = if (uiState.settings.bgMusicEnabled && !uiState.settings.isMuted) MintSecondary else InkSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // Parent lock button
                    Surface(
                        onClick = { onNavigate(AppRoute.PARENTS) },
                        shape = RoundedCornerShape(24.dp),
                        color = WarmSurface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(2.dp, Color(0xFFE9DFD5)),
                        modifier = Modifier.testTag("home_parent_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "بخش والدین",
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "والدین",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Hero Bunny Mascot Banner
                ToyCardButton(
                    onClick = onGreetTap,
                    containerColor = Color(0xFFFFF8EE),
                    shadowColor = Color(0xFFEBD9C5),
                    cornerRadius = 32.dp,
                    lipHeight = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_mascot_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = StarGold.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "آفلاین و ایمن برای کودک",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "نی‌نی سخنگو",
                                style = MaterialTheme.typography.headlineLarge,
                                color = CoralPrimaryDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = WarmSurface,
                                border = BorderStroke(1.5.dp, Color(0xFFF3E2D2))
                            ) {
                                Text(
                                    text = uiState.bunnySpeechBubble,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    maxLines = 2
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(126.dp)
                                .offset(y = mascotBob.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0xFFFCEBCF))
                        ) {
                            LocalArtImage(
                                drawableRes = R.drawable.img_bunny_mascot,
                                contentDescription = "خرگوش سفید بازیگوش سخنگو",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                if (!uiState.audioStatus.persianVoiceAvailable || uiState.audioStatus.systemMediaMuted) {
                    Spacer(modifier = Modifier.height(14.dp))
                    TtsStatusBanner(
                        persianVoiceAvailable = uiState.audioStatus.persianVoiceAvailable,
                        systemMediaMuted = uiState.audioStatus.systemMediaMuted,
                        onOpenTtsSettings = onOpenTtsSettings,
                        onOpenParentStudio = { onNavigate(AppRoute.PARENTS) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Responsive Game Tiles Grid (2 cols on phone, 4 cols on wide tablet)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 4 else 2
                    val rows = menuItems.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { item ->
                                    MenuTileCard(
                                        item = item,
                                        onClick = { onNavigate(item.route) },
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

                Spacer(modifier = Modifier.height(18.dp))

                // Subtle trusted footer
                Text(
                    text = "ساخته‌شده با عشق برای کودکان • کاملاً بدون تبلیغات و آفلاین",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun MenuTileCard(
    item: MenuTileData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkText = item.artRes != null && item.route != AppRoute.STORIES
    val titleColor = if (isDarkText) InkPrimary else Color.White
    val subtitleColor = if (isDarkText) InkSecondary else Color.White.copy(alpha = 0.92f)

    ToyCardButton(
        onClick = onClick,
        containerColor = item.bgColor,
        shadowColor = item.lipColor,
        cornerRadius = 28.dp,
        lipHeight = 6.dp,
        modifier = modifier.testTag("menu_${item.route.route}")
    ) {
        if (item.artRes != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.45f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                ) {
                    LocalArtImage(
                        drawableRes = item.artRes,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = titleColor,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.emoji, fontSize = 36.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = titleColor,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
