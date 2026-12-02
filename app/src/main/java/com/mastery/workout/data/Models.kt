package com.mastery.workout.data

import java.util.UUID

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val isCustom: Boolean = false
)

enum class SetType(val shortLabel: String, val displayName: String) {
    NORMAL("N", "Normal"),
    WARMUP("W", "Warm-up"),
    DROP("D", "Drop Set"),
    FAILURE("F", "Failure");

    fun next(): SetType = when (this) {
        NORMAL -> WARMUP
        WARMUP -> DROP
        DROP -> FAILURE
        FAILURE -> NORMAL
    }
}

data class WorkoutSet(
    val id: String = UUID.randomUUID().toString(),
    val weight: String = "",
    val reps: String = "",
    val type: SetType = SetType.NORMAL,
    val isCompleted: Boolean = false
) {
    fun weightValue(): Double = weight.toDoubleOrNull() ?: 0.0
    fun repsValue(): Int = reps.toIntOrNull() ?: 0
    fun volume(): Double = weightValue() * repsValue()
}

data class LoggedExercise(
    val id: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val notes: String = "",
    val sets: List<WorkoutSet> = listOf(WorkoutSet())
)

data class WorkoutLog(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val startTimeMillis: Long,
    val durationSeconds: Long,
    val exercises: List<LoggedExercise>,
    val totalVolume: Double,
    val completedSets: Int,
    val prCount: Int = 0
)

data class RoutineExercise(
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultWeight: String = ""
)

data class Routine(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val folder: String = "My Routines",
    val exercises: List<RoutineExercise> = emptyList()
)

data class UserSettings(
    val useLbs: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val darkTheme: Boolean = true
) {
    val weightUnit: String get() = if (useLbs) "lb" else "kg"
}

data class ActiveWorkout(
    val name: String,
    val startTimeMillis: Long = System.currentTimeMillis(),
    val exercises: List<LoggedExercise> = emptyList()
)

data class ExerciseHistoryEntry(
    val dateMillis: Long,
    val workoutName: String,
    val sets: List<WorkoutSet>
)

data class ExerciseStats(
    val bestWeight: Double,
    val bestEstimated1RM: Double,
    val bestSetVolume: Double,
    val totalCompletedSets: Int,
    val history: List<ExerciseHistoryEntry>
)

data class WorkoutSummaryResult(
    val workout: WorkoutLog,
    val newPrExercises: List<String>
)

data class PersistedAppData(
    val workouts: List<WorkoutLog> = emptyList(),
    val routines: List<Routine> = emptyList(),
    val customExercises: List<Exercise> = emptyList(),
    val settings: UserSettings = UserSettings()
)
