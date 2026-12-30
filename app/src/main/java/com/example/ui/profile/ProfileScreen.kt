package com.example.ui.profile

import android.content.Intent
import android.os.Build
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BodyMeasurementEntity
import com.example.domain.model.BodyMetricType
import com.example.domain.model.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.AthleticLineChart
import com.example.ui.components.ChartDataPoint
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ProfileScreen(
    state: AppUiState,
    onUpsertMeasurement: (BodyMeasurementEntity) -> Unit,
    onDeleteMeasurement: (Long) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onBuildBackupJson: suspend () -> String,
    onBuildBackupCsv: suspend () -> String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val athletic = LocalAthleticColors.current

    var selectedMetric by remember { mutableStateOf(BodyMetricType.WEIGHT) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingMeasurement by remember { mutableStateOf<BodyMeasurementEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<BodyMeasurementEntity?>(null) }

    // Chronological ascending list for delta and trend chart
    val chronological = remember(state.bodyMeasurements) {
        state.bodyMeasurements.sortedWith(compareBy({ it.date }, { it.id }))
    }

    fun metricExtractor(m: BodyMeasurementEntity, type: BodyMetricType): Double? = when (type) {
        BodyMetricType.WEIGHT -> m.weightKg
        BodyMetricType.WAIST -> m.waistCm
        BodyMetricType.CHEST -> m.chestCm
        BodyMetricType.UPPER_ARM -> m.upperArmCm
        BodyMetricType.THIGH -> m.thighCm
    }

    fun latestAndDelta(type: BodyMetricType): Pair<Double?, Double?> {
        val values = chronological.mapNotNull { metricExtractor(it, type) }
        if (values.isEmpty()) return null to null
        val latest = values.last()
        val delta = if (values.size >= 2) latest - values.first() else null
        return latest to delta
    }

    val chartPoints = remember(chronological, selectedMetric) {
        chronological.mapNotNull { m ->
            val v = metricExtractor(m, selectedMetric) ?: return@mapNotNull null
            val shortDate = if (m.date.length >= 10) m.date.substring(5) else m.date
            ChartDataPoint(label = shortDate, value = v.toFloat())
        }
    }

    fun shareExport(subject: String, mimeType: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, subject))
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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. User Profile Header Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val initials = state.profile.fullName
                            .split(" ")
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .take(2)
                            .joinToString("")
                            .ifBlank { "FP" }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = state.profile.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = state.profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = "${state.profile.programName} • Metric (kg, cm, sec)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 2. Current Metrics Summary Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Body Weight & Measurements",
                        subtitle = "Track hypertrophy lean mass & circumferences",
                        trailing = {
                            Button(
                                onClick = {
                                    editingMeasurement = null
                                    showEditorSheet = true
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("add_measurement_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log")
                            }
                        },
                    )

                    val (wt, wtDelta) = latestAndDelta(BodyMetricType.WEIGHT)
                    val (waist, waistDelta) = latestAndDelta(BodyMetricType.WAIST)
                    val (chest, chestDelta) = latestAndDelta(BodyMetricType.CHEST)
                    val (arm, armDelta) = latestAndDelta(BodyMetricType.UPPER_ARM)
                    val (thigh, thighDelta) = latestAndDelta(BodyMetricType.THIGH)

                    // Weight full-width highlight card
                    BodyMetricCard(
                        metric = BodyMetricType.WEIGHT,
                        latest = wt,
                        delta = wtDelta,
                        selected = selectedMetric == BodyMetricType.WEIGHT,
                        onClick = { selectedMetric = BodyMetricType.WEIGHT },
                        modifier = Modifier.fillMaxWidth(),
                        isPrimaryHero = true,
                    )

                    // 2x2 Circumference Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BodyMetricCard(
                            metric = BodyMetricType.WAIST,
                            latest = waist,
                            delta = waistDelta,
                            selected = selectedMetric == BodyMetricType.WAIST,
                            onClick = { selectedMetric = BodyMetricType.WAIST },
                            modifier = Modifier.weight(1f),
                        )
                        BodyMetricCard(
                            metric = BodyMetricType.CHEST,
                            latest = chest,
                            delta = chestDelta,
                            selected = selectedMetric == BodyMetricType.CHEST,
                            onClick = { selectedMetric = BodyMetricType.CHEST },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BodyMetricCard(
                            metric = BodyMetricType.UPPER_ARM,
                            latest = arm,
                            delta = armDelta,
                            selected = selectedMetric == BodyMetricType.UPPER_ARM,
                            onClick = { selectedMetric = BodyMetricType.UPPER_ARM },
                            modifier = Modifier.weight(1f),
                        )
                        BodyMetricCard(
                            metric = BodyMetricType.THIGH,
                            latest = thigh,
                            delta = thighDelta,
                            selected = selectedMetric == BodyMetricType.THIGH,
                            onClick = { selectedMetric = BodyMetricType.THIGH },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 3. Interactive Trend Chart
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
                        Text(
                            text = "${selectedMetric.label} Trend (${selectedMetric.unit})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(BodyMetricType.entries) { metric ->
                                FilterChip(
                                    selected = selectedMetric == metric,
                                    onClick = { selectedMetric = metric },
                                    modifier = Modifier.testTag("metric_chip_${metric.name.lowercase(Locale.US)}"),
                                    label = { Text(metric.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            }
                        }

                        AthleticLineChart(
                            points = chartPoints,
                            unit = selectedMetric.unit,
                            lineColor = MaterialTheme.colorScheme.secondary,
                            emptyMessage = "No ${selectedMetric.label.lowercase(Locale.US)} entries yet. Tap Log to record your baseline.",
                        )
                    }
                }
            }

            // 4. Measurement History List
            item {
                SectionHeader(
                    title = "Measurement History",
                    subtitle = "${state.bodyMeasurements.size} logged check-in(s)",
                )
            }

            items(state.bodyMeasurements, key = { it.id }) { m ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            editingMeasurement = m
                            showEditorSheet = true
                        }
                        .testTag("measurement_row_${m.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = m.date,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            val summaryParts = buildList {
                                m.weightKg?.let { add("Wt ${DateUtils.formatDecimal(it)}kg") }
                                m.waistCm?.let { add("Waist ${DateUtils.formatDecimal(it)}cm") }
                                m.chestCm?.let { add("Chest ${DateUtils.formatDecimal(it)}cm") }
                                m.upperArmCm?.let { add("Arm ${DateUtils.formatDecimal(it)}cm") }
                                m.thighCm?.let { add("Thigh ${DateUtils.formatDecimal(it)}cm") }
                            }
                            Text(
                                text = summaryParts.joinToString("  •  "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (m.notes.isNotBlank()) {
                                Text(
                                    text = m.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    editingMeasurement = m
                                    showEditorSheet = true
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit measurement",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            IconButton(
                                onClick = { pendingDelete = m },
                                modifier = Modifier.testTag("delete_measurement_${m.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete measurement",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 5. Display & Appearance Preferences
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Appearance",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark-First Athletic Theme", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "High-contrast obsidian surfaces for gym readability",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.profile.darkThemeEnabled,
                                onCheckedChange = onToggleDarkTheme,
                                modifier = Modifier.testTag("dark_theme_switch"),
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Material You Dynamic Color", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "Optional system wallpaper tinting",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = state.profile.dynamicColorEnabled,
                                    onCheckedChange = onToggleDynamicColor,
                                    modifier = Modifier.testTag("dynamic_color_switch"),
                                )
                            }
                        }
                    }
                }
            }

            // 6. Export / Backup Data via Native Share Sheet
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
                            title = "Export & Backup Data",
                            subtitle = "Share all workout logs and body measurements",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val json = onBuildBackupJson()
                                        shareExport("Hypertrophy 12W Backup (JSON)", "application/json", json)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("export_json_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export JSON")
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        val csv = onBuildBackupCsv()
                                        shareExport("Hypertrophy 12W Logs (CSV)", "text/csv", csv)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("export_csv_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditorSheet) {
        MeasurementEditorBottomSheet(
            existing = editingMeasurement,
            onDismiss = { showEditorSheet = false },
            onSave = { entity ->
                onUpsertMeasurement(entity)
                showEditorSheet = false
            },
        )
    }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Measurement?") },
            text = { Text("Remove the body measurement logged on ${entry.date}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMeasurement(entry.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun BodyMetricCard(
    metric: BodyMetricType,
    latest: Double?,
    delta: Double?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimaryHero: Boolean = false,
) {
    val athletic = LocalAthleticColors.current
    val deltaText = when {
        delta == null -> if (latest == null) "Tap Log to record" else "Baseline recorded"
        delta > 0.0 -> "+${DateUtils.formatDecimal(delta)} ${metric.unit} vs start"
        delta < 0.0 -> "${DateUtils.formatDecimal(delta)} ${metric.unit} vs start"
        else -> "0.0 ${metric.unit} vs start"
    }
    val deltaColor = when {
        delta == null -> MaterialTheme.colorScheme.onSurfaceVariant
        delta > 0.0 -> athletic.success
        delta < 0.0 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (isPrimaryHero) Icons.Filled.MonitorWeight else Icons.Filled.Straighten,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = metric.label.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = latest?.let { "${DateUtils.formatDecimal(it)} ${metric.unit}" } ?: "—",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isPrimaryHero) 28.sp else 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = deltaText,
                style = MaterialTheme.typography.bodySmall,
                color = deltaColor,
            )
        }
    }
}
