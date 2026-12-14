package com.example.pw8.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SubstationUnitEntity::class, TelemetryRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SubstationDatabase : RoomDatabase() {
    abstract fun substationDao(): SubstationDao

    companion object {
        @Volatile
        private var INSTANCE: SubstationDatabase? = null

        fun getDatabase(context: Context): SubstationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SubstationDatabase::class.java,
                    "substation_pw8_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}