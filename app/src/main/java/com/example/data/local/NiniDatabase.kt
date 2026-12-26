package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WordProgressEntity::class,
        UnlockedRewardEntity::class,
        ParentSettingsEntity::class,
        DailyUsageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NiniDatabase : RoomDatabase() {
    abstract fun niniDao(): NiniDao

    companion object {
        @Volatile
        private var INSTANCE: NiniDatabase? = null

        fun getInstance(context: Context): NiniDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NiniDatabase::class.java,
                    "nini_sokhango.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
