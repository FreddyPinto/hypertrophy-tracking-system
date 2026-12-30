package com.example.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.HypertrophyRepository
import com.example.domain.model.DateUtils
import com.example.domain.model.SessionType
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    repository: HypertrophyRepository,
    weekNumber: Int,
    sessionType: SessionType,
    onExit: () -> Unit,
) {
    val viewModel: ActiveWorkoutViewModel = viewModel(
        key = "workout_${weekNumber}_${sessionType.code}",
        factory = ActiveWorkoutViewModel.Factory(repository, weekNumber, sessionType),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                WorkoutEffect.TimerZeroAlert -> WorkoutAlertFeedback.triggerTimerComplete(context)
                WorkoutEffect.SessionSavedExit -> onExit()
            }
        }
    }

    BackHandler(enabled = state.stage != WorkoutStage.WORKOUT_SUMMARY) {
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Leave Active Workout?") },
            text = {
                Text("Any sets you have already logged are saved in your Training Log. You can resume this session anytime.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    },
                    modifier = Modifier.testTag("confirm_exit_workout"),
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Keep Training")
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Week ${state.weekNumber} • ${state.sessionType.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${state.phaseName}  •  ${DateUtils.formatDurationSeconds(state.sessionElapsedSeconds)}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (state.stage == WorkoutStage.WORKOUT_SUMMARY) {
                                viewModel.finishSummaryAndExit()
                            } else {
                                showExitConfirm = true
                            }
                        },
                        modifier = Modifier.testTag("workout_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close active workout",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (state.stage == WorkoutStage.LOADING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val totalExercises = state.exercises.size.coerceAtLeast(1)
        val overallProgress = when (state.stage) {
            WorkoutStage.WARM_UP -> 0.05f
            WorkoutStage.POST_WARM_UP_REST -> 0.1f
            WorkoutStage.WORKOUT_SUMMARY -> 1f
            else -> ((state.currentExerciseIndex.toFloat() + 0.5f) / totalExercises.toFloat()).coerceIn(0.12f, 0.98f)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Exercise progress bar header
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = when (state.stage) {
                                WorkoutStage.WARM_UP -> "Warm-Up"
                                WorkoutStage.POST_WARM_UP_REST -> "Transition to Exercise 1"
                                WorkoutStage.WORKOUT_SUMMARY -> "Session Complete"
                                else -> "Exercise ${state.currentExerciseIndex + 1} of $totalExercises"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${(overallProgress * 100).toInt()}%",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { overallProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }

                when (state.stage) {
                    WorkoutStage.WARM_UP -> WarmUpStageContent(
                        state = state,
                        onToggleWarmUpTimer = viewModel::toggleWarmUpTimer,
                        onResetWarmUpTimer = viewModel::resetWarmUpTimer,
                        onCompleteWarmUp = viewModel::completeWarmUp,
                    )
                    WorkoutStage.POST_WARM_UP_REST -> PostWarmUpRestContent(
                        state = state,
                        onAdjustRest = viewModel::adjustRestSeconds,
                        onSkipRest = viewModel::skipRest,
                        onLoadChange = viewModel::updateDraftLoad,
                        onStartExercise = viewModel::startActiveSetFromPostWarmUp,
                    )
                    WorkoutStage.ACTIVE_SET -> ActiveSetStageContent(
                        state = state,
                        onToggleHoldTimer = viewModel::toggleHoldTimer,
                        onResetHoldTimer = viewModel::resetHoldTimer,
                        onLoadChange = viewModel::updateDraftLoad,
                        onFinishSet = viewModel::finishCurrentSet,
                    )
                    WorkoutStage.INTER_SET_REST -> InterSetRestStageContent(
                        state = state,
                        onAdjustRest = viewModel::adjustRestSeconds,
                        onSkipRest = viewModel::skipRest,
                        onRepsChange = viewModel::updateDraftReps,
                        onLoadChange = viewModel::updateDraftLoad,
                        onSaveAndStartNextSet = viewModel::saveInterSetAndStartNextSet,
                    )
                    WorkoutStage.FINAL_SET_REST -> FinalSetRestStageContent(
                        state = state,
                        onAdjustRest = viewModel::adjustRestSeconds,
                        onSkipRest = viewModel::skipRest,
                        onRepsChange = viewModel::updateDraftReps,
                        onLoadChange = viewModel::updateDraftLoad,
                        onRirChange = viewModel::updateDraftRir,
                        onNotesChange = viewModel::updateDraftNotes,
                        onSaveAndAdvance = viewModel::saveFinalSetAndAdvance,
                    )
                    WorkoutStage.WORKOUT_SUMMARY -> WorkoutSummaryStageContent(
                        state = state,
                        onObservationChange = viewModel::updateWeeklyObservation,
                        onDoneExit = viewModel::finishSummaryAndExit,
                    )
                    WorkoutStage.LOADING -> Unit
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
