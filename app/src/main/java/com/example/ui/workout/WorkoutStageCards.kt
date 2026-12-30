package com.example.ui.workout

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.ExerciseLogEntity
import com.example.domain.model.DateUtils
import com.example.ui.components.AthleticKpiTile
import com.example.ui.components.IntStepperControl
import com.example.ui.components.LoadStepperControl
import com.example.ui.components.ProgressionStatusBadge
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WarmUpStageContent(
    state: ActiveWorkoutUiState,
    onToggleWarmUpTimer: () -> Unit,
    onResetWarmUpTimer: () -> Unit,
    onCompleteWarmUp: () -> Unit,
) {
    val context = LocalContext.current
    val video = state.warmUpVideo

    val webView = remember(video.embedUrl) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            loadUrl(video.embedUrl)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.onPause()
            webView.stopLoading()
            webView.destroy()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Stage label + title
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "STEP 1 • AUTO-MATCHED WARM-UP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Text(
                    text = video.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = if (state.sessionType.isUpperBody) {
                        "Matched for ${state.sessionType.displayName} (${state.sessionType.focusTitle}). Mobilize shoulders, thoracic spine, and elbows before loading."
                    } else {
                        "Matched for ${state.sessionType.displayName} (${state.sessionType.focusTitle}). Activate hips, glutes, knees, and ankles before your first working set."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Embedded YouTube WebView (16:9)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.youtubeUrl))
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_youtube_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open in YouTube App")
                }
            }
        }

        // Optional 03:00 Warm-Up Timer Card
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "OPTIONAL WARM-UP TIMER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = DateUtils.formatDurationSeconds(state.warmUpRemainingSeconds),
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onResetWarmUpTimer,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("warmup_timer_reset"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Reset warm-up timer",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Button(
                        onClick = onToggleWarmUpTimer,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("warmup_timer_toggle"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                    ) {
                        Icon(
                            imageVector = if (state.warmUpTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.warmUpTimerRunning) "Pause" else "Start")
                    }
                }
            }
        }

        // Complete Warm-Up Primary CTA
        Button(
            onClick = onCompleteWarmUp,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("complete_warmup_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Complete Warm-Up",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun RestCountdownRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    label: String,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    skipLabel: String = "Skip Rest",
) {
    val progress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val ringColor = if (remainingSeconds == 0) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (remainingSeconds == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (remainingSeconds == 0) "REST COMPLETE • READY!" else label.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = ringColor,
            )

            Box(
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = DateUtils.formatDurationSeconds(remainingSeconds),
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "of ${DateUtils.formatDurationSeconds(totalSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onAdjustRest(-15) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rest_minus_15"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("-15s", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onAdjustRest(15) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rest_plus_15"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("+15s", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSkipRest,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("rest_skip_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(skipLabel, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun PostWarmUpRestContent(
    state: ActiveWorkoutUiState,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onLoadChange: (Double) -> Unit,
    onStartExercise: () -> Unit,
) {
    val firstEx = state.currentExercise
    val prev = state.previousLogForCurrent

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RestCountdownRing(
            remainingSeconds = state.restRemainingSeconds,
            totalSeconds = state.restTotalSeconds,
            label = "Post-Warm-Up Transition Rest",
            onAdjustRest = onAdjustRest,
            onSkipRest = onSkipRest,
            skipLabel = "Skip Rest",
        )

        if (firstEx != null) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "UP NEXT • EXERCISE 1 OF ${state.exercises.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = firstEx.exerciseName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${firstEx.prescribedTargetLabel()}  •  Target ${state.targetRirLabel}",
                        fontFamily = MonoFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = firstEx.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (prev != null) {
                        PreviousSessionBanner(prev = prev)
                    }

                    LoadStepperControl(
                        label = "Confirm Today's Backpack Load (kg)",
                        loadKg = state.draftLoadKg,
                        onLoadChange = onLoadChange,
                        stepKg = 2.0,
                        testTagPrefix = "post_warmup_load",
                    )
                }
            }
        }

        Button(
            onClick = onStartExercise,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_exercise_1_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Start Set 1 Now",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
fun ActiveSetStageContent(
    state: ActiveWorkoutUiState,
    onToggleHoldTimer: () -> Unit,
    onResetHoldTimer: () -> Unit,
    onLoadChange: (Double) -> Unit,
    onFinishSet: () -> Unit,
) {
    val ex = state.currentExercise ?: return
    val prev = state.previousLogForCurrent

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "SET ${state.currentSetNumber} OF ${ex.prescribedSets}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = ex.exerciseType.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = ex.exerciseName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AthleticKpiTile(
                        label = "Target",
                        value = ex.setRangeLabel(),
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    AthleticKpiTile(
                        label = "Target RIR",
                        value = state.targetRirLabel,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(0.85f),
                    )
                }

                // Current load quick tweak
                LoadStepperControl(
                    label = "Active Backpack Load (kg)",
                    loadKg = state.draftLoadKg,
                    onLoadChange = onLoadChange,
                    stepKg = 2.0,
                    testTagPrefix = "active_set_load",
                )

                // Integrated Timed Set Stopwatch for Plank
                if (ex.isTimedSeconds) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "TIMED PLANK HOLD (${ex.minReps}–${ex.maxReps}s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Text(
                                text = DateUtils.formatDurationSeconds(state.holdDisplaySeconds),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onResetHoldTimer,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("plank_reset_button"),
                                    shape = MaterialTheme.shapes.medium,
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Reset plank timer")
                                }
                                Button(
                                    onClick = onToggleHoldTimer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("plank_toggle_button"),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = if (state.holdTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (state.holdTimerRunning) "Stop Hold" else "Start Hold Timer")
                                }
                            }
                        }
                    }
                }

                // Coaching cue
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "FORM & COACHING CUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = ex.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (prev != null) {
                    PreviousSessionBanner(prev = prev)
                }

                if (state.recordedSetsForCurrentExercise.isNotEmpty()) {
                    val unit = if (ex.isTimedSeconds) "s" else "reps"
                    Text(
                        text = "Completed so far: " + state.recordedSetsForCurrentExercise
                            .mapIndexed { i, r -> "S${i + 1}: $r$unit" }
                            .joinToString("  •  "),
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Button(
            onClick = onFinishSet,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("finish_set_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Finish Set ${state.currentSetNumber} & Rest",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
        }
    }
}

@Composable
fun InterSetRestStageContent(
    state: ActiveWorkoutUiState,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onRepsChange: (Int) -> Unit,
    onLoadChange: (Double) -> Unit,
    onSaveAndStartNextSet: () -> Unit,
) {
    val ex = state.currentExercise ?: return
    val unit = if (ex.isTimedSeconds) "sec" else "reps"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RestCountdownRing(
            remainingSeconds = state.restRemainingSeconds,
            totalSeconds = state.restTotalSeconds,
            label = "Inter-Set Rest • Next: Set ${state.currentSetNumber + 1}",
            onAdjustRest = onAdjustRest,
            onSkipRest = onSkipRest,
        )

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Log Set ${state.currentSetNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Target: ${ex.setRangeLabel()}",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                IntStepperControl(
                    label = if (ex.isTimedSeconds) "Completed Hold (seconds)" else "Completed Repetitions",
                    value = state.draftRepsOrSec,
                    unitLabel = unit,
                    onValueChange = onRepsChange,
                    minValue = 0,
                    maxValue = 300,
                    step = if (ex.isTimedSeconds) 5 else 1,
                    testTagPrefix = "inter_set_reps",
                )

                LoadStepperControl(
                    label = "Load / Backpack Weight (kg)",
                    loadKg = state.draftLoadKg,
                    onLoadChange = onLoadChange,
                    stepKg = 2.0,
                    testTagPrefix = "inter_set_load",
                )
            }
        }

        Button(
            onClick = onSaveAndStartNextSet,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("start_next_set_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Start Set ${state.currentSetNumber + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinalSetRestStageContent(
    state: ActiveWorkoutUiState,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onRepsChange: (Int) -> Unit,
    onLoadChange: (Double) -> Unit,
    onRirChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveAndAdvance: () -> Unit,
) {
    val ex = state.currentExercise ?: return
    val nextEx = state.nextExercise
    val unit = if (ex.isTimedSeconds) "sec" else "reps"
    val liveStatus = state.liveProgressionPreview()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RestCountdownRing(
            remainingSeconds = state.restRemainingSeconds,
            totalSeconds = state.restTotalSeconds,
            label = if (nextEx != null) {
                "Rest Before Next Exercise"
            } else {
                "Final Exercise Recovery"
            },
            onAdjustRest = onAdjustRest,
            onSkipRest = onSkipRest,
        )

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FINAL SET WRAP-UP (SET ${state.currentSetNumber} OF ${ex.prescribedSets})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = ex.exerciseName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    ProgressionStatusBadge(status = liveStatus)
                }

                Text(
                    text = liveStatus.guidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                IntStepperControl(
                    label = if (ex.isTimedSeconds) "Final Set Hold (seconds)" else "Final Set Repetitions",
                    value = state.draftRepsOrSec,
                    unitLabel = unit,
                    onValueChange = onRepsChange,
                    minValue = 0,
                    maxValue = 300,
                    step = if (ex.isTimedSeconds) 5 else 1,
                    testTagPrefix = "final_set_reps",
                )

                LoadStepperControl(
                    label = "Load / Backpack Weight (kg)",
                    loadKg = state.draftLoadKg,
                    onLoadChange = onLoadChange,
                    stepKg = 2.0,
                    testTagPrefix = "final_set_load",
                )

                // RIR quick-select chips (0..4)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "RIR (Reps in Reserve) • Target ${state.targetRirLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        (0..4).forEach { rir ->
                            FilterChip(
                                selected = state.draftRir == rir,
                                onClick = { onRirChange(rir) },
                                modifier = Modifier.testTag("rir_chip_$rir"),
                                label = {
                                    Text(
                                        text = "$rir RIR",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }
                }

                // Technical notes / comments
                OutlinedTextField(
                    value = state.draftNotes,
                    onValueChange = onNotesChange,
                    label = { Text("Comments & Technical Notes") },
                    placeholder = { Text(ex.notes) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("final_set_notes_input"),
                    minLines = 2,
                    maxLines = 4,
                    shape = MaterialTheme.shapes.medium,
                )
            }
        }

        Button(
            onClick = onSaveAndAdvance,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("advance_next_exercise_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = if (nextEx != null) {
                    "Start Next Exercise: ${nextEx.exerciseName}"
                } else {
                    "Finish & Save Workout"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (nextEx != null) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.CheckCircle,
                contentDescription = null,
            )
        }
    }
}

@Composable
fun WorkoutSummaryStageContent(
    state: ActiveWorkoutUiState,
    onObservationChange: (String) -> Unit,
    onDoneExit: () -> Unit,
) {
    val athletic = LocalAthleticColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Workout complete",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Workout Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Week ${state.weekNumber} • ${state.sessionType.displayName} (${state.sessionType.focusTitle}) marked complete in your 12-Week Adherence Log.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // KPI 2x2 Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AthleticKpiTile(
                label = "Duration",
                value = DateUtils.formatDurationSeconds(state.sessionElapsedSeconds),
                accentColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            AthleticKpiTile(
                label = "Sets Logged",
                value = state.summaryCompletedSets.toString(),
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AthleticKpiTile(
                label = "Total Volume",
                value = state.summaryTotalVolume.toString(),
                subtitle = "reps / sec",
                accentColor = athletic.success,
                modifier = Modifier.weight(1f),
            )
            AthleticKpiTile(
                label = "Avg Actual RIR",
                value = state.summaryAvgRir?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                subtitle = "Target ${state.targetRirLabel}",
                accentColor = athletic.warning,
                modifier = Modifier.weight(1f),
            )
        }

        // Exercises that unlocked Increase Load!
        if (state.summaryUnlockedLoadExercises.isNotEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = athletic.warningContainer,
                border = BorderStroke(1.dp, athletic.warning.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = athletic.warning,
                        )
                        Text(
                            text = "Increase Load Unlocked for Next Week!",
                            style = MaterialTheme.typography.titleMedium,
                            color = athletic.onWarningContainer,
                        )
                    }
                    state.summaryUnlockedLoadExercises.forEach { ex ->
                        Text(
                            text = "• ${ex.exerciseName} (current: ${DateUtils.formatWeight(ex.loadKg)})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = athletic.onWarningContainer,
                        )
                    }
                }
            }
        }

        // Optional Weekly Observation note
        OutlinedTextField(
            value = state.weeklyObservation,
            onValueChange = onObservationChange,
            label = { Text("Week ${state.weekNumber} Observation (Optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("summary_observation_input"),
            minLines = 2,
            maxLines = 4,
            shape = MaterialTheme.shapes.medium,
        )

        Button(
            onClick = onDoneExit,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("summary_done_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "Save & Return to Dashboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun PreviousSessionBanner(prev: ExerciseLogEntity) {
    val setsStr = prev.activeSetValues().mapNotNull { it }.joinToString(" / ")
    val unit = if (prev.isTimedSeconds) "s" else ""
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "PREV W${prev.weekNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = "${DateUtils.formatWeight(prev.loadKg)}  •  $setsStr$unit  •  RIR ${prev.rir ?: "—"}",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
