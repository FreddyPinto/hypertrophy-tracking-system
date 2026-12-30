package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.EquipmentItemEntity
import com.example.data.local.ExerciseLogEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeeklyAdherenceEntity
import com.example.data.repository.HypertrophyRepository
import com.example.data.seed.SeedData
import com.example.domain.model.NutritionTargets
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.SessionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NextScheduledSession(
    val weekNumber: Int,
    val phaseName: String,
    val sessionType: SessionType,
    val exercises: List<ExerciseLogEntity>,
)

data class AppUiState(
    val isReady: Boolean = false,
    val profile: UserProfileEntity = SeedData.initialProfile,
    val weeks: List<WeeklyAdherenceEntity> = emptyList(),
    val exerciseLogs: List<ExerciseLogEntity> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntity> = emptyList(),
    val equipmentItems: List<EquipmentItemEntity> = emptyList(),
) {
    val completedSessionsCount: Int
        get() = weeks.sumOf { it.completedCount }

    val totalSessionsCount: Int
        get() = (weeks.size * 4).coerceAtLeast(48)

    val remainingSessionsCount: Int
        get() = (totalSessionsCount - completedSessionsCount).coerceAtLeast(0)

    val overallAdherencePercent: Double
        get() = if (totalSessionsCount == 0) 0.0 else (completedSessionsCount.toDouble() / totalSessionsCount.toDouble()) * 100.0

    val perfectWeeksCount: Int
        get() = weeks.count { it.completedCount == 4 }

    val latestBodyWeightKg: Double
        get() = bodyMeasurements.firstOrNull { it.weightKg != null }?.weightKg ?: 62.0

    val nutritionTargets: NutritionTargets
        get() = NutritionTargets.calculate(latestBodyWeightKg)

    val nextScheduledSession: NextScheduledSession
        get() {
            val targetWeek = weeks.firstOrNull { it.completedCount < 4 } ?: weeks.lastOrNull()
            val weekNum = targetWeek?.weekNumber ?: 3
            val session = when {
                targetWeek == null -> SessionType.LOWER_B
                !targetWeek.upperADone -> SessionType.UPPER_A
                !targetWeek.lowerADone -> SessionType.LOWER_A
                !targetWeek.upperBDone -> SessionType.UPPER_B
                !targetWeek.lowerBDone -> SessionType.LOWER_B
                else -> SessionType.LOWER_B
            }
            val exercises = exerciseLogs.filter {
                it.weekNumber == weekNum && it.sessionType == session.code
            }.sortedBy { it.orderIndex }

            return NextScheduledSession(
                weekNumber = weekNum,
                phaseName = ProgramPeriodization.phaseForWeek(weekNum),
                sessionType = session,
                exercises = exercises,
            )
        }

    val currentWeekEntity: WeeklyAdherenceEntity?
        get() = weeks.firstOrNull { it.weekNumber == nextScheduledSession.weekNumber }
}

class MainAppViewModel(
    val repository: HypertrophyRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<AppUiState> = combine(
        repository.profile,
        repository.weeklyAdherence,
        repository.allExerciseLogs,
        repository.bodyMeasurements,
        repository.equipmentItems,
    ) { profile, weeks, logs, measurements, equipment ->
        AppUiState(
            isReady = weeks.isNotEmpty(),
            profile = profile ?: SeedData.initialProfile,
            weeks = weeks,
            exerciseLogs = logs,
            bodyMeasurements = measurements,
            equipmentItems = equipment,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(),
    )

    fun updateExerciseLog(log: ExerciseLogEntity) {
        viewModelScope.launch {
            repository.updateExerciseLog(log)
        }
    }

    fun toggleSessionAdherence(weekNumber: Int, sessionType: SessionType) {
        viewModelScope.launch {
            repository.toggleSessionAdherence(weekNumber, sessionType)
        }
    }

    fun updateWeeklyObservation(weekNumber: Int, observation: String) {
        viewModelScope.launch {
            repository.updateWeeklyObservation(weekNumber, observation)
        }
    }

    fun upsertBodyMeasurement(measurement: BodyMeasurementEntity) {
        viewModelScope.launch {
            repository.upsertBodyMeasurement(measurement)
        }
    }

    fun deleteBodyMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(id)
        }
    }

    fun setEquipmentChecked(id: Int, checked: Boolean) {
        viewModelScope.launch {
            repository.setEquipmentChecked(id, checked)
        }
    }

    fun updateThemePreferences(darkTheme: Boolean? = null, dynamicColor: Boolean? = null) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                darkThemeEnabled = darkTheme,
                dynamicColorEnabled = dynamicColor,
            )
        }
    }

    fun updateProfileIdentity(fullName: String, email: String) {
        viewModelScope.launch {
            repository.updateProfilePreferences(fullName = fullName, email = email)
        }
    }

    suspend fun buildBackupJson(): String = repository.exportBackupJson()

    suspend fun buildBackupCsv(): String = repository.exportBackupCsv()

    class Factory(private val repository: HypertrophyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainAppViewModel(repository) as T
        }
    }
}
