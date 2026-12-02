package com.mastery.workout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mastery.workout.data.LoggedExercise
import com.mastery.workout.data.SetType
import com.mastery.workout.data.WorkoutSet
import com.mastery.workout.data.WorkoutSummaryResult
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.theme.MasteryPalette

@Composable
fun LiveWorkoutScreen(store: MasteryStore) {
    val active = store.activeWorkout ?: return
    var showExercisePicker by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showRestPresets by remember { mutableStateOf(false) }

    val totalCompletedSets = active.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    val totalVolume = active.exercises.sumOf { ex ->
        ex.sets.filter { it.isCompleted }.sumOf { it.volume() }
    }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { store.minimizeLiveWorkout() }) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimize")
                        }
                        BasicTextField(
                            value = active.name,
                            onValueChange = { store.updateActiveWorkoutName(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showRestPresets = true }) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = "Rest Timer",
                                tint = if (store.restRemainingSeconds > 0) MasteryPalette.Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { store.finishActiveWorkout() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MasteryPalette.Emerald),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Finish", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiveStatChip("Duration", store.formatDuration(store.elapsedSeconds))
                        LiveStatChip("Volume", store.formatVolume(totalVolume))
                        LiveStatChip("Sets", "$totalCompletedSets")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Active Rest Timer Bar
            if (store.restRemainingSeconds > 0) {
                RestTimerBanner(
                    remaining = store.restRemainingSeconds,
                    total = store.restTotalSeconds.coerceAtLeast(1),
                    onMinus15 = { store.adjustRestTimer(-15) },
                    onPlus15 = { store.adjustRestTimer(15) },
                    onSkip = { store.skipRestTimer() }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp)
            ) {
                if (active.exercises.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Ready to lift?", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Add exercises from the catalog to start logging sets.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(active.exercises, key = { it.id }) { loggedEx ->
                    LiveExerciseCard(
                        loggedEx = loggedEx,
                        weightUnit = store.settings.weightUnit,
                        previousHintProvider = { idx -> store.getPreviousSetHint(loggedEx.exerciseId, idx) },
                        onNotesChange = { store.updateExerciseNotes(loggedEx.id, it) },
                        onWeightChange = { setId, w -> store.updateSetWeight(loggedEx.id, setId, w) },
                        onRepsChange = { setId, r -> store.updateSetReps(loggedEx.id, setId, r) },
                        onCycleType = { setId -> store.cycleSetType(loggedEx.id, setId) },
                        onToggleComplete = { setId -> store.toggleSetCompleted(loggedEx.id, setId) },
                        onRemoveSet = { setId -> store.removeSet(loggedEx.id, setId) },
                        onAddSet = { store.addSet(loggedEx.id) },
                        onRemoveExercise = { store.removeExerciseFromActiveWorkout(loggedEx.id) }
                    )
                }

                item {
                    Button(
                        onClick = { showExercisePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Exercise", fontWeight = FontWeight.Bold)
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showDiscardConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MasteryPalette.Coral)
                    ) {
                        Text("Discard Workout", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = store.allExercises,
            title = "Add Exercise",
            onDismiss = { showExercisePicker = false },
            onSelect = { ex ->
                store.addExerciseToActiveWorkout(ex)
                showExercisePicker = false
            }
        )
    }

    if (showRestPresets) {
        AlertDialog(
            onDismissRequest = { showRestPresets = false },
            title = { Text("Start Rest Timer") },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60, 90, 120, 180).forEach { sec ->
                        FilledTonalButton(
                            onClick = {
                                store.startRestTimer(sec)
                                showRestPresets = false
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("${sec}s")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRestPresets = false }) { Text("Close") }
            }
        )
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Discard Workout?") },
            text = { Text("All logged sets from this active session will be lost.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardConfirm = false
                    store.discardActiveWorkout()
                }) {
                    Text("Discard", color = MasteryPalette.Coral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) { Text("Keep Going") }
            }
        )
    }
}

@Composable
private fun LiveStatChip(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RestTimerBanner(
    remaining: Int,
    total: Int,
    onMinus15: () -> Unit,
    onPlus15: () -> Unit,
    onSkip: () -> Unit
) {
    val mins = remaining / 60
    val secs = remaining % 60
    val progress = (remaining.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    Surface(color = MasteryPalette.ElectricBlue.copy(alpha = 0.14f)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MasteryPalette.ElectricBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = String.format("Rest %02d:%02d", mins, secs),
                    style = MaterialTheme.typography.titleSmall,
                    color = MasteryPalette.ElectricBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onMinus15, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("-15s") }
                TextButton(onClick = onPlus15, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("+15s") }
                TextButton(onClick = onSkip, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Skip") }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = MasteryPalette.ElectricBlue,
                trackColor = Color.Transparent
            )
        }
    }
}

@Composable
private fun LiveExerciseCard(
    loggedEx: LoggedExercise,
    weightUnit: String,
    previousHintProvider: (Int) -> String,
    onNotesChange: (String) -> Unit,
    onWeightChange: (String, String) -> Unit,
    onRepsChange: (String, String) -> Unit,
    onCycleType: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onRemoveSet: (String) -> Unit,
    onAddSet: () -> Unit,
    onRemoveExercise: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExerciseAvatarBadge(loggedEx.muscleGroup, sizeDp = 38)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loggedEx.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${loggedEx.muscleGroup} · ${loggedEx.equipment}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRemoveExercise) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value = loggedEx.notes,
                onValueChange = onNotesChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { inner ->
                    if (loggedEx.notes.isEmpty()) {
                        Text(
                            "Add exercise note...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Header row
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(38.dp), textAlign = TextAlign.Center)
                Text("PREV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(66.dp), textAlign = TextAlign.Center)
                Text(weightUnit.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("REPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("✓", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
            }

            loggedEx.sets.forEachIndexed { idx, set ->
                SetRow(
                    index = idx,
                    set = set,
                    prevHint = previousHintProvider(idx),
                    canRemove = loggedEx.sets.size > 1,
                    onCycleType = { onCycleType(set.id) },
                    onWeightChange = { onWeightChange(set.id, it) },
                    onRepsChange = { onRepsChange(set.id, it) },
                    onToggleComplete = { onToggleComplete(set.id) },
                    onRemove = { onRemoveSet(set.id) }
                )
            }

            Spacer(Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Set", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SetRow(
    index: Int,
    set: WorkoutSet,
    prevHint: String,
    canRemove: Boolean,
    onCycleType: () -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onToggleComplete: () -> Unit,
    onRemove: () -> Unit
) {
    val rowBg = if (set.isCompleted) MasteryPalette.Emerald.copy(alpha = 0.14f) else Color.Transparent
    val badgeColor = when (set.type) {
        SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
        SetType.WARMUP -> MasteryPalette.Amber
        SetType.DROP -> MasteryPalette.Purple
        SetType.FAILURE -> MasteryPalette.Coral
    }
    val badgeText = if (set.type == SetType.NORMAL) "${index + 1}" else set.type.shortLabel

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(vertical = 5.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onCycleType),
            contentAlignment = Alignment.Center
        ) {
            Text(badgeText, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Text(
            text = prevHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(66.dp),
            textAlign = TextAlign.Center
        )

        CompactNumberField(
            value = set.weight,
            placeholder = "0",
            onValueChange = onWeightChange,
            decimal = true,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
        )

        CompactNumberField(
            value = set.reps,
            placeholder = "0",
            onValueChange = onRepsChange,
            decimal = false,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
        )

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (set.isCompleted) MasteryPalette.Emerald else MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onToggleComplete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Complete Set",
                tint = if (set.isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        if (canRemove && !set.isCompleted) {
            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Remove set",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactNumberField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    decimal: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { inner ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        )
    }
}

@Composable
fun WorkoutSummaryDialog(
    summary: WorkoutSummaryResult,
    store: MasteryStore,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = MasteryPalette.Amber,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "Workout Complete!",
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = summary.workout.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LiveStatChip("Duration", store.formatDuration(summary.workout.durationSeconds))
                    LiveStatChip("Volume", store.formatVolume(summary.workout.totalVolume))
                    LiveStatChip("Sets", "${summary.workout.completedSets}")
                }
                if (summary.newPrExercises.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MasteryPalette.Emerald.copy(alpha = 0.16f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                            Text(
                                text = "New Personal Records (${summary.newPrExercises.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MasteryPalette.Emerald,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            summary.newPrExercises.forEach { pr ->
                                Text("• $pr", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                Text("Awesome")
            }
        }
    )
}
