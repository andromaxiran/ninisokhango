package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.CelebrationEvent
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralPrimaryDark
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SleepyNightBottom
import com.example.ui.theme.SleepyNightTop
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldDark
import com.example.ui.theme.WarmSurface
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tactile 3D soft-plastic toy button with bottom lip depression and spring bounce.
 */
@Composable
fun ToyCardButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WarmSurface,
    shadowColor: Color = Color(0xFFDCD2C8),
    cornerRadius: Dp = 28.dp,
    lipHeight: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "toy_scale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) lipHeight - 1.dp else 0.dp,
        animationSpec = tween(durationMillis = 80),
        label = "toy_offset"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Raised 3D bottom lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(shadowColor)
        )
        // Top soft face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lipHeight)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            containerColor.copy(alpha = 0.98f),
                            containerColor
                        )
                    )
                )
        ) {
            content()
        }
    }
}

/**
 * Primary chunky pill action button for kids and parents.
 */
@Composable
fun ToyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CoralPrimary,
    lipColor: Color = CoralPrimaryDark,
    contentColor: Color = Color.White,
    icon: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    ToyCardButton(
        onClick = onClick,
        modifier = taggedModifier.fillMaxWidth().height(64.dp),
        containerColor = containerColor,
        shadowColor = lipColor,
        cornerRadius = 32.dp,
        lipHeight = 5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NiniTopBar(
    title: String,
    stars: Int,
    isMuted: Boolean,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CoralPrimary
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = CircleShape,
            color = WarmSurface,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, Color(0xFFF0E4D7))
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = InkPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WarmSurface,
            shadowElevation = 3.dp,
            border = BorderStroke(2.dp, accentColor.copy(alpha = 0.25f))
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            StarCounterChip(stars = stars)
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = WarmSurface,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, Color(0xFFF0E4D7))
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("mute_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (isMuted) "روشن کردن صدا" else "قطع صدا",
                        tint = if (isMuted) InkSecondary else accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StarCounterChip(stars: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFFF5D1),
        border = BorderStroke(2.dp, StarGoldDark.copy(alpha = 0.55f)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "ستاره",
                tint = StarGoldDark,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )
        }
    }
}

@Composable
fun LocalArtImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun FloatingBunnyAvatar(
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "bunny_bob")
    val bob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )
    Box(
        modifier = modifier
            .offset(y = bob.dp)
            .size(size)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFFFCEBCF)),
        contentAlignment = Alignment.Center
    ) {
        LocalArtImage(
            drawableRes = R.drawable.icon_bunny_launcher,
            contentDescription = "خرگوش سفید بازیگوش",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

/**
 * Live sound wave bars used in the word repetition & sound games.
 */
@Composable
fun SoundWaveVisualizer(
    amplitude: Float,
    isActive: Boolean,
    barColor: Color = CoralPrimary,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "phase"
    )
    val barCount = 9
    Row(
        modifier = modifier.height(54.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val weight = if (isActive) {
                val wave = (sin(phase + i * 0.7f) + 1f) * 0.5f
                (0.28f + wave * 0.52f + amplitude * 0.45f).coerceIn(0.2f, 1f)
            } else {
                0.2f
            }
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height((12f + weight * 40f).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isActive) barColor else barColor.copy(alpha = 0.28f))
            )
        }
    }
}

/**
 * Joyful confetti + star toast overlay celebrating child effort without punishment.
 */
@Composable
fun CelebrationOverlay(
    event: CelebrationEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(160)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut(tween(220)) + scaleOut(tween(200)),
        modifier = modifier.fillMaxSize()
    ) {
        val current = event ?: return@AnimatedVisibility
        val infinite = rememberInfiniteTransition(label = "confetti")
        val progress by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
            label = "confetti_p"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x44000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val colors = listOf(CoralPrimary, StarGold, MintSecondary, BerryPink, SkyBlue, LavenderSoft, GrassGreen)
                for (i in 0 until 26) {
                    val x = ((i * 137) % 100) / 100f * size.width
                    val speed = 0.6f + (i % 4) * 0.22f
                    val y = (((progress * speed + (i * 0.11f)) % 1.0f) * size.height)
                    drawCircle(
                        color = colors[i % colors.size],
                        radius = (8f + (i % 3) * 5f),
                        center = Offset(x, y)
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 360.dp),
                shape = RoundedCornerShape(36.dp),
                color = WarmSurface,
                shadowElevation = 14.dp,
                border = BorderStroke(4.dp, StarGold)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FloatingBunnyAvatar(size = 96.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(current.starsEarned.coerceIn(1, 3)) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "ستاره تشویق",
                                tint = StarGoldDark,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = current.messageFa,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "+${current.starsEarned} ستاره خوشگل",
                        style = MaterialTheme.typography.titleMedium,
                        color = CoralPrimaryDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Friendly bedtime overlay shown when daily play time limit is reached.
 */
@Composable
fun SleepyBunnyOverlay(
    onOpenParentZone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SleepyNightTop, SleepyNightBottom))
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = RoundedCornerShape(36.dp),
            color = WarmSurface.copy(alpha = 0.96f),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🌙💤", fontSize = 52.sp)
                Spacer(modifier = Modifier.height(8.dp))
                FloatingBunnyAvatar(size = 110.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "خرگوش کوچولو خوابید!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "امروز کلی بازی کردیم و ستاره گرفتیم. حالا وقت استراحته!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                ToyPillButton(
                    text = "تمدید یا تنظیم توسط والدین",
                    onClick = onOpenParentZone,
                    containerColor = MintSecondary,
                    lipColor = Color(0xFF1A998D),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "ورود والدین",
                            tint = Color.White
                        )
                    },
                    testTag = "sleep_parent_button"
                )
            }
        }
    }
}

/**
 * Friendly notice banner shown when the device lacks an installed Persian TTS voice
 * or system media volume is muted, with 1-tap fix to open Android TTS settings.
 */
@Composable
fun TtsStatusBanner(
    persianVoiceAvailable: Boolean,
    systemMediaMuted: Boolean,
    onOpenTtsSettings: () -> Unit,
    onOpenParentStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (persianVoiceAvailable && !systemMediaMuted) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tts_status_banner"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFFF4D6),
        border = BorderStroke(2.dp, StarGoldDark.copy(alpha = 0.55f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (systemMediaMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = "راهنمای صدا",
                    tint = StarGoldDark,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (systemMediaMuted) {
                        "صدای رسانه گوشی روی صفر است!"
                    } else {
                        "صدای فارسی گوشی نصب یا فعال نیست"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (systemMediaMuted) {
                    "لطفاً با دکمه ولوم کنار گوشی صدا را زیاد کنید تا خرگوش سخنگو را بشنوید."
                } else {
                    "برای خواندن خودکار کلمات به فارسی، بسته صدای فارسی را در تنظیمات گوینده گوشی (TTS) فعال کنید یا صدای خودتان را ضبط نمایید."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            if (!persianVoiceAvailable) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenTtsSettings,
                        shape = RoundedCornerShape(16.dp),
                        color = CoralPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tts_open_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "تنظیمات صدای فارسی",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenParentStudio,
                        shape = RoundedCornerShape(16.dp),
                        color = MintSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tts_open_studio_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ضبط صدای والدین",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
