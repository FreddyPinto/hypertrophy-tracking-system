package com.example.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BodyMeasurementEntity
import com.example.domain.model.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementEditorBottomSheet(
    existing: BodyMeasurementEntity?,
    onDismiss: () -> Unit,
    onSave: (BodyMeasurementEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateText by remember(existing?.id) { mutableStateOf(existing?.date ?: DateUtils.todayIso()) }
    var weightText by remember(existing?.id) { mutableStateOf(existing?.weightKg?.toString() ?: "") }
    var waistText by remember(existing?.id) { mutableStateOf(existing?.waistCm?.toString() ?: "") }
    var chestText by remember(existing?.id) { mutableStateOf(existing?.chestCm?.toString() ?: "") }
    var upperArmText by remember(existing?.id) { mutableStateOf(existing?.upperArmCm?.toString() ?: "") }
    var thighText by remember(existing?.id) { mutableStateOf(existing?.thighCm?.toString() ?: "") }
    var notesText by remember(existing?.id) { mutableStateOf(existing?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    fun filterDecimal(raw: String): String {
        val sb = StringBuilder()
        var dotSeen = false
        for (ch in raw) {
            if (ch.isDigit()) sb.append(ch)
            else if (ch == '.' && !dotSeen) {
                dotSeen = true
                sb.append(ch)
            }
        }
        return sb.toString().take(6)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existing == null) "Log Body Measurements" else "Edit Body Measurement",
                style = MaterialTheme.typography.titleLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("measurement_date_input"),
                    singleLine = true,
                )
                TextButton(
                    onClick = { dateText = DateUtils.todayIso() },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Today")
                }
            }

            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = filterDecimal(it) },
                label = { Text("Body Weight (kg)") },
                placeholder = { Text("e.g. 62.5") },
                suffix = { Text("kg") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("measurement_weight_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = waistText,
                    onValueChange = { waistText = filterDecimal(it) },
                    label = { Text("Waist") },
                    suffix = { Text("cm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("measurement_waist_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = chestText,
                    onValueChange = { chestText = filterDecimal(it) },
                    label = { Text("Chest") },
                    suffix = { Text("cm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("measurement_chest_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = upperArmText,
                    onValueChange = { upperArmText = filterDecimal(it) },
                    label = { Text("Upper Arm") },
                    suffix = { Text("cm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("measurement_arm_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = thighText,
                    onValueChange = { thighText = filterDecimal(it) },
                    label = { Text("Thigh") },
                    suffix = { Text("cm") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("measurement_thigh_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Morning fasted, post-deload check-in...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("measurement_notes_input"),
                minLines = 2,
                maxLines = 3,
            )

            validationError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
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
                        val w = weightText.toDoubleOrNull()
                        val waist = waistText.toDoubleOrNull()
                        val chest = chestText.toDoubleOrNull()
                        val arm = upperArmText.toDoubleOrNull()
                        val thigh = thighText.toDoubleOrNull()
                        if (w == null && waist == null && chest == null && arm == null && thigh == null) {
                            validationError = "Enter at least one body metric before saving."
                            return@Button
                        }
                        validationError = null
                        onSave(
                            BodyMeasurementEntity(
                                id = existing?.id ?: 0L,
                                date = dateText.ifBlank { DateUtils.todayIso() },
                                weightKg = w,
                                waistCm = waist,
                                chestCm = chest,
                                upperArmCm = arm,
                                thighCm = thigh,
                                notes = notesText.trim(),
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("measurement_save_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Save Measurement", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
