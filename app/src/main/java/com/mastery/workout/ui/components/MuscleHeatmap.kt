package com.mastery.workout.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mastery.workout.ui.theme.MasteryPalette

@Composable
fun MuscleHeatmapCard(
    muscleSets: Map<String, Int>,
    selectedDays: Int,
    onSelectDays: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFront by remember { mutableStateOf(true) }
    val maxSets = (muscleSets.values.maxOrNull() ?: 0).coerceAtLeast(1)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Muscle Heatmap",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Intensity by completed sets",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedDays == 7,
                        onClick = { onSelectDays(7) },
                        label = { Text("7D") }
                    )
                    FilterChip(
                        selected = selectedDays == 30,
                        onClick = { onSelectDays(30) },
                        label = { Text("30D") }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SegmentedToggleButton(
                    text = "Front",
                    selected = showFront,
                    onClick = { showFront = true },
                    modifier = Modifier.weight(1f)
                )
                SegmentedToggleButton(
                    text = "Back",
                    selected = !showFront,
                    onClick = { showFront = false },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            val baseNeutral = MaterialTheme.colorScheme.surfaceVariant
            fun heatColor(group: String): Color {
                val count = muscleSets[group] ?: 0
                if (count <= 0) return baseNeutral
                val ratio = (count.toFloat() / maxSets.toFloat()).coerceIn(0.22f, 1f)
                return if (ratio < 0.6f) {
                    lerp(MasteryPalette.ElectricBlue.copy(alpha = 0.45f), MasteryPalette.ElectricBlue, ratio / 0.6f)
                } else {
                    lerp(MasteryPalette.ElectricBlue, MasteryPalette.Emerald, (ratio - 0.6f) / 0.4f)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(width = 190.dp, height = 240.dp)) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f

                    // Head
                    drawCircle(
                        color = baseNeutral,
                        radius = w * 0.11f,
                        center = Offset(cx, h * 0.08f)
                    )
                    // Neck
                    drawRoundRect(
                        color = heatColor("Neck"),
                        topLeft = Offset(cx - w * 0.045f, h * 0.145f),
                        size = Size(w * 0.09f, h * 0.045f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )

                    if (showFront) {
                        // Shoulders (Front Delts)
                        drawRoundRect(
                            color = heatColor("Shoulders"),
                            topLeft = Offset(cx - w * 0.30f, h * 0.19f),
                            size = Size(w * 0.12f, h * 0.09f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRoundRect(
                            color = heatColor("Shoulders"),
                            topLeft = Offset(cx + w * 0.18f, h * 0.19f),
                            size = Size(w * 0.12f, h * 0.09f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        // Chest (Left & Right Pecs)
                        drawRoundRect(
                            color = heatColor("Chest"),
                            topLeft = Offset(cx - w * 0.17f, h * 0.20f),
                            size = Size(w * 0.16f, h * 0.11f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawRoundRect(
                            color = heatColor("Chest"),
                            topLeft = Offset(cx + w * 0.01f, h * 0.20f),
                            size = Size(w * 0.16f, h * 0.11f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        // Core / Abs
                        drawRoundRect(
                            color = heatColor("Core"),
                            topLeft = Offset(cx - w * 0.135f, h * 0.325f),
                            size = Size(w * 0.27f, h * 0.175f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        // Upper Arms (Biceps)
                        drawRoundRect(
                            color = heatColor("Upper Arms"),
                            topLeft = Offset(cx - w * 0.32f, h * 0.295f),
                            size = Size(w * 0.105f, h * 0.13f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawRoundRect(
                            color = heatColor("Upper Arms"),
                            topLeft = Offset(cx + w * 0.215f, h * 0.295f),
                            size = Size(w * 0.105f, h * 0.13f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        // Forearms
                        drawRoundRect(
                            color = heatColor("Forearms"),
                            topLeft = Offset(cx - w * 0.34f, h * 0.44f),
                            size = Size(w * 0.09f, h * 0.13f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            color = heatColor("Forearms"),
                            topLeft = Offset(cx + w * 0.25f, h * 0.44f),
                            size = Size(w * 0.09f, h * 0.13f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        // Hips
                        drawRoundRect(
                            color = heatColor("Glutes & Hips"),
                            topLeft = Offset(cx - w * 0.16f, h * 0.515f),
                            size = Size(w * 0.32f, h * 0.07f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        // Thighs (Quads)
                        drawRoundRect(
                            color = heatColor("Thighs"),
                            topLeft = Offset(cx - w * 0.165f, h * 0.60f),
                            size = Size(w * 0.145f, h * 0.19f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRoundRect(
                            color = heatColor("Thighs"),
                            topLeft = Offset(cx + w * 0.02f, h * 0.60f),
                            size = Size(w * 0.145f, h * 0.19f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        // Calves
                        drawRoundRect(
                            color = heatColor("Calves"),
                            topLeft = Offset(cx - w * 0.145f, h * 0.805f),
                            size = Size(w * 0.115f, h * 0.155f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawRoundRect(
                            color = heatColor("Calves"),
                            topLeft = Offset(cx + w * 0.03f, h * 0.805f),
                            size = Size(w * 0.115f, h * 0.155f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                    } else {
                        // Back view: Rear Delts
                        drawRoundRect(
                            color = heatColor("Shoulders"),
                            topLeft = Offset(cx - w * 0.30f, h * 0.19f),
                            size = Size(w * 0.12f, h * 0.09f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRoundRect(
                            color = heatColor("Shoulders"),
                            topLeft = Offset(cx + w * 0.18f, h * 0.19f),
                            size = Size(w * 0.12f, h * 0.09f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        // Upper & Mid Back (Lats / Traps)
                        drawRoundRect(
                            color = heatColor("Back"),
                            topLeft = Offset(cx - w * 0.17f, h * 0.20f),
                            size = Size(w * 0.34f, h * 0.28f),
                            cornerRadius = CornerRadius(20f, 20f)
                        )
                        // Triceps
                        drawRoundRect(
                            color = heatColor("Upper Arms"),
                            topLeft = Offset(cx - w * 0.32f, h * 0.295f),
                            size = Size(w * 0.105f, h * 0.13f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawRoundRect(
                            color = heatColor("Upper Arms"),
                            topLeft = Offset(cx + w * 0.215f, h * 0.295f),
                            size = Size(w * 0.105f, h * 0.13f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        // Forearms
                        drawRoundRect(
                            color = heatColor("Forearms"),
                            topLeft = Offset(cx - w * 0.34f, h * 0.44f),
                            size = Size(w * 0.09f, h * 0.13f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            color = heatColor("Forearms"),
                            topLeft = Offset(cx + w * 0.25f, h * 0.44f),
                            size = Size(w * 0.09f, h * 0.13f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        // Glutes
                        drawRoundRect(
                            color = heatColor("Glutes & Hips"),
                            topLeft = Offset(cx - w * 0.165f, h * 0.495f),
                            size = Size(w * 0.155f, h * 0.11f),
                            cornerRadius = CornerRadius(22f, 22f)
                        )
                        drawRoundRect(
                            color = heatColor("Glutes & Hips"),
                            topLeft = Offset(cx + w * 0.01f, h * 0.495f),
                            size = Size(w * 0.155f, h * 0.11f),
                            cornerRadius = CornerRadius(22f, 22f)
                        )
                        // Hamstrings (Thighs)
                        drawRoundRect(
                            color = heatColor("Thighs"),
                            topLeft = Offset(cx - w * 0.16f, h * 0.62f),
                            size = Size(w * 0.14f, h * 0.17f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRoundRect(
                            color = heatColor("Thighs"),
                            topLeft = Offset(cx + w * 0.02f, h * 0.62f),
                            size = Size(w * 0.14f, h * 0.17f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        // Calves
                        drawRoundRect(
                            color = heatColor("Calves"),
                            topLeft = Offset(cx - w * 0.145f, h * 0.805f),
                            size = Size(w * 0.115f, h * 0.155f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawRoundRect(
                            color = heatColor("Calves"),
                            topLeft = Offset(cx + w * 0.03f, h * 0.805f),
                            size = Size(w * 0.115f, h * 0.155f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendSwatch(baseNeutral, "Rested")
                Spacer(Modifier.width(14.dp))
                LegendSwatch(MasteryPalette.ElectricBlue.copy(alpha = 0.6f), "Light")
                Spacer(Modifier.width(14.dp))
                LegendSwatch(MasteryPalette.ElectricBlue, "Active")
                Spacer(Modifier.width(14.dp))
                LegendSwatch(MasteryPalette.Emerald, "Peak")
            }

            if (muscleSets.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Sets per Muscle Group",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                muscleSets.entries.sortedByDescending { it.value }.take(8).forEach { (group, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(110.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((count.toFloat() / maxSets.toFloat()).coerceIn(0.08f, 1f))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(heatColor(group))
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "$count sets",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Complete a workout to light up your muscle heatmap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SegmentedToggleButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
