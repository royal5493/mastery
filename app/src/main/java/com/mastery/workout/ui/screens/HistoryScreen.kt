package com.mastery.workout.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mastery.workout.data.WorkoutLog
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.theme.MasteryPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(store: MasteryStore) {
    var selectedWorkout by remember { mutableStateOf<WorkoutLog?>(null) }
    val sdf = remember { SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US) }

    val totalVolume = remember(store.workouts) { store.workouts.sumOf { it.totalVolume } }
    val totalSets = remember(store.workouts) { store.workouts.sumOf { it.completedSets } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("History", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HistoryKpiCard("Workouts", "${store.workouts.size}", Modifier.weight(1f))
            HistoryKpiCard("Volume", store.formatVolume(totalVolume), Modifier.weight(1f))
            HistoryKpiCard("Sets", "$totalSets", Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        if (store.workouts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("No completed workouts yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Finish a workout from the Workout tab to see your log here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(store.workouts, key = { it.id }) { log ->
                    WorkoutHistoryCard(
                        log = log,
                        dateLabel = sdf.format(Date(log.startTimeMillis)),
                        durationLabel = store.formatDuration(log.durationSeconds),
                        volumeLabel = store.formatVolume(log.totalVolume),
                        onClick = { selectedWorkout = log }
                    )
                }
            }
        }
    }

    selectedWorkout?.let { log ->
        WorkoutDetailDialog(
            log = log,
            store = store,
            dateLabel = sdf.format(Date(log.startTimeMillis)),
            onDismiss = { selectedWorkout = null },
            onRepeat = {
                store.repeatWorkout(log)
                selectedWorkout = null
            },
            onDelete = {
                store.deleteWorkoutLog(log.id)
                selectedWorkout = null
            }
        )
    }
}

@Composable
private fun HistoryKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    log: WorkoutLog,
    dateLabel: String,
    durationLabel: String,
    volumeLabel: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (log.prCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MasteryPalette.Amber.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MasteryPalette.Amber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                "${log.prCount} PR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MasteryPalette.Amber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("⏱ $durationLabel", style = MaterialTheme.typography.labelMedium)
                Text("🏋 $volumeLabel", style = MaterialTheme.typography.labelMedium)
                Text("✓ ${log.completedSets} sets", style = MaterialTheme.typography.labelMedium)
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(Modifier.height(8.dp))

            log.exercises.take(4).forEach { ex ->
                Text(
                    text = "${ex.sets.size} × ${ex.exerciseName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (log.exercises.size > 4) {
                Text(
                    text = "+${log.exercises.size - 4} more exercises",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun WorkoutDetailDialog(
    log: WorkoutLog,
    store: MasteryStore,
    dateLabel: String,
    onDismiss: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit
) {
    val unit = store.settings.weightUnit
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.name, style = MaterialTheme.typography.titleLarge)
                        Text(dateLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MasteryPalette.Coral)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryKpiCard("Duration", store.formatDuration(log.durationSeconds), Modifier.weight(1f))
                    HistoryKpiCard("Volume", store.formatVolume(log.totalVolume), Modifier.weight(1f))
                    HistoryKpiCard("Sets", "${log.completedSets}", Modifier.weight(1f))
                }

                Spacer(Modifier.height(14.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(log.exercises, key = { it.id }) { ex ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(14.dp).fillMaxWidth()) {
                                Text(ex.exerciseName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text("${ex.muscleGroup} · ${ex.equipment}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (ex.notes.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Note: ${ex.notes}", style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                ex.sets.forEachIndexed { idx, s ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Set ${idx + 1} (${s.type.displayName})", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            "${s.weight.ifBlank { "0" }} $unit × ${s.reps.ifBlank { "0" }} reps",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRepeat,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Repeat Workout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
