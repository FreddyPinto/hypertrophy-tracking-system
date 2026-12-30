package com.example.ui.guide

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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.DateUtils
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.ProgressionStatus
import com.example.domain.model.SessionType
import com.example.ui.AppUiState
import com.example.ui.components.AthleticKpiTile
import com.example.ui.components.AthleticLineChart
import com.example.ui.components.ChartDataPoint
import com.example.ui.components.ProgressionStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun GuideAnalyticsScreen(
    state: AppUiState,
    onEquipmentCheckedChange: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val athletic = LocalAthleticColors.current
    val nutrition = state.nutritionTargets

    // Distinct exercise names across the program
    val exerciseNames = remember(state.exerciseLogs) {
        state.exerciseLogs
            .map { it.exerciseName }
            .distinct()
    }
    var selectedExercise by remember(exerciseNames) {
        mutableStateOf(
            exerciseNames.firstOrNull { it == "Backpack Romanian deadlifts" }
                ?: exerciseNames.firstOrNull()
                ?: "Weighted or decline push-ups"
        )
    }

    val matchingLoggedRows = remember(state.exerciseLogs, selectedExercise) {
        state.exerciseLogs
            .filter { it.exerciseName == selectedExercise && (it.isCompleted || it.totalVolume > 0) }
            .sortedWith(compareBy({ it.weekNumber }, { it.date ?: "" }))
    }

    val isTimedExercise = matchingLoggedRows.firstOrNull()?.isTimedSeconds == true
    val chartPoints = remember(matchingLoggedRows) {
        matchingLoggedRows.map { row ->
            val sessionTag = when (SessionType.fromCode(row.sessionType)) {
                SessionType.UPPER_A -> "UA"
                SessionType.LOWER_A -> "LA"
                SessionType.UPPER_B -> "UB"
                SessionType.LOWER_B -> "LB"
            }
            ChartDataPoint(
                label = "W${row.weekNumber} $sessionTag",
                value = row.totalVolume.toFloat(),
                secondaryValue = row.loadKg.toFloat(),
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Guide & Analytics",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Volume & load progression, hypertrophy nutrition, and program rules",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 1. Exercise Progression Analytics Chart
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Exercise Progression",
                            subtitle = "Total volume & backpack load across weeks",
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(exerciseNames) { name ->
                                FilterChip(
                                    selected = selectedExercise == name,
                                    onClick = { selectedExercise = name },
                                    modifier = Modifier.testTag("chart_ex_${name.lowercase(Locale.US).replace(" ", "_")}"),
                                    label = { Text(name, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            }
                        }

                        AthleticLineChart(
                            points = chartPoints,
                            unit = if (isTimedExercise) "sec" else "reps",
                            lineColor = MaterialTheme.colorScheme.primary,
                            secondaryColor = athletic.warning,
                            secondaryUnit = "kg",
                            emptyMessage = "Complete a session with $selectedExercise to see volume and load progression.",
                        )

                        if (matchingLoggedRows.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            matchingLoggedRows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "W${row.weekNumber} • ${SessionType.fromCode(row.sessionType).displayName} (${row.date ?: "—"})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${DateUtils.formatWeight(row.loadKg)}  •  Vol: ${row.totalVolume}${if (row.isTimedSeconds) "s" else " reps"}  •  RIR ${row.rir ?: "—"}",
                                            fontFamily = MonoFontFamily,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    ProgressionStatusBadge(status = row.progressionStatus, compact = true)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Dynamic Hypertrophy Nutrition Calculator
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Hypertrophy Nutrition",
                            subtitle = "Synced to latest Profile weight: ${DateUtils.formatDecimal(nutrition.bodyWeightKg)} kg",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AthleticKpiTile(
                                label = "Min Protein",
                                value = "${DateUtils.formatDecimal(nutrition.minProteinGrams)}g",
                                subtitle = "1.6 g/kg/day",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                            )
                            AthleticKpiTile(
                                label = "Optimal",
                                value = "${DateUtils.formatDecimal(nutrition.optimalProteinGrams)}g",
                                subtitle = "1.8 g/kg/day",
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            AthleticKpiTile(
                                label = "Max Eff.",
                                value = "${DateUtils.formatDecimal(nutrition.maxProteinGrams)}g",
                                subtitle = "2.2 g/kg/day",
                                accentColor = athletic.warning,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AthleticKpiTile(
                                label = "Hydration",
                                value = "${DateUtils.formatDecimal(nutrition.hydrationLiters)} L",
                                subtitle = "35–40 ml/kg/day",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                icon = Icons.Filled.WaterDrop,
                                modifier = Modifier.weight(1f),
                            )
                            AthleticKpiTile(
                                label = "Surplus",
                                value = "+150–300",
                                subtitle = "kcal/day lean gain",
                                accentColor = athletic.success,
                                icon = Icons.Filled.LocalFireDepartment,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Restaurant,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Meal Distribution: ${nutrition.mealDistribution}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bedtime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Sleep Recovery Target: ${nutrition.sleepRecommendation}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Double Progression & Periodization Guide
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Double Progression & RIR Rules",
                            subtitle = "Exact 12-week overload methodology",
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ProgressionStatus.INCREASE_LOAD,
                                ProgressionStatus.PROGRESS_REPS,
                                ProgressionStatus.ACTIVE_DELOAD,
                            ).forEach { status ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ProgressionStatusBadge(status = status, compact = true)
                                    Text(
                                        text = status.guidance,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "12-WEEK PERIODIZATION BLOCKS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        ProgramPeriodization.allPhases.forEach { phase ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (phase.isDeload) athletic.deloadContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${phase.weeksLabel} • ${phase.phaseName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (phase.isDeload) athletic.deload else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = phase.targetRirLabel,
                                            fontFamily = MonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Text(
                                        text = "${phase.objective} — ${phase.volumeRule}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Interactive 6-Item Home Equipment Checklist
            item {
                val checkedCount = state.equipmentItems.count { it.isChecked }
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionHeader(
                            title = "Home Equipment Checklist",
                            subtitle = "$checkedCount of ${state.equipmentItems.size} essentials ready",
                        )

                        state.equipmentItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEquipmentCheckedChange(item.id, !item.isChecked) }
                                    .padding(vertical = 4.dp)
                                    .testTag("equipment_row_${item.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { onEquipmentCheckedChange(item.id, it) },
                                    modifier = Modifier.testTag("equipment_checkbox_${item.id}"),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
}
