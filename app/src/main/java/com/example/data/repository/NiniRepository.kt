package com.example.data.repository

import com.example.data.local.DailyUsageEntity
import com.example.data.local.NiniDao
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.UnlockedRewardEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.AppCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NiniRepository(private val dao: NiniDao) {

    private fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val wordProgressMap: Flow<Map<String, WordProgressEntity>> =
        dao.observeAllWordProgress().map { list -> list.associateBy { it.wordId } }

    val unlockedRewardIds: Flow<Set<String>> =
        dao.observeUnlockedRewards().map { list -> list.map { it.rewardId }.toSet() }

    val settings: Flow<ParentSettingsEntity> =
        dao.observeSettings().map { it ?: ParentSettingsEntity() }

    val todayUsage: Flow<DailyUsageEntity> =
        dao.observeDailyUsage(todayKey()).map { it ?: DailyUsageEntity(dateKey = todayKey()) }

    val recentUsage: Flow<List<DailyUsageEntity>> = dao.observeRecentUsage()

    suspend fun ensureDefaults() {
        if (dao.getSettings() == null) {
            dao.upsertSettings(ParentSettingsEntity())
        }
    }

    suspend fun recordListen(wordId: String) {
        val current = dao.getWordProgress(wordId) ?: WordProgressEntity(wordId = wordId)
        dao.upsertWordProgress(
            current.copy(
                listenCount = current.listenCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        incrementInteraction()
    }

    suspend fun recordRepeatAttempt(wordId: String, starsToAdd: Int = 1) {
        val current = dao.getWordProgress(wordId) ?: WordProgressEntity(wordId = wordId)
        dao.upsertWordProgress(
            current.copy(
                repeatAttempts = current.repeatAttempts + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        addStars(starsToAdd)
        incrementInteraction()
    }

    suspend fun recordQuizCorrect(wordId: String, starsToAdd: Int = 2) {
        val current = dao.getWordProgress(wordId) ?: WordProgressEntity(wordId = wordId)
        dao.upsertWordProgress(
            current.copy(
                quizCorrectCount = current.quizCorrectCount + 1,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        addStars(starsToAdd)
        incrementInteraction()
    }

    suspend fun recordSentenceCompleted(starsToAdd: Int = 2) {
        val settings = dao.getSettings() ?: ParentSettingsEntity()
        val updated = settings.copy(
            totalStars = settings.totalStars + starsToAdd,
            sentencesCompletedCount = settings.sentencesCompletedCount + 1
        )
        dao.upsertSettings(updated)
        checkAndUnlockRewards(updated.totalStars)
        incrementInteraction()
    }

    suspend fun recordStoryCompleted(starsToAdd: Int = 3) {
        val settings = dao.getSettings() ?: ParentSettingsEntity()
        val updated = settings.copy(
            totalStars = settings.totalStars + starsToAdd,
            storiesCompletedCount = settings.storiesCompletedCount + 1
        )
        dao.upsertSettings(updated)
        checkAndUnlockRewards(updated.totalStars)
        incrementInteraction()
    }

    suspend fun addStars(amount: Int) {
        if (amount <= 0) return
        val settings = dao.getSettings() ?: ParentSettingsEntity()
        val updated = settings.copy(totalStars = settings.totalStars + amount)
        dao.upsertSettings(updated)
        checkAndUnlockRewards(updated.totalStars)
    }

    private suspend fun checkAndUnlockRewards(totalStars: Int) {
        AppCatalog.stickers.forEach { sticker ->
            if (totalStars >= sticker.requiredStars) {
                dao.insertReward(UnlockedRewardEntity(rewardId = sticker.id))
            }
        }
    }

    suspend fun saveParentAudioPath(wordId: String, path: String?) {
        val current = dao.getWordProgress(wordId) ?: WordProgressEntity(wordId = wordId)
        // Clean up old file if replacing or clearing
        if (current.parentAudioPath != null && current.parentAudioPath != path) {
            runCatching { File(current.parentAudioPath).delete() }
        }
        dao.upsertWordProgress(current.copy(parentAudioPath = path))
    }

    suspend fun updateSettings(transform: (ParentSettingsEntity) -> ParentSettingsEntity) {
        val current = dao.getSettings() ?: ParentSettingsEntity()
        dao.upsertSettings(transform(current))
    }

    suspend fun addPlaySeconds(seconds: Int) {
        if (seconds <= 0) return
        val key = todayKey()
        val current = dao.getDailyUsage(key) ?: DailyUsageEntity(dateKey = key)
        dao.upsertDailyUsage(current.copy(secondsPlayed = current.secondsPlayed + seconds))
    }

    suspend fun resetTodayUsage() {
        val key = todayKey()
        val current = dao.getDailyUsage(key) ?: DailyUsageEntity(dateKey = key)
        dao.upsertDailyUsage(current.copy(secondsPlayed = 0))
    }

    private suspend fun incrementInteraction() {
        val key = todayKey()
        val current = dao.getDailyUsage(key) ?: DailyUsageEntity(dateKey = key)
        dao.upsertDailyUsage(current.copy(interactionsCount = current.interactionsCount + 1))
    }
}
