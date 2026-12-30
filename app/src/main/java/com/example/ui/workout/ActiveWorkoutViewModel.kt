package com.example.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExerciseLogEntity
import com.example.data.repository.HypertrophyRepository
import com.example.domain.model.DateUtils
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.ProgressionStatus
import com.example.domain.model.SessionType
import com.example.domain.model.WarmUpVideoSpec
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class WorkoutStage {
    LOADING,
    WARM_UP,
    POST_WARM_UP_REST,
    ACTIVE_SET,
    INTER_SET_REST,
    FINAL_SET_REST,
    WORKOUT_SUMMARY,
}

data class ActiveWorkoutUiState(
    val weekNumber: Int = 3,
    val sessionType: SessionType = SessionType.LOWER_B,
    val stage: WorkoutStage = WorkoutStage.LOADING,
    val warmUpVideo: WarmUpVideoSpec = WarmUpVideoSpec.forSession(SessionType.LOWER_B),
    val exercises: List<ExerciseLogEntity> = emptyList(),
    val previousLogsByOrder: Map<Int, ExerciseLogEntity> = emptyMap(),
    val currentExerciseIndex: Int = 0,
    val currentSetNumber: Int = 1,
    val sessionStartEpochMillis: Long = System.currentTimeMillis(),
    val sessionElapsedSeconds: Int = 0,

    // Warm-up optional 03:00 timer (wall-clock resilient)
    val warmUpTimerRunning: Boolean = false,
    val warmUpRemainingSeconds: Int = 180,
    val warmUpEndEpochMillis: Long? = null,

    // Rest countdown timer (wall-clock resilient: endTimeEpochMillis - System.currentTimeMillis())
    val restTotalSeconds: Int = 60,
    val restRemainingSeconds: Int = 60,
    val restEndEpochMillis: Long? = null,
    val restFinishedAlertFired: Boolean = false,

    // Timed set stopwatch (Plank support, wall-clock resilient)
    val holdTimerRunning: Boolean = false,
    val holdStartEpochMillis: Long? = null,
    val holdAccumulatedSeconds: Int = 0,
    val holdDisplaySeconds: Int = 0,

    // Inline logging draft inputs
    val draftLoadKg: Double = 0.0,
    val draftRepsOrSec: Int = 10,
    val draftRir: Int = 2,
    val draftNotes: String = "",
    val recordedSetsForCurrentExercise: List<Int> = emptyList(),

    // Summary stats
    val weeklyObservation: String = "",
    val summaryCompletedSets: Int = 0,
    val summaryTotalVolume: Int = 0,
    val summaryAvgRir: Double? = null,
    val summaryUnlockedLoadExercises: List<ExerciseLogEntity> = emptyList(),
) {
    val currentExercise: ExerciseLogEntity?
        get() = exercises.getOrNull(currentExerciseIndex)

    val nextExercise: ExerciseLogEntity?
        get() = exercises.getOrNull(currentExerciseIndex + 1)

    val previousLogForCurrent: ExerciseLogEntity?
        get() = currentExercise?.let { previousLogsByOrder[it.orderIndex] }

    val targetRirLabel: String
        get() = ProgramPeriodization.targetRirForWeek(weekNumber)

    val phaseName: String
        get() = ProgramPeriodization.phaseForWeek(weekNumber)

    fun liveProgressionPreview(): ProgressionStatus {
        val ex = currentExercise ?: return ProgressionStatus.PENDING
        val combined = recordedSetsForCurrentExercise + draftRepsOrSec
        return ProgramPeriodization.computeProgressionStatus(
            weekNumber = weekNumber,
            prescribedSets = ex.prescribedSets,
            maxReps = ex.maxReps,
            setValues = combined,
        )
    }
}

sealed interface WorkoutEffect {
    data object TimerZeroAlert : WorkoutEffect
    data object SessionSavedExit : WorkoutEffect
}

class ActiveWorkoutViewModel(
    private val repository: HypertrophyRepository,
    private val weekNumber: Int,
    private val sessionType: SessionType,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ActiveWorkoutUiState(
            weekNumber = weekNumber,
            sessionType = sessionType,
            warmUpVideo = WarmUpVideoSpec.forSession(sessionType),
        )
    )
    val uiState: StateFlow<ActiveWorkoutUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<WorkoutEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<WorkoutEffect> = _effects.asSharedFlow()

    private var tickerJob: Job? = null

    init {
        loadSession()
        startWallClockTicker()
    }

    private fun loadSession() {
        viewModelScope.launch {
            val exercises = repository.getSessionExercises(weekNumber, sessionType)
            val prevMap = mutableMapOf<Int, ExerciseLogEntity>()
            val isDeload = ProgramPeriodization.isDeloadWeek(weekNumber)

            for (ex in exercises) {
                val prev = repository.getPreviousCompletedLog(sessionType, ex.exerciseName, weekNumber)
                if (prev != null) {
                    prevMap[ex.orderIndex] = prev
                }
            }

            val weekRow = repository.getWeekOnce(weekNumber)
            val firstEx = exercises.firstOrNull()
            val initialLoad = when {
                firstEx == null -> 0.0
                firstEx.isCompleted -> firstEx.loadKg
                isDeload -> 0.0
                else -> prevMap[firstEx.orderIndex]?.loadKg ?: firstEx.loadKg
            }

            _uiState.update {
                it.copy(
                    stage = WorkoutStage.WARM_UP,
                    exercises = exercises,
                    previousLogsByOrder = prevMap,
                    currentExerciseIndex = 0,
                    currentSetNumber = 1,
                    sessionStartEpochMillis = System.currentTimeMillis(),
                    draftLoadKg = initialLoad,
                    draftRir = if (isDeload) 3 else 2,
                    draftNotes = firstEx?.notes.orEmpty(),
                    weeklyObservation = weekRow?.observation.orEmpty(),
                )
            }
        }
    }

    private fun startWallClockTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val current = _uiState.value

                var shouldEmitTimerAlert = false
                var shouldAutoAdvancePostWarmUp = false

                val elapsedSession = ((now - current.sessionStartEpochMillis) / 1000L).toInt().coerceAtLeast(0)

                // Warm-up optional timer update
                var warmUpRem = current.warmUpRemainingSeconds
                var warmUpRunning = current.warmUpTimerRunning
                var warmUpEnd = current.warmUpEndEpochMillis
                if (warmUpRunning && warmUpEnd != null) {
                    val rem = ((warmUpEnd - now + 999L) / 1000L).toInt().coerceAtLeast(0)
                    warmUpRem = rem
                    if (rem == 0) {
                        warmUpRunning = false
                        warmUpEnd = null
                        shouldEmitTimerAlert = true
                    }
                }

                // Rest countdown timer update
                var restRem = current.restRemainingSeconds
                var restAlertFired = current.restFinishedAlertFired
                if (current.restEndEpochMillis != null &&
                    (current.stage == WorkoutStage.POST_WARM_UP_REST ||
                        current.stage == WorkoutStage.INTER_SET_REST ||
                        current.stage == WorkoutStage.FINAL_SET_REST)
                ) {
                    val rem = ((current.restEndEpochMillis - now + 999L) / 1000L).toInt().coerceAtLeast(0)
                    restRem = rem
                    if (rem == 0 && !restAlertFired) {
                        restAlertFired = true
                        shouldEmitTimerAlert = true
                        if (current.stage == WorkoutStage.POST_WARM_UP_REST) {
                            shouldAutoAdvancePostWarmUp = true
                        }
                    }
                }

                // Timed set hold stopwatch (Plank)
                var holdDisplay = current.holdDisplaySeconds
                if (current.holdTimerRunning && current.holdStartEpochMillis != null) {
                    val runningSecs = ((now - current.holdStartEpochMillis) / 1000L).toInt().coerceAtLeast(0)
                    holdDisplay = current.holdAccumulatedSeconds + runningSecs
                }

                if (elapsedSession != current.sessionElapsedSeconds ||
                    warmUpRem != current.warmUpRemainingSeconds ||
                    warmUpRunning != current.warmUpTimerRunning ||
                    restRem != current.restRemainingSeconds ||
                    restAlertFired != current.restFinishedAlertFired ||
                    holdDisplay != current.holdDisplaySeconds
                ) {
                    _uiState.update { state ->
                        state.copy(
                            sessionElapsedSeconds = elapsedSession,
                            warmUpRemainingSeconds = warmUpRem,
                            warmUpTimerRunning = warmUpRunning,
                            warmUpEndEpochMillis = warmUpEnd,
                            restRemainingSeconds = restRem,
                            restFinishedAlertFired = restAlertFired,
                            holdDisplaySeconds = holdDisplay,
                        )
                    }
                }

                if (shouldEmitTimerAlert) {
                    _effects.tryEmit(WorkoutEffect.TimerZeroAlert)
                }
                if (shouldAutoAdvancePostWarmUp) {
                    startActiveSetFromPostWarmUp()
                }

                delay(250L)
            }
        }
    }

    // ---- Step 1: Warm-Up Controls ----

    fun toggleWarmUpTimer() {
        _uiState.update { state ->
            if (state.warmUpTimerRunning) {
                state.copy(warmUpTimerRunning = false, warmUpEndEpochMillis = null)
            } else {
                val secs = if (state.warmUpRemainingSeconds <= 0) 180 else state.warmUpRemainingSeconds
                state.copy(
                    warmUpTimerRunning = true,
                    warmUpRemainingSeconds = secs,
                    warmUpEndEpochMillis = System.currentTimeMillis() + secs * 1000L,
                )
            }
        }
    }

    fun resetWarmUpTimer() {
        _uiState.update {
            it.copy(
                warmUpTimerRunning = false,
                warmUpRemainingSeconds = 180,
                warmUpEndEpochMillis = null,
            )
        }
    }

    fun completeWarmUp() {
        val now = System.currentTimeMillis()
        val transitionSeconds = 60
        _uiState.update { state ->
            val firstEx = state.exercises.firstOrNull()
            val prev = firstEx?.let { state.previousLogsByOrder[it.orderIndex] }
            val isDeload = ProgramPeriodization.isDeloadWeek(weekNumber)
            val suggestedLoad = when {
                firstEx == null -> 0.0
                firstEx.isCompleted -> firstEx.loadKg
                isDeload -> 0.0
                else -> prev?.loadKg ?: firstEx.loadKg
            }
            state.copy(
                stage = WorkoutStage.POST_WARM_UP_REST,
                warmUpTimerRunning = false,
                warmUpEndEpochMillis = null,
                restTotalSeconds = transitionSeconds,
                restRemainingSeconds = transitionSeconds,
                restEndEpochMillis = now + transitionSeconds * 1000L,
                restFinishedAlertFired = false,
                draftLoadKg = suggestedLoad,
            )
        }
    }

    // ---- Rest Controls (Shared across PostWarmUp, InterSet, FinalSet) ----

    fun adjustRestSeconds(deltaSeconds: Int) {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val baseRemaining = if (state.restEndEpochMillis != null) {
                ((state.restEndEpochMillis - now + 999L) / 1000L).toInt().coerceAtLeast(0)
            } else {
                state.restRemainingSeconds
            }
            val newRemaining = (baseRemaining + deltaSeconds).coerceAtLeast(0)
            val newTotal = maxOf(state.restTotalSeconds, newRemaining).coerceAtLeast(15)
            state.copy(
                restTotalSeconds = newTotal,
                restRemainingSeconds = newRemaining,
                restEndEpochMillis = if (newRemaining > 0) now + newRemaining * 1000L else now,
                restFinishedAlertFired = newRemaining == 0,
            )
        }
    }

    fun skipRest() {
        when (_uiState.value.stage) {
            WorkoutStage.POST_WARM_UP_REST -> startActiveSetFromPostWarmUp()
            WorkoutStage.INTER_SET_REST, WorkoutStage.FINAL_SET_REST -> {
                _uiState.update {
                    it.copy(
                        restRemainingSeconds = 0,
                        restEndEpochMillis = null,
                        restFinishedAlertFired = true,
                    )
                }
            }
            else -> Unit
        }
    }

    fun startActiveSetFromPostWarmUp() {
        _uiState.update { state ->
            val ex = state.currentExercise ?: return@update state
            state.copy(
                stage = WorkoutStage.ACTIVE_SET,
                currentSetNumber = 1,
                restEndEpochMillis = null,
                recordedSetsForCurrentExercise = emptyList(),
                holdTimerRunning = false,
                holdStartEpochMillis = null,
                holdAccumulatedSeconds = 0,
                holdDisplaySeconds = 0,
                draftNotes = ex.notes,
            )
        }
    }

    // ---- Step 3: Active Set & Timed Plank Controls ----

    fun toggleHoldTimer() {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            if (state.holdTimerRunning) {
                val running = state.holdStartEpochMillis?.let { ((now - it) / 1000L).toInt().coerceAtLeast(0) } ?: 0
                val total = state.holdAccumulatedSeconds + running
                state.copy(
                    holdTimerRunning = false,
                    holdStartEpochMillis = null,
                    holdAccumulatedSeconds = total,
                    holdDisplaySeconds = total,
                )
            } else {
                state.copy(
                    holdTimerRunning = true,
                    holdStartEpochMillis = now,
                )
            }
        }
    }

    fun resetHoldTimer() {
        _uiState.update {
            it.copy(
                holdTimerRunning = false,
                holdStartEpochMillis = null,
                holdAccumulatedSeconds = 0,
                holdDisplaySeconds = 0,
            )
        }
    }

    fun finishCurrentSet() {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val ex = state.currentExercise ?: return@update state
            val prev = state.previousLogForCurrent
            val setIndex = state.currentSetNumber - 1

            // Compute final elapsed seconds if Plank hold timer was running
            val holdElapsed = if (state.holdTimerRunning && state.holdStartEpochMillis != null) {
                state.holdAccumulatedSeconds + ((now - state.holdStartEpochMillis) / 1000L).toInt().coerceAtLeast(0)
            } else {
                state.holdDisplaySeconds
            }

            val existingValueForSet = ex.activeSetValues().getOrNull(setIndex)
            val prevValueForSet = prev?.activeSetValues()?.getOrNull(setIndex)
            val suggestedRepsOrSec = when {
                ex.isTimedSeconds && holdElapsed > 0 -> holdElapsed
                existingValueForSet != null && existingValueForSet > 0 -> existingValueForSet
                prevValueForSet != null && prevValueForSet > 0 -> prevValueForSet
                else -> ex.maxReps
            }

            val restDur = (prev?.restSeconds ?: ex.restSeconds).takeIf { it > 0 } ?: ex.defaultRestSeconds
            val isFinalSet = state.currentSetNumber >= ex.prescribedSets
            val defaultRir = ex.rir ?: if (ProgramPeriodization.isDeloadWeek(weekNumber)) 3 else 2

            state.copy(
                stage = if (isFinalSet) WorkoutStage.FINAL_SET_REST else WorkoutStage.INTER_SET_REST,
                holdTimerRunning = false,
                holdStartEpochMillis = null,
                holdAccumulatedSeconds = 0,
                holdDisplaySeconds = 0,
                restTotalSeconds = restDur,
                restRemainingSeconds = restDur,
                restEndEpochMillis = now + restDur * 1000L,
                restFinishedAlertFired = false,
                draftRepsOrSec = suggestedRepsOrSec,
                draftRir = defaultRir,
                draftNotes = state.draftNotes.ifBlank { ex.notes },
            )
        }
    }

    // ---- Draft Input Mutators ----

    fun updateDraftLoad(loadKg: Double) {
        _uiState.update { it.copy(draftLoadKg = loadKg.coerceIn(0.0, 250.0)) }
    }

    fun updateDraftReps(reps: Int) {
        _uiState.update { it.copy(draftRepsOrSec = reps.coerceIn(0, 999)) }
    }

    fun updateDraftRir(rir: Int) {
        _uiState.update { it.copy(draftRir = rir.coerceIn(0, 4)) }
    }

    fun updateDraftNotes(notes: String) {
        _uiState.update { it.copy(draftNotes = notes) }
    }

    fun updateWeeklyObservation(obs: String) {
        _uiState.update { it.copy(weeklyObservation = obs) }
    }

    // ---- Step 4A: Save Inter-Set Rep Log & Start Next Set ----

    fun saveInterSetAndStartNextSet() {
        val state = _uiState.value
        val ex = state.currentExercise ?: return
        val newRecorded = state.recordedSetsForCurrentExercise + state.draftRepsOrSec
        val updatedEntity = applySetsToEntity(
            entity = ex,
            recordedSets = newRecorded,
            loadKg = state.draftLoadKg,
            restSeconds = state.restTotalSeconds,
            rir = ex.rir,
            notes = ex.notes,
            markCompleted = false,
        )

        viewModelScope.launch {
            repository.updateExerciseLog(updatedEntity)
            val updatedList = state.exercises.toMutableList().apply {
                set(state.currentExerciseIndex, updatedEntity)
            }
            _uiState.update {
                it.copy(
                    exercises = updatedList,
                    recordedSetsForCurrentExercise = newRecorded,
                    currentSetNumber = it.currentSetNumber + 1,
                    stage = WorkoutStage.ACTIVE_SET,
                    restEndEpochMillis = null,
                    holdTimerRunning = false,
                    holdStartEpochMillis = null,
                    holdAccumulatedSeconds = 0,
                    holdDisplaySeconds = 0,
                )
            }
        }
    }

    // ---- Step 4B: Save Final Set + RIR + Notes & Advance to Next Exercise or Summary ----

    fun saveFinalSetAndAdvance() {
        val state = _uiState.value
        val ex = state.currentExercise ?: return
        val fullSets = state.recordedSetsForCurrentExercise + state.draftRepsOrSec
        val updatedEntity = applySetsToEntity(
            entity = ex,
            recordedSets = fullSets,
            loadKg = state.draftLoadKg,
            restSeconds = state.restTotalSeconds,
            rir = state.draftRir,
            notes = state.draftNotes.ifBlank { ex.notes },
            markCompleted = true,
        )

        viewModelScope.launch {
            repository.updateExerciseLog(updatedEntity)
            val updatedList = state.exercises.toMutableList().apply {
                set(state.currentExerciseIndex, updatedEntity)
            }

            val nextIndex = state.currentExerciseIndex + 1
            if (nextIndex < updatedList.size) {
                val nextEx = updatedList[nextIndex]
                val prevNext = state.previousLogsByOrder[nextEx.orderIndex]
                val isDeload = ProgramPeriodization.isDeloadWeek(weekNumber)
                val nextLoad = when {
                    nextEx.isCompleted -> nextEx.loadKg
                    isDeload -> 0.0
                    else -> prevNext?.loadKg ?: nextEx.loadKg
                }
                _uiState.update {
                    it.copy(
                        exercises = updatedList,
                        currentExerciseIndex = nextIndex,
                        currentSetNumber = 1,
                        recordedSetsForCurrentExercise = emptyList(),
                        stage = WorkoutStage.ACTIVE_SET,
                        restEndEpochMillis = null,
                        draftLoadKg = nextLoad,
                        draftRir = if (isDeload) 3 else 2,
                        draftNotes = nextEx.notes,
                        holdTimerRunning = false,
                        holdStartEpochMillis = null,
                        holdAccumulatedSeconds = 0,
                        holdDisplaySeconds = 0,
                    )
                }
            } else {
                // Entire workout completed! Mark weekly adherence and transition to summary.
                repository.markSessionCompleted(
                    weekNumber = weekNumber,
                    sessionType = sessionType,
                    observationOverride = state.weeklyObservation,
                )
                val totalSets = updatedList.sumOf { it.loggedSetsCount }
                val totalVol = updatedList.sumOf { it.totalVolume }
                val rirs = updatedList.mapNotNull { it.rir }
                val avgRir = if (rirs.isNotEmpty()) rirs.average() else null
                val unlocked = updatedList.filter { it.progressionStatus == ProgressionStatus.INCREASE_LOAD }

                _uiState.update {
                    it.copy(
                        exercises = updatedList,
                        stage = WorkoutStage.WORKOUT_SUMMARY,
                        restEndEpochMillis = null,
                        summaryCompletedSets = totalSets,
                        summaryTotalVolume = totalVol,
                        summaryAvgRir = avgRir,
                        summaryUnlockedLoadExercises = unlocked,
                    )
                }
            }
        }
    }

    fun finishSummaryAndExit() {
        val obs = _uiState.value.weeklyObservation
        viewModelScope.launch {
            repository.markSessionCompleted(
                weekNumber = weekNumber,
                sessionType = sessionType,
                observationOverride = obs,
            )
            _effects.emit(WorkoutEffect.SessionSavedExit)
        }
    }

    private fun applySetsToEntity(
        entity: ExerciseLogEntity,
        recordedSets: List<Int>,
        loadKg: Double,
        restSeconds: Int,
        rir: Int?,
        notes: String,
        markCompleted: Boolean,
    ): ExerciseLogEntity {
        return entity.copy(
            date = DateUtils.todayIso(),
            loadKg = loadKg,
            set1 = recordedSets.getOrNull(0) ?: entity.set1,
            set2 = if (entity.prescribedSets >= 2) recordedSets.getOrNull(1) ?: entity.set2 else null,
            set3 = if (entity.prescribedSets >= 3) recordedSets.getOrNull(2) ?: entity.set3 else null,
            set4 = if (entity.prescribedSets >= 4) recordedSets.getOrNull(3) ?: entity.set4 else null,
            restSeconds = restSeconds,
            rir = rir,
            notes = notes,
            isCompleted = markCompleted || entity.isCompleted,
        )
    }

    class Factory(
        private val repository: HypertrophyRepository,
        private val weekNumber: Int,
        private val sessionType: SessionType,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ActiveWorkoutViewModel(repository, weekNumber, sessionType) as T
        }
    }
}
