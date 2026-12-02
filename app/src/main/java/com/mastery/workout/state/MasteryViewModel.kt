package com.mastery.workout.state

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mastery.workout.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

class MasteryStore(private val context: Context) {

    private val repo = MasteryRepository(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var builtInExercises: List<Exercise> = emptyList()

    var customExercises by mutableStateOf<List<Exercise>>(emptyList())
        private set

    var allExercises by mutableStateOf<List<Exercise>>(emptyList())
        private set

    var workouts by mutableStateOf<List<WorkoutLog>>(emptyList())
        private set

    var routines by mutableStateOf<List<Routine>>(emptyList())
        private set

    var settings by mutableStateOf(UserSettings())
        private set

    var activeWorkout by mutableStateOf<ActiveWorkout?>(null)
        private set

    var isLiveWorkoutOpen by mutableStateOf(false)
        private set

    var elapsedSeconds by mutableLongStateOf(0L)
        private set

    var restRemainingSeconds by mutableIntStateOf(0)
        private set

    var restTotalSeconds by mutableIntStateOf(90)
        private set

    var lastFinishedSummary by mutableStateOf<WorkoutSummaryResult?>(null)
        private set

    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null

    init {
        builtInExercises = repo.loadBuiltInExercises()
        val persisted = repo.loadAppData(builtInExercises)
        workouts = persisted.workouts.sortedByDescending { it.startTimeMillis }
        routines = persisted.routines
        customExercises = persisted.customExercises
        settings = persisted.settings
        rebuildExerciseList()
    }

    private fun rebuildExerciseList() {
        allExercises = (customExercises + builtInExercises).sortedWith(
            compareBy<Exercise> { !it.isCustom }.thenBy { it.name.lowercase(Locale.US) }
        )
    }

    private fun persist() {
        val snapshot = PersistedAppData(
            workouts = workouts,
            routines = routines,
            customExercises = customExercises,
            settings = settings
        )
        scope.launch(Dispatchers.IO) {
            repo.saveAppData(snapshot)
        }
    }

    // --- Live Workout Lifecycle ---

    fun startEmptyWorkout() {
        if (activeWorkout == null) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val title = when (hour) {
                in 5..11 -> "Morning Workout"
                in 12..16 -> "Afternoon Workout"
                in 17..21 -> "Evening Workout"
                else -> "Late Night Workout"
            }
            activeWorkout = ActiveWorkout(name = title, startTimeMillis = System.currentTimeMillis())
            elapsedSeconds = 0L
            startWorkoutTicker()
        }
        isLiveWorkoutOpen = true
    }

    fun startRoutine(routine: Routine) {
        val logged = routine.exercises.map { re ->
            val prevSets = getLastSetsForExercise(re.exerciseId)
            val sets = (0 until re.defaultSets.coerceAtLeast(1)).map { idx ->
                val prev = prevSets.getOrNull(idx)
                WorkoutSet(
                    weight = prev?.weight?.takeIf { it.isNotBlank() } ?: re.defaultWeight,
                    reps = prev?.reps?.takeIf { it.isNotBlank() } ?: re.defaultReps.toString(),
                    type = SetType.NORMAL,
                    isCompleted = false
                )
            }
            LoggedExercise(
                exerciseId = re.exerciseId,
                exerciseName = re.exerciseName,
                muscleGroup = re.muscleGroup,
                equipment = re.equipment,
                sets = sets
            )
        }
        activeWorkout = ActiveWorkout(
            name = routine.name,
            startTimeMillis = System.currentTimeMillis(),
            exercises = logged
        )
        elapsedSeconds = 0L
        skipRestTimer()
        startWorkoutTicker()
        isLiveWorkoutOpen = true
    }

    fun repeatWorkout(log: WorkoutLog) {
        val logged = log.exercises.map { ex ->
            LoggedExercise(
                exerciseId = ex.exerciseId,
                exerciseName = ex.exerciseName,
                muscleGroup = ex.muscleGroup,
                equipment = ex.equipment,
                notes = ex.notes,
                sets = ex.sets.map { s ->
                    WorkoutSet(
                        weight = s.weight,
                        reps = s.reps,
                        type = s.type,
                        isCompleted = false
                    )
                }.ifEmpty { listOf(WorkoutSet()) }
            )
        }
        activeWorkout = ActiveWorkout(
            name = log.name,
            startTimeMillis = System.currentTimeMillis(),
            exercises = logged
        )
        elapsedSeconds = 0L
        skipRestTimer()
        startWorkoutTicker()
        isLiveWorkoutOpen = true
    }

    fun openLiveWorkout() {
        if (activeWorkout != null) isLiveWorkoutOpen = true
    }

    fun minimizeLiveWorkout() {
        isLiveWorkoutOpen = false
    }

    fun updateActiveWorkoutName(newName: String) {
        activeWorkout = activeWorkout?.copy(name = newName)
    }

    fun addExerciseToActiveWorkout(exercise: Exercise) {
        val current = activeWorkout ?: return
        val prevSets = getLastSetsForExercise(exercise.id)
        val initialSets = if (prevSets.isNotEmpty()) {
            prevSets.take(3).map {
                WorkoutSet(weight = it.weight, reps = it.reps, type = SetType.NORMAL, isCompleted = false)
            }
        } else {
            listOf(WorkoutSet(), WorkoutSet(), WorkoutSet())
        }
        val newEntry = LoggedExercise(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            muscleGroup = exercise.muscleGroup,
            equipment = exercise.equipment,
            sets = initialSets
        )
        activeWorkout = current.copy(exercises = current.exercises + newEntry)
    }

    fun removeExerciseFromActiveWorkout(loggedId: String) {
        val current = activeWorkout ?: return
        activeWorkout = current.copy(exercises = current.exercises.filterNot { it.id == loggedId })
    }

    fun updateExerciseNotes(loggedId: String, notes: String) {
        val current = activeWorkout ?: return
        activeWorkout = current.copy(
            exercises = current.exercises.map {
                if (it.id == loggedId) it.copy(notes = notes) else it
            }
        )
    }

    fun addSet(loggedId: String) {
        val current = activeWorkout ?: return
        activeWorkout = current.copy(
            exercises = current.exercises.map { ex ->
                if (ex.id == loggedId) {
                    val last = ex.sets.lastOrNull()
                    val newSet = WorkoutSet(
                        weight = last?.weight ?: "",
                        reps = last?.reps ?: "",
                        type = SetType.NORMAL,
                        isCompleted = false
                    )
                    ex.copy(sets = ex.sets + newSet)
                } else ex
            }
        )
    }

    fun removeSet(loggedId: String, setId: String) {
        val current = activeWorkout ?: return
        activeWorkout = current.copy(
            exercises = current.exercises.map { ex ->
                if (ex.id == loggedId && ex.sets.size > 1) {
                    ex.copy(sets = ex.sets.filterNot { it.id == setId })
                } else ex
            }
        )
    }

    fun updateSetWeight(loggedId: String, setId: String, weight: String) {
        val filtered = weight.filter { it.isDigit() || it == '.' }
        updateSet(loggedId, setId) { it.copy(weight = filtered) }
    }

    fun updateSetReps(loggedId: String, setId: String, reps: String) {
        val filtered = reps.filter { it.isDigit() }
        updateSet(loggedId, setId) { it.copy(reps = filtered) }
    }

    fun cycleSetType(loggedId: String, setId: String) {
        updateSet(loggedId, setId) { it.copy(type = it.type.next()) }
    }

    fun toggleSetCompleted(loggedId: String, setId: String) {
        var nowCompleted = false
        updateSet(loggedId, setId) {
            nowCompleted = !it.isCompleted
            it.copy(isCompleted = nowCompleted)
        }
        if (nowCompleted) {
            vibrateShort()
            startRestTimer(settings.defaultRestSeconds)
        }
    }

    private fun updateSet(loggedId: String, setId: String, transform: (WorkoutSet) -> WorkoutSet) {
        val current = activeWorkout ?: return
        activeWorkout = current.copy(
            exercises = current.exercises.map { ex ->
                if (ex.id == loggedId) {
                    ex.copy(sets = ex.sets.map { s -> if (s.id == setId) transform(s) else s })
                } else ex
            }
        )
    }

    fun discardActiveWorkout() {
        workoutTimerJob?.cancel()
        skipRestTimer()
        activeWorkout = null
        isLiveWorkoutOpen = false
        elapsedSeconds = 0L
    }

    fun finishActiveWorkout(): WorkoutSummaryResult? {
        val current = activeWorkout ?: return null
        val filteredExercises = current.exercises.mapNotNull { ex ->
            val doneSets = ex.sets.filter { it.isCompleted }
            if (doneSets.isEmpty()) null else ex.copy(sets = doneSets)
        }
        if (filteredExercises.isEmpty()) {
            discardActiveWorkout()
            return null
        }

        // Detect new weight PRs compared to prior history
        val newPrs = mutableListOf<String>()
        for (ex in filteredExercises) {
            val prevBest = getExerciseStats(ex.exerciseId).bestWeight
            val todayBest = ex.sets.maxOfOrNull { it.weightValue() } ?: 0.0
            if (todayBest > 0.0 && todayBest > prevBest) {
                newPrs.add(ex.exerciseName)
            }
        }

        val totalVolume = filteredExercises.sumOf { ex -> ex.sets.sumOf { it.volume() } }
        val completedSets = filteredExercises.sumOf { it.sets.size }

        val log = WorkoutLog(
            id = UUID.randomUUID().toString(),
            name = current.name.ifBlank { "Workout" },
            startTimeMillis = current.startTimeMillis,
            durationSeconds = elapsedSeconds.coerceAtLeast(1L),
            exercises = filteredExercises,
            totalVolume = totalVolume,
            completedSets = completedSets,
            prCount = newPrs.size
        )

        workouts = listOf(log) + workouts
        persist()

        workoutTimerJob?.cancel()
        skipRestTimer()
        activeWorkout = null
        isLiveWorkoutOpen = false
        elapsedSeconds = 0L

        val summary = WorkoutSummaryResult(log, newPrs)
        lastFinishedSummary = summary
        return summary
    }

    fun dismissSummary() {
        lastFinishedSummary = null
    }

    fun deleteWorkoutLog(workoutId: String) {
        workouts = workouts.filterNot { it.id == workoutId }
        persist()
    }

    // --- Timers ---

    private fun startWorkoutTicker() {
        workoutTimerJob?.cancel()
        workoutTimerJob = scope.launch {
            while (activeWorkout != null) {
                val start = activeWorkout?.startTimeMillis ?: break
                elapsedSeconds = ((System.currentTimeMillis() - start) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        }
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        val target = seconds.coerceAtLeast(5)
        restTotalSeconds = target
        restRemainingSeconds = target
        restTimerJob = scope.launch {
            while (restRemainingSeconds > 0) {
                delay(1000L)
                restRemainingSeconds = (restRemainingSeconds - 1).coerceAtLeast(0)
            }
            vibrateRestDone()
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val next = (restRemainingSeconds + deltaSeconds).coerceAtLeast(0)
        restRemainingSeconds = next
        if (next > restTotalSeconds) restTotalSeconds = next
        if (next == 0) restTimerJob?.cancel()
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        restRemainingSeconds = 0
    }

    private fun vibrateShort() {
        vibrateMs(35L)
    }

    private fun vibrateRestDone() {
        vibrateMs(220L)
    }

    private fun vibrateMs(ms: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Exception) {
            // Ignore if device has no vibrator
        }
    }

    // --- Routines & Custom Exercises ---

    fun saveRoutine(routine: Routine) {
        val exists = routines.any { it.id == routine.id }
        routines = if (exists) {
            routines.map { if (it.id == routine.id) routine else it }
        } else {
            listOf(routine) + routines
        }
        persist()
    }

    fun deleteRoutine(routineId: String) {
        routines = routines.filterNot { it.id == routineId }
        persist()
    }

    fun addCustomExercise(name: String, muscleGroup: String, equipment: String): Exercise {
        val exercise = Exercise(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            muscleGroup = muscleGroup,
            equipment = equipment,
            isCustom = true
        )
        customExercises = listOf(exercise) + customExercises
        rebuildExerciseList()
        persist()
        return exercise
    }

    // --- Settings ---

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        settings = transform(settings)
        persist()
    }

    fun exportCsv(): String = repo.exportHistoryCsv(workouts, settings.weightUnit)

    // --- Analytics & Queries ---

    fun getLastSetsForExercise(exerciseId: String): List<WorkoutSet> {
        for (w in workouts) {
            val match = w.exercises.firstOrNull { it.exerciseId == exerciseId }
            if (match != null && match.sets.isNotEmpty()) return match.sets
        }
        return emptyList()
    }

    fun getPreviousSetHint(exerciseId: String, setIndex: Int): String {
        val prev = getLastSetsForExercise(exerciseId).getOrNull(setIndex) ?: return "—"
        val w = prev.weight.ifBlank { "0" }
        val r = prev.reps.ifBlank { "0" }
        return "${w}×${r}"
    }

    fun getExerciseStats(exerciseId: String): ExerciseStats {
        var bestWeight = 0.0
        var best1RM = 0.0
        var bestVolume = 0.0
        var totalSets = 0
        val history = mutableListOf<ExerciseHistoryEntry>()

        for (w in workouts) {
            val matched = w.exercises.filter { it.exerciseId == exerciseId }
            if (matched.isNotEmpty()) {
                val allSets = matched.flatMap { it.sets }.filter { it.isCompleted }
                if (allSets.isNotEmpty()) {
                    history.add(ExerciseHistoryEntry(w.startTimeMillis, w.name, allSets))
                    totalSets += allSets.size
                    for (s in allSets) {
                        val wt = s.weightValue()
                        val rp = s.repsValue()
                        if (wt > bestWeight) bestWeight = wt
                        val vol = wt * rp
                        if (vol > bestVolume) bestVolume = vol
                        if (wt > 0 && rp > 0) {
                            val est = wt * (1.0 + rp / 30.0)
                            if (est > best1RM) best1RM = est
                        }
                    }
                }
            }
        }
        return ExerciseStats(bestWeight, best1RM, bestVolume, totalSets, history)
    }

    fun getMuscleSetCounts(withinDays: Int): Map<String, Int> {
        val cutoff = System.currentTimeMillis() - withinDays * 24L * 3600L * 1000L
        val counts = mutableMapOf<String, Int>()
        for (w in workouts) {
            if (w.startTimeMillis >= cutoff) {
                for (ex in w.exercises) {
                    val done = ex.sets.count { it.isCompleted }
                    if (done > 0) {
                        counts[ex.muscleGroup] = (counts[ex.muscleGroup] ?: 0) + done
                    }
                }
            }
        }
        return counts
    }

    fun getWeeklyActivity(): List<Pair<String, Int>> {
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("EEE", Locale.US)
        val dayKeyFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val setsByDay = mutableMapOf<String, Int>()
        for (w in workouts) {
            val key = dayKeyFmt.format(Date(w.startTimeMillis))
            setsByDay[key] = (setsByDay[key] ?: 0) + w.completedSets
        }
        val result = mutableListOf<Pair<String, Int>>()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        repeat(7) {
            val key = dayKeyFmt.format(cal.time)
            val label = sdf.format(cal.time)
            result.add(label to (setsByDay[key] ?: 0))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    fun getWorkoutsThisWeek(): Int {
        val cutoff = System.currentTimeMillis() - 7L * 24L * 3600L * 1000L
        return workouts.count { it.startTimeMillis >= cutoff }
    }

    fun getCurrentStreakDays(): Int {
        if (workouts.isEmpty()) return 0
        val dayKeyFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val activeDays = workouts.map { dayKeyFmt.format(Date(it.startTimeMillis)) }.toSet()
        val cal = Calendar.getInstance()
        // Allow streak to start today or yesterday
        if (!activeDays.contains(dayKeyFmt.format(cal.time))) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (!activeDays.contains(dayKeyFmt.format(cal.time))) return 0
        }
        var streak = 0
        while (activeDays.contains(dayKeyFmt.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun formatDuration(seconds: Long): String {
        val hrs = seconds / 3600
        val mins = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatVolume(volume: Double): String {
        return when {
            volume >= 10000.0 -> String.format(Locale.US, "%.1fk %s", volume / 1000.0, settings.weightUnit)
            else -> "${volume.roundToInt()} ${settings.weightUnit}"
        }
    }
}
