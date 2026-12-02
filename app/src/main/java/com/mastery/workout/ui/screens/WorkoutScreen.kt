package com.mastery.workout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mastery.workout.data.Routine
import com.mastery.workout.data.RoutineExercise
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.theme.MasteryPalette
import java.util.UUID

@Composable
fun WorkoutScreen(store: MasteryStore) {
    var selectedFolder by remember { mutableStateOf("All") }
    var editingRoutine by remember { mutableStateOf<Routine?>(null) }
    var showCreateRoutine by remember { mutableStateOf(false) }

    val folders = remember(store.routines) {
        listOf("All") + store.routines.map { it.folder }.distinct().sorted()
    }

    val filteredRoutines = remember(store.routines, selectedFolder) {
        if (selectedFolder == "All") store.routines
        else store.routines.filter { it.folder == selectedFolder }
    }

    val streak = remember(store.workouts) { store.getCurrentStreakDays() }
    val weeklyCount = remember(store.workouts) { store.getWorkoutsThisWeek() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mastery",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "$weeklyCount workout${if (weeklyCount == 1) "" else "s"} this week",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MasteryPalette.Amber.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MasteryPalette.Amber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${streak}d streak",
                            style = MaterialTheme.typography.labelLarge,
                            color = MasteryPalette.Amber
                        )
                    }
                }
            }
        }

        // Active workout resume banner
        store.activeWorkout?.let { active ->
            item {
                Card(
                    onClick = { store.openLiveWorkout() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MasteryPalette.Emerald.copy(alpha = 0.16f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = MasteryPalette.Emerald,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Workout In Progress",
                                style = MaterialTheme.typography.labelMedium,
                                color = MasteryPalette.Emerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${active.name} · ${store.formatDuration(store.elapsedSeconds)}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FilledTonalButton(
                            onClick = { store.openLiveWorkout() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Resume")
                        }
                    }
                }
            }
        }

        // Hero Quick Start card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MasteryPalette.ElectricBlue, MasteryPalette.ElectricBlueDark)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Quick Start",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Build Strength, Track Every Rep",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { store.startEmptyWorkout() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MasteryPalette.ElectricBlueDark
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Start Empty Workout", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Routines header + New Routine button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Routines", style = MaterialTheme.typography.titleLarge)
                FilledTonalButton(
                    onClick = { showCreateRoutine = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Routine")
                }
            }
        }

        // Folder filter chips
        if (folders.size > 2) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(folders) { folder ->
                        FilterChip(
                            selected = selectedFolder == folder,
                            onClick = { selectedFolder = folder },
                            label = { Text(folder) }
                        )
                    }
                }
            }
        }

        items(filteredRoutines, key = { it.id }) { routine ->
            RoutineCard(
                routine = routine,
                onStart = { store.startRoutine(routine) },
                onEdit = { editingRoutine = routine },
                onDelete = { store.deleteRoutine(routine.id) }
            )
        }
    }

    if (showCreateRoutine || editingRoutine != null) {
        RoutineEditorDialog(
            initial = editingRoutine,
            store = store,
            onDismiss = {
                showCreateRoutine = false
                editingRoutine = null
            },
            onSave = { saved ->
                store.saveRoutine(saved)
                showCreateRoutine = false
                editingRoutine = null
            }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.folder.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = routine.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            val preview = routine.exercises.joinToString(", ") { "${it.defaultSets}× ${it.exerciseName}" }
            Text(
                text = preview.ifBlank { "No exercises added yet" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Start Routine")
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Routine?") },
            text = { Text("Remove \"${routine.name}\" from your routines?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = MasteryPalette.Coral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RoutineEditorDialog(
    initial: Routine?,
    store: MasteryStore,
    onDismiss: () -> Unit,
    onSave: (Routine) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var folder by remember { mutableStateOf(initial?.folder ?: "My Routines") }
    var exercises by remember { mutableStateOf(initial?.exercises ?: emptyList()) }
    var showPicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial == null) "Create Routine" else "Edit Routine",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine Name") },
                    placeholder = { Text("e.g., Upper Body Strength") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    label = { Text("Folder") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exercises (${exercises.size})", style = MaterialTheme.typography.titleSmall)
                    FilledTonalButton(onClick = { showPicker = true }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(exercises.indices.toList()) { idx ->
                        val item = exercises[idx]
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseAvatarBadge(item.muscleGroup, sizeDp = 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.exerciseName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${item.defaultSets} sets × ${item.defaultReps} reps",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = {
                                    val nextSets = if (item.defaultSets >= 6) 1 else item.defaultSets + 1
                                    exercises = exercises.toMutableList().also { list ->
                                        list[idx] = item.copy(defaultSets = nextSets)
                                    }
                                }) {
                                    Text("${item.defaultSets}s")
                                }
                                IconButton(onClick = {
                                    exercises = exercises.toMutableList().also { it.removeAt(idx) }
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove")
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(
                                Routine(
                                    id = initial?.id ?: UUID.randomUUID().toString(),
                                    name = name.trim(),
                                    folder = folder.trim().ifBlank { "My Routines" },
                                    exercises = exercises
                                )
                            )
                        }
                    },
                    enabled = name.isNotBlank() && exercises.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Routine", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            exercises = store.allExercises,
            title = "Add to Routine",
            onDismiss = { showPicker = false },
            onSelect = { ex ->
                exercises = exercises + RoutineExercise(
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    muscleGroup = ex.muscleGroup,
                    equipment = ex.equipment,
                    defaultSets = 3,
                    defaultReps = 10
                )
                showPicker = false
            }
        )
    }
}
