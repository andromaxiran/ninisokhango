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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppCatalog
import com.example.data.model.WordCategory
import com.example.ui.NiniUiState
import com.example.ui.components.NiniTopBar
import com.example.ui.components.ToyPillButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftSkyBg
import com.example.ui.theme.StarGoldDark
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmSurface
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentZoneScreen(
    uiState: NiniUiState,
    onEnterParentZone: (Boolean) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onBgMusicEnabledChange: (Boolean) -> Unit,
    onTimeLimitChange: (Int) -> Unit,
    onResetTodayTimer: () -> Unit,
    onExtend5Minutes: () -> Unit,
    onMicEnabledChange: (Boolean) -> Unit,
    onChildConsentChange: (Boolean) -> Unit,
    onStartParentRecord: (String) -> Unit,
    onStopAndSaveParentRecord: (String) -> Unit,
    onPlayParentPreview: (String, String) -> Unit,
    onDeleteParentAudio: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var unlocked by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onEnterParentZone(true)
        onDispose { onEnterParentZone(false) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SoftSkyBg, WarmCreamBg)))
            .navigationBarsPadding()
    ) {
        NiniTopBar(
            title = "بخش والدین",
            stars = uiState.settings.totalStars,
            isMuted = uiState.settings.isMuted,
            onBack = onBack,
            onToggleMute = onToggleMute,
            accentColor = MintSecondary
        )

        if (!unlocked) {
            ParentalGateCard(
                onUnlocked = { unlocked = true },
                onCancel = onBack
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // TTS status advisory if Persian voice missing
                    if (!uiState.audioStatus.persianVoiceAvailable) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFFF4D6),
                            border = BorderStroke(1.5.dp, StarGoldDark.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "توجه: بسته صدای فارسی TTS روی این دستگاه یافت نشد. می‌توانید از استودیوی پایین صدای خودتان را ضبط کنید یا بسته زبان فارسی را در تنظیمات گوینده گوشی فعال نمایید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    // 1. Report & Participation Summary
                    ParentReportCard(uiState = uiState)

                    // 2. Daily Play Time Limit
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = WarmSurface,
                        border = BorderStroke(1.5.dp, Color(0xFFEBDFD3)),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "زمان بازی",
                                    tint = CoralPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "مدیریت زمان بازی روزانه",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val playedMins = uiState.todayUsage.secondsPlayed / 60
                            val playedSecs = uiState.todayUsage.secondsPlayed % 60
                            val limitLabel = if (uiState.settings.dailyTimeLimitMinutes == 0) {
                                "نامحدود"
                            } else {
                                "${uiState.settings.dailyTimeLimitMinutes} دقیقه"
                            }
                            Text(
                                text = "بازی امروز: $playedMins دقیقه و $playedSecs ثانیه از $limitLabel",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val limits = listOf(5, 10, 15, 20, 30, 0)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                limits.forEach { min ->
                                    val selected = uiState.settings.dailyTimeLimitMinutes == min
                                    Surface(
                                        onClick = { onTimeLimitChange(min) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MintSecondary else Color(0xFFF5EFE9),
                                        modifier = Modifier.testTag("parent_limit_$min")
                                    ) {
                                        Text(
                                            text = if (min == 0) "نامحدود" else "$min دق",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (selected) Color.White else InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ToyPillButton(
                                    text = "+۵ دقیقه تمدید",
                                    onClick = onExtend5Minutes,
                                    containerColor = GrassGreen,
                                    lipColor = Color(0xFF42A14E),
                                    modifier = Modifier.weight(1f),
                                    testTag = "parent_extend_button"
                                )
                                ToyPillButton(
                                    text = "صفر کردن تایمر",
                                    onClick = onResetTodayTimer,
                                    containerColor = WarmSurface,
                                    lipColor = Color(0xFFDFD3C7),
                                    contentColor = InkPrimary,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "بازنشانی تایمر",
                                            tint = InkPrimary
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "parent_reset_timer_button"
                                )
                            }
                        }
                    }

                    // 3. Audio, Mic & Child Privacy Controls
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = WarmSurface,
                        border = BorderStroke(1.5.dp, Color(0xFFEBDFD3)),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = "تنظیمات امنیت و صدا",
                                    tint = MintSecondaryDark
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "صدا، میکروفون و حریم خصوصی",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // Volume slider
                            Text(
                                text = "حجم صدای گوینده و افکت‌ها: ${uiState.settings.volumePercent}%",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = uiState.settings.volumePercent.toFloat(),
                                onValueChange = { onVolumeChange(it.toInt()) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CoralPrimary,
                                    activeTrackColor = CoralPrimary
                                ),
                                modifier = Modifier.testTag("parent_volume_slider")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Cheerful kids background music switch
                            SettingSwitchRow(
                                icon = Icons.Rounded.MusicNote,
                                title = "آهنگ زمینه شاد کودکانه",
                                subtitle = "پخش یک ملودی ملایم، کم‌حجم و آفلاین در طول بازی که هنگام صحبت یا ضبط صدا خودکار آرام می‌شود.",
                                checked = uiState.settings.bgMusicEnabled,
                                onCheckedChange = onBgMusicEnabledChange,
                                testTag = "parent_bg_music_switch"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Mic switch
                            SettingSwitchRow(
                                icon = Icons.Rounded.Mic,
                                title = "فعال بودن میکروفون در بازی تکرار",
                                subtitle = "در صورت خاموش بودن، کودک همچنان با دکمه تشویق بازی می‌کند.",
                                checked = uiState.settings.micEnabled,
                                onCheckedChange = onMicEnabledChange,
                                testTag = "parent_mic_switch"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Child recording consent
                            SettingSwitchRow(
                                icon = Icons.Rounded.RecordVoiceOver,
                                title = "رضایت ضبط و بازپخش صدای کودک (محلی)",
                                subtitle = "صدای کودک فقط به‌صورت موقت روی همین دستگاه پخش می‌شود و به هیچ سروری ارسال نمی‌گردد.",
                                checked = uiState.settings.childRecordingConsent,
                                enabled = uiState.settings.micEnabled,
                                onCheckedChange = onChildConsentChange,
                                testTag = "parent_echo_consent_switch"
                            )
                        }
                    }

                    // 4. Parent Voice Recording Studio
                    ParentAudioStudioSection(
                        uiState = uiState,
                        onStartRecord = onStartParentRecord,
                        onStopAndSave = onStopAndSaveParentRecord,
                        onPlayPreview = onPlayParentPreview,
                        onDeleteCustom = onDeleteParentAudio
                    )

                    // 5. Educational disclaimer & Creator credit
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFFF6F2ED),
                        border = BorderStroke(1.5.dp, Color(0xFFE5DBD0))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "اطلاعات امنیت",
                                tint = MintSecondaryDark,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "کاملاً آفلاین • بدون تبلیغات • بدون خرید درون‌برنامه‌ای",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "این بازی ابزار کمکی آموزشی است و جایگزین ارزیابی یا گفتاردرمانی تخصصی نیست.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = WarmSurface
                            ) {
                                Text(
                                    text = "سازنده: احمد شمسایی - 09358988693",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ParentalGateCard(
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val a = remember { Random.nextInt(2, 6) }
    val b = remember { Random.nextInt(2, 6) }
    val answer = a + b
    val choices = remember(a, b) {
        listOf(answer, answer + 1, answer + 2, (answer - 1).coerceAtLeast(1)).distinct().shuffled()
    }
    var wrongHint by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = RoundedCornerShape(32.dp),
            color = WarmSurface,
            border = BorderStroke(2.dp, MintSecondary.copy(alpha = 0.4f)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "قفل والدین",
                    tint = MintSecondaryDark,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "قفل مخصوص والدین",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "برای ورود، حاصل جمع زیر را انتخاب کنید:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "$a + $b = ؟",
                    style = MaterialTheme.typography.displayLarge,
                    color = CoralPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    choices.forEach { num ->
                        Surface(
                            onClick = {
                                if (num == answer) {
                                    wrongHint = false
                                    onUnlocked()
                                } else {
                                    wrongHint = true
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = SkyBlue,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .testTag("parent_gate_answer_$num")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = num.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
                if (wrongHint) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "پاسخ درست نبود؛ لطفاً دوباره انتخاب کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                ToyPillButton(
                    text = "بازگشت به بازی",
                    onClick = onCancel,
                    containerColor = Color(0xFFF3ECE4),
                    lipColor = Color(0xFFDCD1C5),
                    contentColor = InkPrimary,
                    testTag = "parent_gate_cancel"
                )
            }
        }
    }
}

@Composable
private fun ParentReportCard(uiState: NiniUiState) {
    val totalLearnable = AppCatalog.learnableWords.size
    val practicedWords = AppCatalog.learnableWords.filter { word ->
        val p = uiState.wordProgress[word.id]
        p != null && (p.listenCount > 0 || p.repeatAttempts > 0 || p.quizCorrectCount > 0)
    }
    val animalPracticed = AppCatalog.animals.count { (uiState.wordProgress[it.id]?.listenCount ?: 0) > 0 }
    val everydayPracticed = AppCatalog.everydayWords.count { (uiState.wordProgress[it.id]?.listenCount ?: 0) > 0 }
    val soundPracticed = AppCatalog.soundWords.count { (uiState.wordProgress[it.id]?.listenCount ?: 0) > 0 }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = WarmSurface,
        border = BorderStroke(1.5.dp, Color(0xFFEBDFD3)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "گزارش پیشرفت و مشارکت کودک",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox("ستاره‌های کل", "${uiState.settings.totalStars}", "⭐", Modifier.weight(1f))
                MetricMiniBox("کلمات تمرین‌شده", "${practicedWords.size}/$totalLearnable", "🗣️", Modifier.weight(1f))
                MetricMiniBox("تعامل امروز", "${uiState.todayUsage.interactionsCount}", "🎉", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox("جمله‌های ساخته‌شده", "${uiState.settings.sentencesCompletedCount}", "🚂", Modifier.weight(1f))
                MetricMiniBox("قصه‌های کامل‌شده", "${uiState.settings.storiesCompletedCount}", "📖", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))
            TopicBarRow("نام حیوانات", animalPracticed, AppCatalog.animals.size, CoralPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            TopicBarRow("کلمات روزمره", everydayPracticed, AppCatalog.everydayWords.size, SkyBlue)
            Spacer(modifier = Modifier.height(8.dp))
            TopicBarRow("بازی صداها", soundPracticed, AppCatalog.soundWords.size, MintSecondary)

            if (practicedWords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "کلمات اخیراً آموزش‌داده‌شده:",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = practicedWords.joinToString(" • ") { "${it.emoji} ${it.titleFa}" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun MetricMiniBox(
    label: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFAF5EF)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TopicBarRow(
    title: String,
    done: Int,
    total: Int,
    color: Color
) {
    val progress = if (total > 0) done.toFloat() / total.toFloat() else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
            Text(text = "$done از $total", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = color,
            trackColor = Color(0xFFEEE8E1)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAF5EF), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (enabled) MintSecondaryDark else InkSecondary,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) InkPrimary else InkSecondary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = MintSecondary),
            modifier = Modifier.testTag(testTag)
        )
    }
}
