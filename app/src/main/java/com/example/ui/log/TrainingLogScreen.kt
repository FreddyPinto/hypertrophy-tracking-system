package com.example.ui.log

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExerciseLogEntity
import com.example.data.local.WeeklyAdherenceEntity
import com.example.domain.model.DateUtils
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.ProgressionStatus
import com.example.domain.model.SessionType
import com.example.ui.AppUiState
import com.example.ui.components.AthleticKpiTile
import com.example.ui.components.ProgressionStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

private enum class LogTab(val label: String, val sessionType: SessionType?) {
    WEEKLY("Weekly Log", null),
    UPPER_A("Upper A", SessionType.UPPER_A),
    LOWER_A("Lower A", SessionType.LOWER_A),
    UPPER_B("Upper B", SessionType.UPPER_B),
    LOWER_B("Lower B", SessionType.LOWER_B),
}

@Composable
fun TrainingLogScreen(
    state: AppUiState,
    onToggleSessionAdherence: (Int, SessionType) -> Unit,
    onUpdateWeeklyObservation: (Int, String) -> Unit,
    onUpdateExerciseLog: (ExerciseLogEntity) -> Unit,
    onStartWorkout: (Int, SessionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(LogTab.WEEKLY) }
    var selectedWeekFilter by remember { mutableIntStateOf(0) } // 0 = All
    var editingLog by remember { mutableStateOf<ExerciseLogEntity?>(null) }
    var editingObservationWeek by remember { mutableStateOf<WeeklyAdherenceEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
        ) {
            // Header + Top Segmented Tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Training Log",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LogTab.entries) { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
                                selectedWeekFilter = 0
                            },
                            modifier = Modifier.testTag("log_tab_${tab.name.lowercase(Locale.US)}"),
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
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

            if (selectedTab == LogTab.WEEKLY) {
                WeeklyLogTabContent(
                    weeks = state.weeks,
                    onToggleSession = onToggleSessionAdherence,
                    onEditObservation = { editingObservationWeek = it },
                    onStartSession = onStartWorkout,
                )
            } else {
                val sessionType = selectedTab.sessionType ?: SessionType.UPPER_A
                val sessionLogs = remember(state.exerciseLogs, sessionType) {
                    state.exerciseLogs.filter { it.sessionType == sessionType.code }
                }
                RoutineLogTabContent(
                    sessionType = sessionType,
                    allRoutineLogs = sessionLogs,
                    selectedWeekFilter = selectedWeekFilter,
                    onWeekFilterChange = { selectedWeekFilter = it },
                    onEditLog = { editingLog = it },
                    onStartWorkout = onStartWorkout,
                )
            }
        }
    }

    editingLog?.let { log ->
        EditExerciseLogBottomSheet(
            log = log,
            onDismiss = { editingLog = null },
            onSave = { updated ->
                onUpdateExerciseLog(updated)
                editingLog = null
            },
        )
    }

    editingObservationWeek?.let { week ->
        var obsDraft by remember(week.weekNumber) { mutableStateOf(week.observation) }
        AlertDialog(
            onDismissRequest = { editingObservationWeek = null },
            title = { Text("Week ${week.weekNumber} Observation") },
            text = {
                OutlinedTextField(
                    value = obsDraft,
                    onValueChange = { obsDraft = it },
                    label = { Text("Weekly Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_obs_input"),
                    minLines = 2,
                    maxLines = 4,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateWeeklyObservation(week.weekNumber, obsDraft)
                        editingObservationWeek = null
                    },
                    modifier = Modifier.testTag("weekly_obs_save"),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingObservationWeek = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun WeeklyLogTabContent(
    weeks: List<WeeklyAdherenceEntity>,
    onToggleSession: (Int, SessionType) -> Unit,
    onEditObservation: (WeeklyAdherenceEntity) -> Unit,
    onStartSession: (Int, SessionType) -> Unit,
) {
    val athletic = LocalAthleticColors.current
    val upperACount = weeks.count { it.upperADone }
    val lowerACount = weeks.count { it.lowerADone }
    val upperBCount = weeks.count { it.upperBDone }
    val lowerBCount = weeks.count { it.lowerBDone }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Per-routine progress card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ROUTINE COMPLETION (12-WEEK TARGET)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RoutineProgressRow("Upper A (Strength)", upperACount, 12, MaterialTheme.colorScheme.primary)
                    RoutineProgressRow("Lower A (Quads & Glutes)", lowerACount, 12, MaterialTheme.colorScheme.secondary)
                    RoutineProgressRow("Upper B (Hypertrophy)", upperBCount, 12, athletic.success)
                    RoutineProgressRow("Lower B (Posterior & Core)", lowerBCount, 12, athletic.warning)
                }
            }
        }

        item {
            SectionHeader(
                title = "12-Week Adherence Table",
                subtitle = "Tap sessions to toggle completion or edit weekly notes",
            )
        }

        items(weeks, key = { it.weekNumber }) { week ->
            val isDeload = ProgramPeriodization.isDeloadWeek(week.weekNumber)
            val statusColor = when (week.statusLabel) {
                "Complete" -> athletic.success
                "In Progress" -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isDeload) athletic.deload.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Week ${week.weekNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isDeload) athletic.deloadContainer else MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = week.phase,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDeload) athletic.deload else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = week.startDate?.let { "Started $it" } ?: "Not started yet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${week.adherencePercent.toInt()}%",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = statusColor,
                            )
                            Text(
                                text = week.statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                            )
                        }
                    }

                    // 4 Session toggle buttons (48dp height touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SessionType.entries.forEach { session ->
                            val done = week.isSessionDone(session.code)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (done) athletic.successContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    1.dp,
                                    if (done) athletic.success.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { onToggleSession(week.weekNumber, session) }
                                    .testTag("week_${week.weekNumber}_toggle_${session.code}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = "${session.displayName} status",
                                        tint = if (done) athletic.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = when (session) {
                                            SessionType.UPPER_A -> "Up A"
                                            SessionType.LOWER_A -> "Lo A"
                                            SessionType.UPPER_B -> "Up B"
                                            SessionType.LOWER_B -> "Lo B"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done) athletic.onSuccessContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // Observation + edit + quick start next pending session in week
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = week.observation.ifBlank { "Add weekly observation..." },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { onEditObservation(week) },
                            modifier = Modifier.testTag("edit_obs_week_${week.weekNumber}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Week ${week.weekNumber} observation",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        val nextInWeek = SessionType.entries.firstOrNull { !week.isSessionDone(it.code) }
                        if (nextInWeek != null) {
                            IconButton(
                                onClick = { onStartSession(week.weekNumber, nextInWeek) },
                                modifier = Modifier.testTag("start_week_${week.weekNumber}_${nextInWeek.code}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Start Week ${week.weekNumber} ${nextInWeek.displayName}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun RoutineProgressRow(
    label: String,
    done: Int,
    total: Int,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "$done/$total",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
        LinearProgressIndicator(
            progress = { (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
private fun RoutineLogTabContent(
    sessionType: SessionType,
    allRoutineLogs: List<ExerciseLogEntity>,
    selectedWeekFilter: Int,
    onWeekFilterChange: (Int) -> Unit,
    onEditLog: (ExerciseLogEntity) -> Unit,
    onStartWorkout: (Int, SessionType) -> Unit,
) {
    val athletic = LocalAthleticColors.current
    val filteredLogs = remember(allRoutineLogs, selectedWeekFilter) {
        if (selectedWeekFilter == 0) allRoutineLogs else allRoutineLogs.filter { it.weekNumber == selectedWeekFilter }
    }

    val totalSetsLogged = filteredLogs.sumOf { it.loggedSetsCount }
    val totalVolume = filteredLogs.sumOf { it.totalVolume }
    val readyToIncrease = filteredLogs.count { it.progressionStatus == ProgressionStatus.INCREASE_LOAD }
    val rirs = filteredLogs.mapNotNull { it.rir }
    val avgRir = if (rirs.isNotEmpty()) String.format(Locale.US, "%.1f", rirs.average()) else "—"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Week filter chips (All, W1..W12)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedWeekFilter == 0,
                        onClick = { onWeekFilterChange(0) },
                        label = { Text("All") },
                    )
                }
                items((1..12).toList()) { wk ->
                    FilterChip(
                        selected = selectedWeekFilter == wk,
                        onClick = { onWeekFilterChange(wk) },
                        label = { Text("W$wk", fontFamily = MonoFontFamily) },
                    )
                }
            }
        }

        // 4 Summary KPI cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AthleticKpiTile(
                        label = "Sets Logged",
                        value = totalSetsLogged.toString(),
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    AthleticKpiTile(
                        label = "Total Volume",
                        value = totalVolume.toString(),
                        subtitle = if (sessionType == SessionType.LOWER_B) "reps + plank sec" else "reps",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AthleticKpiTile(
                        label = "Increase Load",
                        value = readyToIncrease.toString(),
                        subtitle = "rows unlocked",
                        accentColor = athletic.warning,
                        modifier = Modifier.weight(1f),
                    )
                    AthleticKpiTile(
                        label = "Avg RIR",
                        value = avgRir,
                        subtitle = "logged reserve",
                        accentColor = athletic.success,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Group exercise logs by week
        val groupedByWeek = filteredLogs.groupBy { it.weekNumber }
        groupedByWeek.forEach { (weekNum, rows) ->
            item(key = "header_${sessionType.code}_$weekNum") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Week $weekNum • ${ProgramPeriodization.phaseForWeek(weekNum)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        val sessionDate = rows.firstNotNullOfOrNull { it.date }
                        Text(
                            text = sessionDate?.let { "Logged $it" } ?: "Scheduled • Target ${ProgramPeriodization.targetRirForWeek(weekNum)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(
                        onClick = { onStartWorkout(weekNum, sessionType) },
                        modifier = Modifier.testTag("launch_log_${sessionType.code}_w$weekNum"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text("Start W$weekNum")
                    }
                }
            }

            items(rows, key = { it.id }) { log ->
                ExerciseLogCard(log = log, onClick = { onEditLog(log) })
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExerciseLogCard(
    log: ExerciseLogEntity,
    onClick: () -> Unit,
) {
    val sets = log.activeSetValues()
    val unit = if (log.isTimedSeconds) "s" else ""

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("exercise_log_card_${log.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${log.prescribedTargetLabel()}  •  ${log.date ?: "Pending"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                ProgressionStatusBadge(status = log.progressionStatus, compact = true)
            }

            // Metrics bar: Load, Sets 1..N, Total, Rest, RIR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniMonoCell(label = "LOAD", value = DateUtils.formatWeight(log.loadKg), modifier = Modifier.weight(1.1f))
                sets.forEachIndexed { idx, value ->
                    MiniMonoCell(
                        label = "S${idx + 1}",
                        value = value?.let { "$it$unit" } ?: "—",
                        modifier = Modifier.weight(0.75f),
                    )
                }
                MiniMonoCell(
                    label = "TOT",
                    value = if (log.totalVolume > 0) "${log.totalVolume}$unit" else "—",
                    highlight = log.totalVolume > 0,
                    modifier = Modifier.weight(0.95f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Rest: ${log.restSeconds}s   •   RIR: ${log.rir ?: "—"}",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "Tap to edit",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (log.notes.isNotBlank()) {
                Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MiniMonoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
