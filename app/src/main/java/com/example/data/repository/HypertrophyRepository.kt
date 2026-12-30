package com.example.data.repository

import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.EquipmentItemEntity
import com.example.data.local.ExerciseLogEntity
import com.example.data.local.HypertrophyDatabase
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeeklyAdherenceEntity
import com.example.data.seed.SeedData
import com.example.domain.model.DateUtils
import com.example.domain.model.SessionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HypertrophyRepository(private val database: HypertrophyDatabase) {

    private val profileDao = database.userProfileDao()
    private val adherenceDao = database.weeklyAdherenceDao()
    private val exerciseLogDao = database.exerciseLogDao()
    private val measurementDao = database.bodyMeasurementDao()
    private val equipmentDao = database.equipmentDao()

    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    val profile: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val weeklyAdherence: Flow<List<WeeklyAdherenceEntity>> = adherenceDao.observeAllWeeks()
    val allExerciseLogs: Flow<List<ExerciseLogEntity>> = exerciseLogDao.observeAllLogs()
    val bodyMeasurements: Flow<List<BodyMeasurementEntity>> = measurementDao.observeAllMeasurements()
    val equipmentItems: Flow<List<EquipmentItemEntity>> = equipmentDao.observeEquipment()

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            if (adherenceDao.countWeeks() == 0) {
                profileDao.upsertProfile(SeedData.initialProfile)
                adherenceDao.insertAll(SeedData.initialWeeklyAdherence)
                exerciseLogDao.insertAll(SeedData.buildAllExerciseLogs())
                SeedData.initialBodyMeasurements.forEach { measurementDao.upsertMeasurement(it) }
                equipmentDao.insertAll(SeedData.initialEquipment)
            }
            seeded = true
        }
    }

    suspend fun getSessionExercises(weekNumber: Int, sessionType: SessionType): List<ExerciseLogEntity> {
        ensureSeeded()
        return exerciseLogDao.getSessionExercisesOnce(weekNumber, sessionType.code)
    }

    suspend fun getPreviousCompletedLog(
        sessionType: SessionType,
        exerciseName: String,
        beforeWeek: Int,
    ): ExerciseLogEntity? {
        return exerciseLogDao.getPreviousCompletedLog(sessionType.code, exerciseName, beforeWeek)
    }

    suspend fun getWeekOnce(weekNumber: Int): WeeklyAdherenceEntity? {
        return adherenceDao.getWeekOnce(weekNumber)
    }

    suspend fun updateExerciseLog(log: ExerciseLogEntity) {
        exerciseLogDao.updateLog(log)
    }

    suspend fun updateWeeklyAdherence(week: WeeklyAdherenceEntity) {
        adherenceDao.updateWeek(week)
    }

    suspend fun markSessionCompleted(
        weekNumber: Int,
        sessionType: SessionType,
        observationOverride: String? = null,
    ) {
        val current = adherenceDao.getWeekOnce(weekNumber) ?: return
        val updated = current.copy(
            startDate = current.startDate ?: DateUtils.todayIso(),
            upperADone = if (sessionType == SessionType.UPPER_A) true else current.upperADone,
            lowerADone = if (sessionType == SessionType.LOWER_A) true else current.lowerADone,
            upperBDone = if (sessionType == SessionType.UPPER_B) true else current.upperBDone,
            lowerBDone = if (sessionType == SessionType.LOWER_B) true else current.lowerBDone,
            observation = observationOverride?.takeIf { it.isNotBlank() } ?: current.observation,
        )
        adherenceDao.updateWeek(updated)
    }

    suspend fun toggleSessionAdherence(weekNumber: Int, sessionType: SessionType) {
        val current = adherenceDao.getWeekOnce(weekNumber) ?: return
        val updated = when (sessionType) {
            SessionType.UPPER_A -> current.copy(
                upperADone = !current.upperADone,
                startDate = current.startDate ?: if (!current.upperADone) DateUtils.todayIso() else null,
            )
            SessionType.LOWER_A -> current.copy(
                lowerADone = !current.lowerADone,
                startDate = current.startDate ?: if (!current.lowerADone) DateUtils.todayIso() else null,
            )
            SessionType.UPPER_B -> current.copy(
                upperBDone = !current.upperBDone,
                startDate = current.startDate ?: if (!current.upperBDone) DateUtils.todayIso() else null,
            )
            SessionType.LOWER_B -> current.copy(
                lowerBDone = !current.lowerBDone,
                startDate = current.startDate ?: if (!current.lowerBDone) DateUtils.todayIso() else null,
            )
        }
        adherenceDao.updateWeek(updated)
    }

    suspend fun updateWeeklyObservation(weekNumber: Int, observation: String) {
        val current = adherenceDao.getWeekOnce(weekNumber) ?: return
        adherenceDao.updateWeek(current.copy(observation = observation))
    }

    suspend fun upsertBodyMeasurement(measurement: BodyMeasurementEntity) {
        measurementDao.upsertMeasurement(measurement)
    }

    suspend fun deleteBodyMeasurement(id: Long) {
        measurementDao.deleteById(id)
    }

    suspend fun setEquipmentChecked(id: Int, checked: Boolean) {
        equipmentDao.setChecked(id, checked)
    }

    suspend fun updateProfilePreferences(
        fullName: String? = null,
        email: String? = null,
        darkThemeEnabled: Boolean? = null,
        dynamicColorEnabled: Boolean? = null,
    ) {
        val current = profileDao.getProfileOnce() ?: SeedData.initialProfile
        profileDao.upsertProfile(
            current.copy(
                fullName = fullName ?: current.fullName,
                email = email ?: current.email,
                darkThemeEnabled = darkThemeEnabled ?: current.darkThemeEnabled,
                dynamicColorEnabled = dynamicColorEnabled ?: current.dynamicColorEnabled,
            )
        )
    }

    suspend fun exportBackupJson(): String {
        ensureSeeded()
        val profile = profileDao.getProfileOnce() ?: SeedData.initialProfile
        val weeks = adherenceDao.getAllWeeksOnce()
        val logs = exerciseLogDao.getAllLogsOnce()
        val measurements = measurementDao.getAllMeasurementsAscOnce()

        fun esc(v: String): String =
            v.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"exportedAt\": \"${DateUtils.todayIso()}\",\n")
        sb.append("  \"profile\": {\n")
        sb.append("    \"fullName\": \"${esc(profile.fullName)}\",\n")
        sb.append("    \"email\": \"${esc(profile.email)}\",\n")
        sb.append("    \"program\": \"${esc(profile.programName)}\"\n")
        sb.append("  },\n")
        sb.append("  \"bodyMeasurements\": [\n")
        measurements.forEachIndexed { i, m ->
            sb.append("    {\"date\": \"${esc(m.date)}\", \"weightKg\": ${m.weightKg}, \"waistCm\": ${m.waistCm}, \"chestCm\": ${m.chestCm}, \"upperArmCm\": ${m.upperArmCm}, \"thighCm\": ${m.thighCm}, \"notes\": \"${esc(m.notes)}\"}")
            sb.append(if (i < measurements.lastIndex) ",\n" else "\n")
        }
        sb.append("  ],\n")
        sb.append("  \"weeklyAdherence\": [\n")
        weeks.forEachIndexed { i, w ->
            sb.append("    {\"week\": ${w.weekNumber}, \"phase\": \"${esc(w.phase)}\", \"startDate\": ${w.startDate?.let { "\"$it\"" } ?: "null"}, \"upperA\": ${w.upperADone}, \"lowerA\": ${w.lowerADone}, \"upperB\": ${w.upperBDone}, \"lowerB\": ${w.lowerBDone}, \"observation\": \"${esc(w.observation)}\"}")
            sb.append(if (i < weeks.lastIndex) ",\n" else "\n")
        }
        sb.append("  ],\n")
        sb.append("  \"completedExerciseLogs\": [\n")
        val completed = logs.filter { it.isCompleted || it.totalVolume > 0 }
        completed.forEachIndexed { i, l ->
            sb.append("    {\"week\": ${l.weekNumber}, \"session\": \"${l.sessionType}\", \"date\": ${l.date?.let { "\"$it\"" } ?: "null"}, \"exercise\": \"${esc(l.exerciseName)}\", \"loadKg\": ${l.loadKg}, \"sets\": [${l.set1}, ${l.set2}, ${l.set3}, ${l.set4}], \"total\": ${l.totalVolume}, \"restSec\": ${l.restSeconds}, \"rir\": ${l.rir}, \"status\": \"${l.progressionStatus.label}\", \"notes\": \"${esc(l.notes)}\"}")
            sb.append(if (i < completed.lastIndex) ",\n" else "\n")
        }
        sb.append("  ]\n")
        sb.append("}")
        return sb.toString()
    }

    suspend fun exportBackupCsv(): String {
        ensureSeeded()
        val logs = exerciseLogDao.getAllLogsOnce().filter { it.isCompleted || it.totalVolume > 0 }
        val measurements = measurementDao.getAllMeasurementsAscOnce()

        fun csvCell(s: String): String = "\"${s.replace("\"", "\"\"")}\""

        val sb = StringBuilder()
        sb.append("SECTION,Week,Session,Date,Exercise,LoadKg,Set1,Set2,Set3,Set4,Total,RestSec,RIR,ProgressionStatus,Notes\n")
        for (l in logs) {
            sb.append(
                listOf(
                    "WORKOUT",
                    l.weekNumber.toString(),
                    l.sessionType,
                    l.date ?: "",
                    csvCell(l.exerciseName),
                    l.loadKg.toString(),
                    l.set1?.toString() ?: "",
                    l.set2?.toString() ?: "",
                    l.set3?.toString() ?: "",
                    l.set4?.toString() ?: "",
                    l.totalVolume.toString(),
                    l.restSeconds.toString(),
                    l.rir?.toString() ?: "",
                    csvCell(l.progressionStatus.label),
                    csvCell(l.notes),
                ).joinToString(",")
            )
            sb.append("\n")
        }
        sb.append("\nSECTION,Date,WeightKg,WaistCm,ChestCm,UpperArmCm,ThighCm,Notes\n")
        for (m in measurements) {
            sb.append(
                listOf(
                    "BODY_MEASUREMENT",
                    m.date,
                    m.weightKg?.toString() ?: "",
                    m.waistCm?.toString() ?: "",
                    m.chestCm?.toString() ?: "",
                    m.upperArmCm?.toString() ?: "",
                    m.thighCm?.toString() ?: "",
                    csvCell(m.notes),
                ).joinToString(",")
            )
            sb.append("\n")
        }
        return sb.toString()
    }
}
