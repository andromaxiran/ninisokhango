package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NiniDao {
    @Query("SELECT * FROM word_progress")
    fun observeAllWordProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE wordId = :wordId")
    suspend fun getWordProgress(wordId: String): WordProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWordProgress(entity: WordProgressEntity)

    @Query("SELECT * FROM unlocked_rewards")
    fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReward(reward: UnlockedRewardEntity)

    @Query("SELECT * FROM parent_settings WHERE id = 1")
    fun observeSettings(): Flow<ParentSettingsEntity?>

    @Query("SELECT * FROM parent_settings WHERE id = 1")
    suspend fun getSettings(): ParentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: ParentSettingsEntity)

    @Query("SELECT * FROM daily_usage WHERE dateKey = :dateKey")
    fun observeDailyUsage(dateKey: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE dateKey = :dateKey")
    suspend fun getDailyUsage(dateKey: String): DailyUsageEntity?

    @Query("SELECT * FROM daily_usage ORDER BY dateKey DESC LIMIT 7")
    fun observeRecentUsage(): Flow<List<DailyUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyUsage(usage: DailyUsageEntity)

    @Query("DELETE FROM word_progress")
    suspend fun clearAllWordProgress()

    @Query("DELETE FROM unlocked_rewards")
    suspend fun clearAllRewards()

    @Query("DELETE FROM daily_usage")
    suspend fun clearAllUsage()
}
