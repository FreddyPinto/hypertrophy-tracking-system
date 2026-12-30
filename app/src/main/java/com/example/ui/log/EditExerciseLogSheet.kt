package com.example.ui.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseLogEntity
import com.example.domain.model.DateUtils
import com.example.domain.model.ProgramPeriodization
import com.example.ui.components.LoadStepperControl
import com.example.ui.components.ProgressionStatusBadge
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditExerciseLogBottomSheet(
    log: ExerciseLogEntity,
    onDismiss: () -> Unit,
    onSave: (ExerciseLogEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateText by remember(log.id) { mutableStateOf(log.date ?: DateUtils.todayIso()) }
    var loadKg by remember(log.id) { mutableDoubleStateOf(log.loadKg) }
    var set1Text by remember(log.id) { mutableStateOf(log.set1?.toString() ?: "") }
    var set2Text by remember(log.id) { mutableStateOf(log.set2?.toString() ?: "") }
    var set3Text by remember(log.id) { mutableStateOf(log.set3?.toString() ?: "") }
    var set4Text by remember(log.id) { mutableStateOf(log.set4?.toString() ?: "") }
    var restSeconds by remember(log.id) { mutableIntStateOf(log.restSeconds) }
    var selectedRir by remember(log.id) { mutableStateOf(log.rir) }
    var notesText by remember(log.id) { mutableStateOf(log.notes) }
    var isCompleted by remember(log.id) { mutableStateOf(log.isCompleted) }

    val parsedSets = listOf(
        set1Text.toIntOrNull(),
        if (log.prescribedSets >= 2) set2Text.toIntOrNull() else null,
        if (log.prescribedSets >= 3) set3Text.toIntOrNull() else null,
        if (log.prescribedSets >= 4) set4Text.toIntOrNull() else null,
    )
    val liveStatus = ProgramPeriodization.computeProgressionStatus(
        weekNumber = log.weekNumber,
        prescribedSets = log.prescribedSets,
        maxReps = log.maxReps,
        setValues = parsedSets,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WEEK ${log.weekNumber} • ${log.prescribedTargetLabel()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = log.exerciseName,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                ProgressionStatusBadge(status = liveStatus)
            }

            OutlinedTextField(
                value = dateText,
                onValueChange = { dateText = it },
                label = { Text("Session Date (YYYY-MM-DD)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_log_date"),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )

            LoadStepperControl(
                label = "Backpack / Resistance Load (kg)",
                loadKg = loadKg,
                onLoadChange = { loadKg = it },
                stepKg = 2.0,
                testTagPrefix = "edit_log_load",
            )

            // Dynamic set inputs matching prescribedSets (1..4)
            val unitSuffix = if (log.isTimedSeconds) "s" else ""
            Text(
                text = if (log.isTimedSeconds) "Logged Hold Times (seconds)" else "Logged Repetitions per Set",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = set1Text,
                    onValueChange = { set1Text = it.filter(Char::isDigit).take(3) },
                    label = { Text("Set 1$unitSuffix") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_log_set1"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                if (log.prescribedSets >= 2) {
                    OutlinedTextField(
                        value = set2Text,
                        onValueChange = { set2Text = it.filter(Char::isDigit).take(3) },
                        label = { Text("Set 2$unitSuffix") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_log_set2"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                if (log.prescribedSets >= 3) {
                    OutlinedTextField(
                        value = set3Text,
                        onValueChange = { set3Text = it.filter(Char::isDigit).take(3) },
                        label = { Text("Set 3$unitSuffix") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_log_set3"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                if (log.prescribedSets >= 4) {
                    OutlinedTextField(
                        value = set4Text,
                        onValueChange = { set4Text = it.filter(Char::isDigit).take(3) },
                        label = { Text("Set 4$unitSuffix") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_log_set4"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            }

            // Rest seconds preset chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Rest Duration (seconds)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60, 90, 120, 150, 180).forEach { sec ->
                        FilterChip(
                            selected = restSeconds == sec,
                            onClick = { restSeconds = sec },
                            label = { Text("${sec}s", fontFamily = MonoFontFamily) },
                        )
                    }
                }
            }

            // RIR chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "RIR (Reps in Reserve)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..4).forEach { rir ->
                        FilterChip(
                            selected = selectedRir == rir,
                            onClick = { selectedRir = rir },
                            label = { Text("$rir RIR", fontFamily = MonoFontFamily) },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Technical Notes / Comments") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_log_notes"),
                minLines = 2,
                maxLines = 4,
                shape = MaterialTheme.shapes.medium,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Mark exercise row completed", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isCompleted,
                    onCheckedChange = { isCompleted = it },
                    modifier = Modifier.testTag("edit_log_completed_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val hasAnyReps = parsedSets.any { (it ?: 0) > 0 }
                        onSave(
                            log.copy(
                                date = if (hasAnyReps || isCompleted) dateText.ifBlank { DateUtils.todayIso() } else null,
                                loadKg = loadKg,
                                set1 = parsedSets[0],
                                set2 = parsedSets[1],
                                set3 = parsedSets[2],
                                set4 = parsedSets[3],
                                restSeconds = restSeconds,
                                rir = selectedRir,
                                notes = notesText,
                                isCompleted = isCompleted || hasAnyReps,
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("edit_log_save_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
