package com.example.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.DateUtils
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.SessionType
import com.example.domain.model.WEEKLY_SPLIT_SCHEDULE
import com.example.ui.AppUiState
import com.example.ui.components.AthleticKpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: AppUiState,
    onStartWorkout: (weekNumber: Int, sessionType: SessionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val athletic = LocalAthleticColors.current
    val next = state.nextScheduledSession
    val currentWeek = state.currentWeekEntity
    var showSessionPicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Greeting + Cycle Badge Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val firstName = state.profile.fullName.substringBefore(" ").ifBlank { "Freddy" }
                            Text(
                                text = "Ready to train, $firstName",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = state.profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "W${next.weekNumber}/12 • ${next.phaseName}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Top KPI 2x2 Grid (11/48 Sessions, 22.9% Adherence, 2 Perfect Weeks, 37 Remaining)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AthleticKpiTile(
                            label = "Sessions",
                            value = "${state.completedSessionsCount} / ${state.totalSessionsCount}",
                            subtitle = "12-Week Cycle",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Filled.FitnessCenter,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_sessions"),
                        )
                        AthleticKpiTile(
                            label = "Adherence",
                            value = String.format(Locale.US, "%.1f%%", state.overallAdherencePercent),
                            subtitle = "Target ≥ 85%",
                            accentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Filled.TrendingUp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_adherence"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AthleticKpiTile(
                            label = "Perfect Weeks",
                            value = state.perfectWeeksCount.toString(),
                            subtitle = "4/4 completed",
                            accentColor = athletic.success,
                            icon = Icons.Filled.EmojiEvents,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_perfect_weeks"),
                        )
                        AthleticKpiTile(
                            label = "Remaining",
                            value = state.remainingSessionsCount.toString(),
                            subtitle = "sessions left",
                            accentColor = athletic.warning,
                            icon = Icons.Filled.HourglassBottom,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_remaining"),
                        )
                    }
                }
            }

            // Highlighted Next Scheduled Workout Hero Card
            item {
                val isDeload = ProgramPeriodization.isDeloadWeek(next.weekNumber)
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.5.dp,
                        if (isDeload) athletic.deload.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        athletic.heroGradientStart,
                                        athletic.heroGradientEnd,
                                    )
                                )
                            )
                            .padding(20.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "NEXT SCHEDULED WORKOUT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDeload) athletic.deload else MaterialTheme.colorScheme.primary,
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = "${next.exercises.size} exercises • ${next.sessionType.estimatedMinutes}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Week ${next.weekNumber} • ${next.sessionType.dayOfWeek}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = "${next.sessionType.displayName}: ${next.sessionType.focusTitle}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${next.sessionType.muscleGroups} • Target ${ProgramPeriodization.targetRirForWeek(next.weekNumber)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            // Primary CTA + Pick Another Session
                            Button(
                                onClick = { onStartWorkout(next.weekNumber, next.sessionType) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("start_guided_workout_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Start Guided Workout",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            OutlinedButton(
                                onClick = { showSessionPicker = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_another_session_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pick Any Week or Session")
                            }
                        }
                    }
                }
            }

            // Mon-Sun Weekly Split Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Week ${next.weekNumber} Split Schedule",
                        subtitle = currentWeek?.observation ?: "4 training days • 3 recovery days",
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(WEEKLY_SPLIT_SCHEDULE) { day ->
                            val isDone = day.sessionType != null &&
                                (currentWeek?.isSessionDone(day.sessionType.code) == true)
                            val isNext = day.sessionType == next.sessionType
                            val borderColor = when {
                                isNext -> MaterialTheme.colorScheme.primary
                                isDone -> athletic.success.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val bgColor = when {
                                isNext -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                isDone -> athletic.successContainer.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .width(104.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .then(
                                        if (day.sessionType != null) {
                                            Modifier.clickable {
                                                onStartWorkout(next.weekNumber, day.sessionType)
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("split_day_${day.dayShort.lowercase(Locale.US)}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = day.dayShort.uppercase(Locale.US),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        when {
                                            isDone -> Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Completed",
                                                tint = athletic.success,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            isNext -> Icon(
                                                imageVector = Icons.Filled.HourglassBottom,
                                                contentDescription = "Up next",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            day.sessionType == null -> Icon(
                                                imageVector = Icons.Filled.SelfImprovement,
                                                contentDescription = "Recovery day",
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = day.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = day.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Session Exercise Preview
            item {
                SectionHeader(
                    title = "${next.sessionType.displayName} Lineup",
                    subtitle = "Week ${next.weekNumber} prescribed sets, loads & cues",
                )
            }

            items(next.exercises, key = { it.id }) { ex ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ex.orderIndex.toString(),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = ex.exerciseName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${ex.prescribedTargetLabel()}  •  Load: ${DateUtils.formatWeight(ex.loadKg)}  •  Rest ${ex.defaultRestSeconds}s",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = ex.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showSessionPicker) {
        SessionPickerBottomSheet(
            initialWeek = next.weekNumber,
            state = state,
            onDismiss = { showSessionPicker = false },
            onSelectSession = { wk, session ->
                showSessionPicker = false
                onStartWorkout(wk, session)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionPickerBottomSheet(
    initialWeek: Int,
    state: AppUiState,
    onDismiss: () -> Unit,
    onSelectSession: (Int, SessionType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedWeek by remember { mutableIntStateOf(initialWeek) }
    val weekEntity = state.weeks.firstOrNull { it.weekNumber == selectedWeek }
    val athletic = LocalAthleticColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Launch Any Workout Session",
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..12).toList()) { wk ->
                    FilterChip(
                        selected = selectedWeek == wk,
                        onClick = { selectedWeek = wk },
                        label = {
                            Text(
                                text = if (ProgramPeriodization.isDeloadWeek(wk)) "W$wk Deload" else "W$wk",
                                fontFamily = MonoFontFamily,
                            )
                        },
                    )
                }
            }

            Text(
                text = "Week $selectedWeek • ${ProgramPeriodization.phaseForWeek(selectedWeek)} (${ProgramPeriodization.targetRirForWeek(selectedWeek)})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )

            SessionType.entries.forEach { session ->
                val done = weekEntity?.isSessionDone(session.code) == true
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(
                        1.dp,
                        if (done) athletic.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectSession(selectedWeek, session) }
                        .testTag("pick_session_${selectedWeek}_${session.code}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${session.dayOfWeek} — ${session.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${session.focusTitle} • ${session.muscleGroups}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (done) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = athletic.success,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Start",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
