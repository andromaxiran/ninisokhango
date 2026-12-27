package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey val wordId: String,
    val listenCount: Int = 0,
    val repeatAttempts: Int = 0,
    val quizCorrectCount: Int = 0,
    val parentAudioPath: String? = null,
    val lastPracticedAt: Long = 0L
)

@Entity(tableName = "unlocked_rewards")
data class UnlockedRewardEntity(
    @PrimaryKey val rewardId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val totalStars: Int = 0,
    val dailyTimeLimitMinutes: Int = 15, // 0 means unlimited
    val micEnabled: Boolean = true,
    val childRecordingConsent: Boolean = false,
    val volumePercent: Int = 90,
    val isMuted: Boolean = false,
    val bgMusicEnabled: Boolean = true,
    val storiesCompletedCount: Int = 0,
    val sentencesCompletedCount: Int = 0
)

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val secondsPlayed: Int = 0,
    val interactionsCount: Int = 0
)
