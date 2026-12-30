package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        WeeklyAdherenceEntity::class,
        ExerciseLogEntity::class,
        BodyMeasurementEntity::class,
        EquipmentItemEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HypertrophyDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weeklyAdherenceDao(): WeeklyAdherenceDao
    abstract fun exerciseLogDao(): ExerciseLogDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao
    abstract fun equipmentDao(): EquipmentDao

    companion object {
        @Volatile
        private var INSTANCE: HypertrophyDatabase? = null

        fun getInstance(context: Context): HypertrophyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HypertrophyDatabase::class.java,
                    "hypertrophy_12w.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
