package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WordProgressEntity::class,
        UnlockedRewardEntity::class,
        ParentSettingsEntity::class,
        DailyUsageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NiniDatabase : RoomDatabase() {
    abstract fun niniDao(): NiniDao

    companion object {
        @Volatile
        private var INSTANCE: NiniDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE parent_settings ADD COLUMN bgMusicEnabled INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        fun getInstance(context: Context): NiniDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NiniDatabase::class.java,
                    "nini_sokhango.db"
                ).addMigrations(MIGRATION_1_2)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
