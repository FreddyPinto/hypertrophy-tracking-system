package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface WeeklyAdherenceDao {
    @Query("SELECT * FROM weekly_adherence ORDER BY weekNumber ASC")
    fun observeAllWeeks(): Flow<List<WeeklyAdherenceEntity>>

    @Query("SELECT * FROM weekly_adherence ORDER BY weekNumber ASC")
    suspend fun getAllWeeksOnce(): List<WeeklyAdherenceEntity>

    @Query("SELECT * FROM weekly_adherence WHERE weekNumber = :weekNumber")
    suspend fun getWeekOnce(weekNumber: Int): WeeklyAdherenceEntity?

    @Query("SELECT COUNT(*) FROM weekly_adherence")
    suspend fun countWeeks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(weeks: List<WeeklyAdherenceEntity>)

    @Update
    suspend fun updateWeek(week: WeeklyAdherenceEntity)
}

@Dao
interface ExerciseLogDao {
    @Query("SELECT * FROM exercise_logs ORDER BY weekNumber ASC, sessionType ASC, orderIndex ASC")
    fun observeAllLogs(): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs ORDER BY weekNumber ASC, sessionType ASC, orderIndex ASC")
    suspend fun getAllLogsOnce(): List<ExerciseLogEntity>

    @Query(
        "SELECT * FROM exercise_logs WHERE sessionType = :sessionType ORDER BY weekNumber ASC, orderIndex ASC"
    )
    fun observeBySessionType(sessionType: String): Flow<List<ExerciseLogEntity>>

    @Query(
        "SELECT * FROM exercise_logs WHERE weekNumber = :weekNumber AND sessionType = :sessionType ORDER BY orderIndex ASC"
    )
    suspend fun getSessionExercisesOnce(weekNumber: Int, sessionType: String): List<ExerciseLogEntity>

    @Query(
        "SELECT * FROM exercise_logs WHERE sessionType = :sessionType AND exerciseName = :exerciseName AND isCompleted = 1 AND weekNumber < :beforeWeek ORDER BY weekNumber DESC LIMIT 1"
    )
    suspend fun getPreviousCompletedLog(
        sessionType: String,
        exerciseName: String,
        beforeWeek: Int,
    ): ExerciseLogEntity?

    @Query(
        "SELECT * FROM exercise_logs WHERE exerciseName = :exerciseName AND isCompleted = 1 ORDER BY weekNumber DESC LIMIT 1"
    )
    suspend fun getLatestCompletedForExercise(exerciseName: String): ExerciseLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<ExerciseLogEntity>)

    @Update
    suspend fun updateLog(log: ExerciseLogEntity)
}

@Dao
interface BodyMeasurementDao {
    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC")
    fun observeAllMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY date ASC, id ASC")
    suspend fun getAllMeasurementsAscOnce(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(measurement: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment_items ORDER BY id ASC")
    fun observeEquipment(): Flow<List<EquipmentItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EquipmentItemEntity>)

    @Query("UPDATE equipment_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: Int, checked: Boolean)
}
