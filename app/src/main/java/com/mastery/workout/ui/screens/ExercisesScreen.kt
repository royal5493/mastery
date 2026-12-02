package com.mastery.workout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mastery.workout.data.Exercise
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.theme.MasteryPalette
import com.mastery.workout.ui.theme.muscleGroupColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ExercisesScreen(store: MasteryStore) {
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All") }
    var selectedEquip by remember { mutableStateOf("All") }
    var inspectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var showCreateCustom by remember { mutableStateOf(false) }

    val muscleGroups = remember(store.allExercises) {
        listOf("All") + store.allExercises.map { it.muscleGroup }.distinct().sorted()
    }
    val equipments = remember(store.allExercises) {
        listOf("All") + store.allExercises.map { it.equipment }.distinct().sorted()
    }

    val filtered = remember(store.allExercises, query, selectedMuscle, selectedEquip) {
        val q = query.trim().lowercase(Locale.US)
        store.allExercises.filter { ex ->
            (selectedMuscle == "All" || ex.muscleGroup == selectedMuscle) &&
                (selectedEquip == "All" || ex.equipment == selectedEquip) &&
                (q.isEmpty() || ex.name.lowercase(Locale.US).contains(q) ||
                    ex.muscleGroup.lowercase(Locale.US).contains(q) ||
                    ex.equipment.lowercase(Locale.US).contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Exercises", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${filtered.size} of ${store.allExercises.size} exercises",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = { showCreateCustom = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Custom")
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search exercises, muscles, equipment...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(muscleGroups) { group ->
                FilterChip(
                    selected = selectedMuscle == group,
                    onClick = { selectedMuscle = group },
                    label = { Text(group) }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(equipments) { eq ->
                FilterChip(
                    selected = selectedEquip == eq,
                    onClick = { selectedEquip = eq },
                    label = { Text(eq, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                val stats = remember(ex.id, store.workouts) { store.getExerciseStats(ex.id) }
                ExerciseRowCard(
                    exercise = ex,
                    bestWeightLabel = if (stats.bestWeight > 0) "PR ${stats.bestWeight.roundToInt()} ${store.settings.weightUnit}" else null,
                    onClick = { inspectedExercise = ex }
                )
            }
        }
    }

    inspectedExercise?.let { ex ->
        ExerciseDetailDialog(
            exercise = ex,
            store = store,
            onDismiss = { inspectedExercise = null }
        )
    }

    if (showCreateCustom) {
        CreateCustomExerciseDialog(
            muscleGroups = muscleGroups.filter { it != "All" },
            equipments = equipments.filter { it != "All" },
            onDismiss = { showCreateCustom = false },
            onCreate = { name, muscle, equip ->
                store.addCustomExercise(name, muscle, equip)
                showCreateCustom = false
            }
        )
    }
}

@Composable
fun ExerciseAvatarBadge(muscleGroup: String, sizeDp: Int = 44) {
    val color = muscleGroupColor(muscleGroup)
    val initials = muscleGroup.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.ifEmpty { "EX" },
            color = color,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ExerciseRowCard(
    exercise: Exercise,
    bestWeightLabel: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseAvatarBadge(exercise.muscleGroup)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${exercise.muscleGroup} · ${exercise.equipment}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (exercise.isCustom) {
                        Text(
                            text = "CUSTOM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MasteryPalette.ElectricBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (bestWeightLabel != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MasteryPalette.Emerald.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = bestWeightLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MasteryPalette.Emerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

@Composable
private fun ExerciseDetailDialog(
    exercise: Exercise,
    store: MasteryStore,
    onDismiss: () -> Unit
) {
    val stats = remember(exercise.id, store.workouts) { store.getExerciseStats(exercise.id) }
    val unit = store.settings.weightUnit
    val sdf = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.78f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExerciseAvatarBadge(exercise.muscleGroup, sizeDp = 48)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${exercise.muscleGroup} · ${exercise.equipment}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatTile(
                        title = "Best Weight",
                        value = if (stats.bestWeight > 0) "${stats.bestWeight.roundToInt()} $unit" else "—",
                        accent = MasteryPalette.Emerald,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        title = "Est. 1RM",
                        value = if (stats.bestEstimated1RM > 0) "${stats.bestEstimated1RM.roundToInt()} $unit" else "—",
                        accent = MasteryPalette.ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        title = "Logged Sets",
                        value = "${stats.totalCompletedSets}",
                        accent = MasteryPalette.Amber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text("Recent History", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                if (stats.history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No sets logged for this exercise yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(stats.history) { entry ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(entry.workoutName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            sdf.format(Date(entry.dateMillis)),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    entry.sets.forEachIndexed { idx, s ->
                                        Text(
                                            text = "Set ${idx + 1} (${s.type.shortLabel}): ${s.weight.ifBlank { "0" }} $unit × ${s.reps.ifBlank { "0" }} reps",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (store.activeWorkout != null) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            store.addExerciseToActiveWorkout(exercise)
                            store.openLiveWorkout()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Active Workout")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CreateCustomExerciseDialog(
    muscleGroups: List<String>,
    equipments: List<String>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf(muscleGroups.firstOrNull() ?: "Chest") }
    var selectedEquip by remember { mutableStateOf(equipments.firstOrNull() ?: "Barbell") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Custom Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    placeholder = { Text("e.g., Incline Cable Fly") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Muscle Group", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(muscleGroups) { g ->
                        FilterChip(
                            selected = selectedMuscle == g,
                            onClick = { selectedMuscle = g },
                            label = { Text(g) }
                        )
                    }
                }
                Text("Equipment", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(equipments) { e ->
                        FilterChip(
                            selected = selectedEquip == e,
                            onClick = { selectedEquip = e },
                            label = { Text(e) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, selectedMuscle, selectedEquip) },
                enabled = name.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ExercisePickerDialog(
    exercises: List<Exercise>,
    title: String = "Add Exercise",
    onDismiss: () -> Unit,
    onSelect: (Exercise) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All") }
    val muscleGroups = remember(exercises) {
        listOf("All") + exercises.map { it.muscleGroup }.distinct().sorted()
    }
    val filtered = remember(exercises, query, selectedMuscle) {
        val q = query.trim().lowercase(Locale.US)
        exercises.filter { ex ->
            (selectedMuscle == "All" || ex.muscleGroup == selectedMuscle) &&
                (q.isEmpty() || ex.name.lowercase(Locale.US).contains(q) ||
                    ex.muscleGroup.lowercase(Locale.US).contains(q) ||
                    ex.equipment.lowercase(Locale.US).contains(q))
        }
    }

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
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search ${exercises.size} exercises...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(muscleGroups) { g ->
                        FilterChip(
                            selected = selectedMuscle == g,
                            onClick = { selectedMuscle = g },
                            label = { Text(g) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        ExerciseRowCard(
                            exercise = ex,
                            trailing = {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Add",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = { onSelect(ex) }
                        )
                    }
                }
            }
        }
    }
}
