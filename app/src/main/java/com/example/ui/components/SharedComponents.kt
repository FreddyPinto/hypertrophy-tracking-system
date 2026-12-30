package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ProgressionStatus
import com.example.ui.theme.LocalAthleticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun ProgressionStatusBadge(
    status: ProgressionStatus,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val athletic = LocalAthleticColors.current
    val (bg, fg, icon) = when (status) {
        ProgressionStatus.INCREASE_LOAD -> Triple(
            athletic.warningContainer,
            athletic.warning,
            Icons.Filled.Bolt,
        )
        ProgressionStatus.PROGRESS_REPS -> Triple(
            athletic.successContainer,
            athletic.success,
            Icons.AutoMirrored.Filled.TrendingUp,
        )
        ProgressionStatus.ACTIVE_DELOAD -> Triple(
            athletic.deloadContainer,
            athletic.deload,
            Icons.Filled.Autorenew,
        )
        ProgressionStatus.PENDING -> Triple(
            athletic.neutralBadge,
            athletic.onNeutralBadge,
            Icons.Filled.Schedule,
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 4.dp else 5.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.label,
            tint = fg,
            modifier = Modifier.size(if (compact) 13.dp else 15.dp),
        )
        Text(
            text = status.label,
            color = fg,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AthleticKpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun IntStepperControl(
    label: String,
    value: Int,
    unitLabel: String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minValue: Int = 0,
    maxValue: Int = 999,
    step: Int = 1,
    testTagPrefix: String = "stepper",
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalIconButton(
                onClick = { onValueChange((value - step).coerceAtLeast(minValue)) },
                modifier = Modifier.testTag("${testTagPrefix}_minus"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Decrease $label",
                    modifier = Modifier.size(22.dp),
                )
            }

            OutlinedTextField(
                value = value.toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null) {
                        onValueChange(parsed.coerceIn(minValue, maxValue))
                    } else if (raw.isEmpty()) {
                        onValueChange(minValue)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_input"),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MonoFontFamily,
                    textAlign = TextAlign.Center,
                ),
                suffix = {
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
            )

            FilledTonalIconButton(
                onClick = { onValueChange((value + step).coerceAtMost(maxValue)) },
                modifier = Modifier.testTag("${testTagPrefix}_plus"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Increase $label",
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun LoadStepperControl(
    label: String,
    loadKg: Double,
    onLoadChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    stepKg: Double = 2.0,
    testTagPrefix: String = "load",
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalIconButton(
                onClick = { onLoadChange((loadKg - stepKg).coerceAtLeast(0.0)) },
                modifier = Modifier.testTag("${testTagPrefix}_minus"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Decrease load",
                    modifier = Modifier.size(22.dp),
                )
            }

            OutlinedTextField(
                value = if (loadKg % 1.0 == 0.0) loadKg.toInt().toString() else String.format(Locale.US, "%.1f", loadKg),
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() || it == '.' }
                    val parsed = cleaned.toDoubleOrNull()
                    if (parsed != null) {
                        onLoadChange(parsed.coerceIn(0.0, 250.0))
                    } else if (cleaned.isEmpty()) {
                        onLoadChange(0.0)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_input"),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    textAlign = TextAlign.Center,
                ),
                suffix = {
                    Text(
                        text = "kg",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = MaterialTheme.shapes.medium,
            )

            FilledTonalIconButton(
                onClick = { onLoadChange((loadKg + stepKg).coerceAtMost(250.0)) },
                modifier = Modifier.testTag("${testTagPrefix}_plus"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Increase load",
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

data class ChartDataPoint(
    val label: String,
    val value: Float,
    val secondaryValue: Float? = null,
)

@Composable
fun AthleticLineChart(
    points: List<ChartDataPoint>,
    unit: String,
    lineColor: Color,
    modifier: Modifier = Modifier,
    emptyMessage: String = "Log more entries to visualize your trend.",
    secondaryColor: Color? = null,
    secondaryUnit: String? = null,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val dotCenterColor = MaterialTheme.colorScheme.surface
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = labelColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        return
    }

    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: (maxVal.coerceAtLeast(10f) * 0.2f)
    val chartMin = (minVal - range * 0.15f).coerceAtLeast(0f)
    val chartMax = maxVal + range * 0.15f

    val secValues = points.mapNotNull { it.secondaryValue }
    val secMin = secValues.minOrNull() ?: 0f
    val secMax = secValues.maxOrNull() ?: 1f
    val secRange = (secMax - secMin).takeIf { it > 0.01f } ?: (secMax.coerceAtLeast(5f) * 0.3f)
    val secChartMin = (secMin - secRange * 0.15f).coerceAtLeast(0f)
    val secChartMax = secMax + secRange * 0.15f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Max: ${String.format(Locale.US, "%.1f", maxVal)} $unit",
                style = MaterialTheme.typography.labelSmall,
                color = lineColor,
            )
            if (secondaryColor != null && secondaryUnit != null && secValues.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(secondaryColor)
                    )
                    Text(
                        text = "Load Peak: ${String.format(Locale.US, "%.1f", secMax)} $secondaryUnit",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                    )
                }
            }
            Text(
                text = "Min: ${String.format(Locale.US, "%.1f", minVal)} $unit",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas

                // Draw 4 subtle horizontal guide lines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridColor.copy(alpha = 0.6f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val stepX = if (points.size > 1) w / (points.size - 1) else 0f
                val coords = points.mapIndexed { idx, pt ->
                    val x = if (points.size == 1) w / 2f else idx * stepX
                    val norm = ((pt.value - chartMin) / (chartMax - chartMin)).coerceIn(0f, 1f)
                    val y = h - (norm * h)
                    Offset(x, y)
                }

                // Gradient fill under primary line
                if (coords.size > 1) {
                    val areaPath = Path().apply {
                        moveTo(coords.first().x, h)
                        coords.forEach { lineTo(it.x, it.y) }
                        lineTo(coords.last().x, h)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                lineColor.copy(alpha = 0.0f),
                            )
                        ),
                    )

                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        coords.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }

                // Secondary metric line (e.g. Load kg)
                if (secondaryColor != null && points.all { it.secondaryValue != null }) {
                    val secCoords = points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1) w / 2f else idx * stepX
                        val norm = (((pt.secondaryValue ?: 0f) - secChartMin) / (secChartMax - secChartMin))
                            .coerceIn(0f, 1f)
                        val y = h - (norm * h)
                        Offset(x, y)
                    }
                    if (secCoords.size > 1) {
                        val secPath = Path().apply {
                            moveTo(secCoords.first().x, secCoords.first().y)
                            secCoords.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = secPath,
                            color = secondaryColor,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                    secCoords.forEach { pt ->
                        drawCircle(color = secondaryColor, radius = 4.dp.toPx(), center = pt)
                    }
                }

                // Draw primary data point nodes
                coords.forEach { pt ->
                    drawCircle(color = lineColor, radius = 6.dp.toPx(), center = pt)
                    drawCircle(color = dotCenterColor, radius = 2.8.dp.toPx(), center = pt)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = if (points.size == 1) Arrangement.Center else Arrangement.SpaceBetween,
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                    )
                    Text(
                        text = if (pt.value % 1f == 0f) pt.value.toInt().toString() else String.format(Locale.US, "%.1f", pt.value),
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
