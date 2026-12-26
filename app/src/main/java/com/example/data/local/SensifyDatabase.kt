package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SensitivityProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SensifyDatabase : RoomDatabase() {
    abstract fun profileDao(): SensitivityProfileDao

    companion object {
        @Volatile
        private var INSTANCE: SensifyDatabase? = null

        fun getInstance(context: Context): SensifyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SensifyDatabase::class.java,
                    "sensify_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
