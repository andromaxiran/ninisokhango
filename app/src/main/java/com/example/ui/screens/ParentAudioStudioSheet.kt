package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppCatalog
import com.example.ui.NiniUiState
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintSecondaryDark
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.WarmSurface

/**
 * Local parent voice recording studio allowing mom/dad to record their own warm
 * pronunciation for each animal or everyday word, stored strictly on-device.
 */
@Composable
fun ParentAudioStudioSection(
    uiState: NiniUiState,
    onStartRecord: (String) -> Unit,
    onStopAndSave: (String) -> Unit,
    onPlayPreview: (String, String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingWordId by remember { mutableStateOf<String?>(null) }
    var permissionNotice by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingWordId != null) {
            permissionNotice = false
            onStartRecord(pendingWordId!!)
        } else if (!granted) {
            permissionNotice = true
        }
        pendingWordId = null
    }

    val recordingId = uiState.audioStatus.recordingTargetId

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = WarmSurface,
        border = BorderStroke(1.5.dp, Color(0xFFEBDFD3)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "استودیوی ضبط صدای والدین",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "صدای گرم خودتان را برای هر کلمه ضبط کنید تا جایگزین گوینده پیش‌فرض شود. تمام صداها فقط روی همین دستگاه ذخیره می‌شوند.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            if (permissionNotice) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "لطفاً مجوز میکروفون را برای ضبط صدای والدین تأیید کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoralPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppCatalog.learnableWords.forEach { word ->
                    val customPath = uiState.wordProgress[word.id]?.parentAudioPath
                    val hasCustom = !customPath.isNullOrBlank()
                    val isThisRecording = uiState.audioStatus.isRecording && recordingId == word.id

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isThisRecording) Color(0xFFFFE5DC) else Color(0xFFFAF5EF),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = word.emoji, fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = word.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isThisRecording -> "در حال ضبط..."
                                    hasCustom -> "صدای والدین فعال است"
                                    else -> "پیش‌فرض (TTS)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    isThisRecording -> CoralPrimary
                                    hasCustom -> MintSecondaryDark
                                    else -> InkSecondary
                                },
                                fontSize = 12.sp
                            )
                        }

                        // Record / Stop button
                        IconButton(
                            onClick = {
                                if (isThisRecording) {
                                    onStopAndSave(word.id)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        permissionNotice = false
                                        onStartRecord(word.id)
                                    } else {
                                        pendingWordId = word.id
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("studio_rec_${word.id}")
                        ) {
                            Icon(
                                imageVector = if (isThisRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isThisRecording) "توقف ضبط" else "ضبط صدا",
                                tint = if (isThisRecording) CoralPrimary else GrassGreen
                            )
                        }

                        // Play preview
                        IconButton(
                            onClick = { onPlayPreview(word.id, word.spokenText) },
                            modifier = Modifier.testTag("studio_play_${word.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "پخش صدا",
                                tint = SkyBlueDark
                            )
                        }

                        // Delete custom recording if exists
                        if (hasCustom) {
                            IconButton(
                                onClick = { onDeleteCustom(word.id) },
                                modifier = Modifier.testTag("studio_del_${word.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "حذف صدای ضبط‌شده",
                                    tint = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
