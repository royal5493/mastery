package com.mastery.workout.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.components.MuscleHeatmapCard
import com.mastery.workout.ui.theme.MasteryPalette

@Composable
fun ProfileScreen(store: MasteryStore) {
    val context = LocalContext.current
    var heatmapDays by remember { mutableIntStateOf(30) }

    val muscleSets = remember(store.workouts, heatmapDays) {
        store.getMuscleSetCounts(heatmapDays)
    }
    val weeklyActivity = remember(store.workouts) { store.getWeeklyActivity() }
    val streak = remember(store.workouts) { store.getCurrentStreakDays() }
    val weeklyWorkouts = remember(store.workouts) { store.getWorkoutsThisWeek() }
    val totalVolume = remember(store.workouts) { store.workouts.sumOf { it.totalVolume } }
    val totalSets = remember(store.workouts) { store.workouts.sumOf { it.completedSets } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        item {
            Column {
                Text("Profile & Stats", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Mastery Training Analytics",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatGridCard(
                        title = "Current Streak",
                        value = "$streak days",
                        icon = Icons.Rounded.LocalFireDepartment,
                        tint = MasteryPalette.Amber,
                        modifier = Modifier.weight(1f)
                    )
                    StatGridCard(
                        title = "This Week",
                        value = "$weeklyWorkouts workouts",
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        tint = MasteryPalette.Emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatGridCard(
                        title = "Lifetime Volume",
                        value = store.formatVolume(totalVolume),
                        icon = null,
                        tint = MasteryPalette.ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatGridCard(
                        title = "Total Sets",
                        value = "$totalSets",
                        icon = null,
                        tint = MasteryPalette.Purple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Canvas Muscle Heatmap
        item {
            MuscleHeatmapCard(
                muscleSets = muscleSets,
                selectedDays = heatmapDays,
                onSelectDays = { heatmapDays = it }
            )
        }

        // 7-Day Activity Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Last 7 Days (Sets)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    val maxDaySets = (weeklyActivity.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyActivity.forEach { (dayLabel, sets) ->
                            val frac = if (sets == 0) 0.06f else (sets.toFloat() / maxDaySets.toFloat()).coerceIn(0.14f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                if (sets > 0) {
                                    Text("$sets", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .fillMaxHeight(frac * 0.72f)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (sets > 0) MasteryPalette.ElectricBlue
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(dayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Settings & Export Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Preferences & Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    // Weight unit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weight Unit", style = MaterialTheme.typography.bodyLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !store.settings.useLbs,
                                onClick = { store.updateSettings { it.copy(useLbs = false) } },
                                label = { Text("kg") }
                            )
                            FilterChip(
                                selected = store.settings.useLbs,
                                onClick = { store.updateSettings { it.copy(useLbs = true) } },
                                label = { Text("lb") }
                            )
                        }
                    }

                    // Default Rest Timer
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Default Rest Timer", style = MaterialTheme.typography.bodyLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120, 180).forEach { sec ->
                                FilterChip(
                                    selected = store.settings.defaultRestSeconds == sec,
                                    onClick = { store.updateSettings { it.copy(defaultRestSeconds = sec) } },
                                    label = { Text("${sec}s") }
                                )
                            }
                        }
                    }

                    // Dark Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark Theme", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = store.settings.darkTheme,
                            onCheckedChange = { dark -> store.updateSettings { it.copy(darkTheme = dark) } }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    FilledTonalButton(
                        onClick = {
                            val csv = store.exportCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Mastery Workout History CSV")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Mastery Workouts"))
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Export Workout History (CSV)")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatGridCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
