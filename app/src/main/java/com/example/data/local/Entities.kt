package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.ProgressionStatus

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val email: String,
    val programName: String,
    val dynamicColorEnabled: Boolean = false,
    val darkThemeEnabled: Boolean = true,
)

@Entity(tableName = "weekly_adherence")
data class WeeklyAdherenceEntity(
    @PrimaryKey val weekNumber: Int,
    val phase: String,
    val startDate: String?,
    val upperADone: Boolean,
    val lowerADone: Boolean,
    val upperBDone: Boolean,
    val lowerBDone: Boolean,
    val observation: String,
) {
    val completedCount: Int
        get() = listOf(upperADone, lowerADone, upperBDone, lowerBDone).count { it }

    val adherencePercent: Float
        get() = (completedCount / 4f) * 100f

    val statusLabel: String
        get() = when (completedCount) {
            4 -> "Complete"
            0 -> "Pending"
            else -> "In Progress"
        }

    fun isSessionDone(sessionCode: String): Boolean = when (sessionCode) {
        "UPPER_A" -> upperADone
        "LOWER_A" -> lowerADone
        "UPPER_B" -> upperBDone
        "LOWER_B" -> lowerBDone
        else -> false
    }
}

@Entity(
    tableName = "exercise_logs",
    indices = [
        Index(value = ["weekNumber", "sessionType", "orderIndex"]),
        Index(value = ["sessionType", "exerciseName"]),
    ],
)
data class ExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekNumber: Int,
    val sessionType: String,
    val orderIndex: Int,
    val exerciseName: String,
    val exerciseType: String,
    val isPerLeg: Boolean,
    val isTimedSeconds: Boolean,
    val prescribedSets: Int,
    val minReps: Int,
    val maxReps: Int,
    val defaultRestSeconds: Int,
    val date: String?,
    val loadKg: Double,
    val set1: Int?,
    val set2: Int?,
    val set3: Int?,
    val set4: Int?,
    val restSeconds: Int,
    val rir: Int?,
    val notes: String,
    val isCompleted: Boolean,
) {
    fun activeSetValues(): List<Int?> = listOf(set1, set2, set3, set4).take(prescribedSets)

    val totalVolume: Int
        get() = activeSetValues().sumOf { it ?: 0 }

    val loggedSetsCount: Int
        get() = activeSetValues().count { (it ?: 0) > 0 }

    val progressionStatus: ProgressionStatus
        get() = ProgramPeriodization.computeProgressionStatus(
            weekNumber = weekNumber,
            prescribedSets = prescribedSets,
            maxReps = maxReps,
            setValues = listOf(set1, set2, set3, set4),
        )

    fun prescribedTargetLabel(): String {
        val unit = when {
            isTimedSeconds -> "sec"
            isPerLeg -> "reps/leg"
            else -> "reps"
        }
        return "$prescribedSets × $minReps–$maxReps $unit"
    }

    fun setRangeLabel(): String {
        val unit = when {
            isTimedSeconds -> "sec"
            isPerLeg -> "reps per leg"
            else -> "reps"
        }
        return "$minReps–$maxReps $unit"
    }
}

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weightKg: Double?,
    val waistCm: Double?,
    val chestCm: Double?,
    val upperArmCm: Double?,
    val thighCm: Double?,
    val notes: String = "",
)

@Entity(tableName = "equipment_items")
data class EquipmentItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val isChecked: Boolean,
)
