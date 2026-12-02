package com.mastery.workout.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MasteryRepository(private val context: Context) {

    private val stateFile: File
        get() = File(context.filesDir, "mastery_state_v1.json")

    fun loadBuiltInExercises(): List<Exercise> {
        return try {
            val raw = context.assets.open("exercises.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Exercise(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            muscleGroup = o.getString("muscleGroup"),
                            equipment = o.getString("equipment"),
                            isCustom = o.optBoolean("isCustom", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            fallbackExercises()
        }
    }

    fun loadAppData(builtInExercises: List<Exercise>): PersistedAppData {
        if (!stateFile.exists()) {
            val defaults = PersistedAppData(
                workouts = emptyList(),
                routines = createStarterRoutines(builtInExercises),
                customExercises = emptyList(),
                settings = UserSettings()
            )
            saveAppData(defaults)
            return defaults
        }
        return try {
            val root = JSONObject(stateFile.readText())
            val workouts = parseWorkouts(root.optJSONArray("workouts") ?: JSONArray())
            val routines = parseRoutines(root.optJSONArray("routines") ?: JSONArray())
            val customExercises = parseExercises(root.optJSONArray("customExercises") ?: JSONArray())
            val s = root.optJSONObject("settings")
            val settings = if (s != null) {
                UserSettings(
                    useLbs = s.optBoolean("useLbs", false),
                    defaultRestSeconds = s.optInt("defaultRestSeconds", 90),
                    darkTheme = s.optBoolean("darkTheme", true)
                )
            } else {
                UserSettings()
            }
            PersistedAppData(workouts, routines, customExercises, settings)
        } catch (_: Exception) {
            PersistedAppData(routines = createStarterRoutines(builtInExercises))
        }
    }

    fun saveAppData(data: PersistedAppData) {
        try {
            val root = JSONObject().apply {
                put("workouts", serializeWorkouts(data.workouts))
                put("routines", serializeRoutines(data.routines))
                put("customExercises", serializeExercises(data.customExercises))
                put(
                    "settings",
                    JSONObject().apply {
                        put("useLbs", data.settings.useLbs)
                        put("defaultRestSeconds", data.settings.defaultRestSeconds)
                        put("darkTheme", data.settings.darkTheme)
                    }
                )
            }
            val tmp = File(context.filesDir, "mastery_state_v1.tmp")
            tmp.writeText(root.toString())
            if (stateFile.exists()) stateFile.delete()
            tmp.renameTo(stateFile)
        } catch (_: Exception) {
            // Best-effort local persistence
        }
    }

    fun exportHistoryCsv(workouts: List<WorkoutLog>, weightUnit: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("date,workout_name,duration_min,exercise,muscle_group,set_index,set_type,weight_$weightUnit,reps,volume")
        for (w in workouts) {
            val dateStr = sdf.format(Date(w.startTimeMillis))
            val durMin = (w.durationSeconds / 60).coerceAtLeast(1)
            for (ex in w.exercises) {
                ex.sets.filter { it.isCompleted }.forEachIndexed { idx, set ->
                    sb.appendLine(
                        listOf(
                            csvEscape(dateStr),
                            csvEscape(w.name),
                            durMin.toString(),
                            csvEscape(ex.exerciseName),
                            csvEscape(ex.muscleGroup),
                            (idx + 1).toString(),
                            set.type.displayName,
                            set.weight.ifBlank { "0" },
                            set.reps.ifBlank { "0" },
                            String.format(Locale.US, "%.1f", set.volume())
                        ).joinToString(",")
                    )
                }
            }
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun createStarterRoutines(all: List<Exercise>): List<Routine> {
        fun findEx(id: String, fallbackName: String, muscle: String, equip: String, sets: Int = 3, reps: Int = 10): RoutineExercise {
            val found = all.firstOrNull { it.id == id }
                ?: all.firstOrNull { it.name.equals(fallbackName, ignoreCase = true) }
            return if (found != null) {
                RoutineExercise(found.id, found.name, found.muscleGroup, found.equipment, sets, reps)
            } else {
                RoutineExercise(id, fallbackName, muscle, equip, sets, reps)
            }
        }

        return listOf(
            Routine(
                id = "routine_push",
                name = "Push Day — Chest & Shoulders",
                folder = "Push / Pull / Legs",
                exercises = listOf(
                    findEx("barbell_bench_press_medium_grip", "Barbell Bench Press - Medium Grip", "Chest", "Barbell", 4, 8),
                    findEx("barbell_incline_bench_press_medium_grip", "Barbell Incline Bench Press - Medium Grip", "Chest", "Barbell", 3, 10),
                    findEx("seated_dumbbell_press", "Seated Dumbbell Press", "Shoulders", "Dumbbell", 3, 10),
                    findEx("side_lateral_raise", "Side Lateral Raise", "Shoulders", "Dumbbell", 3, 15),
                    findEx("triceps_pushdown", "Triceps Pushdown", "Upper Arms", "Cable", 3, 12)
                )
            ),
            Routine(
                id = "routine_pull",
                name = "Pull Day — Back & Biceps",
                folder = "Push / Pull / Legs",
                exercises = listOf(
                    findEx("bent_over_barbell_row", "Bent Over Barbell Row", "Back", "Barbell", 4, 8),
                    findEx("pullups", "Pullups", "Back", "Bodyweight", 3, 10),
                    findEx("wide_grip_lat_pulldown", "Wide-Grip Lat Pulldown", "Back", "Cable", 3, 12),
                    findEx("barbell_curl", "Barbell Curl", "Upper Arms", "Barbell", 3, 10),
                    findEx("face_pull", "Face Pull", "Shoulders", "Cable", 3, 15)
                )
            ),
            Routine(
                id = "routine_legs",
                name = "Leg Day — Strength & Hypertrophy",
                folder = "Push / Pull / Legs",
                exercises = listOf(
                    findEx("barbell_squat", "Barbell Squat", "Thighs", "Barbell", 4, 6),
                    findEx("romanian_deadlift", "Romanian Deadlift", "Thighs", "Barbell", 3, 8),
                    findEx("barbell_hip_thrust", "Barbell Hip Thrust", "Glutes & Hips", "Barbell", 3, 12),
                    findEx("standing_calf_raises", "Standing Calf Raises", "Calves", "Machine", 4, 15),
                    findEx("plank", "Plank", "Core", "Bodyweight", 3, 60)
                )
            ),
            Routine(
                id = "routine_full",
                name = "Full Body Foundation",
                folder = "Full Body",
                exercises = listOf(
                    findEx("barbell_squat", "Barbell Squat", "Thighs", "Barbell", 3, 8),
                    findEx("barbell_bench_press_medium_grip", "Barbell Bench Press - Medium Grip", "Chest", "Barbell", 3, 8),
                    findEx("bent_over_barbell_row", "Bent Over Barbell Row", "Back", "Barbell", 3, 10),
                    findEx("barbell_deadlift", "Barbell Deadlift", "Back", "Barbell", 3, 5),
                    findEx("side_lateral_raise", "Side Lateral Raise", "Shoulders", "Dumbbell", 3, 15),
                    findEx("plank", "Plank", "Core", "Bodyweight", 3, 60)
                )
            )
        )
    }

    private fun fallbackExercises(): List<Exercise> = listOf(
        Exercise("barbell_bench_press_medium_grip", "Barbell Bench Press - Medium Grip", "Chest", "Barbell"),
        Exercise("bent_over_barbell_row", "Bent Over Barbell Row", "Back", "Barbell"),
        Exercise("barbell_squat", "Barbell Squat", "Thighs", "Barbell"),
        Exercise("barbell_deadlift", "Barbell Deadlift", "Back", "Barbell"),
        Exercise("side_lateral_raise", "Side Lateral Raise", "Shoulders", "Dumbbell"),
        Exercise("barbell_curl", "Barbell Curl", "Upper Arms", "Barbell"),
        Exercise("plank", "Plank", "Core", "Bodyweight")
    )

    private fun serializeExercises(list: List<Exercise>): JSONArray = JSONArray().apply {
        for (e in list) {
            put(
                JSONObject().apply {
                    put("id", e.id)
                    put("name", e.name)
                    put("muscleGroup", e.muscleGroup)
                    put("equipment", e.equipment)
                    put("isCustom", e.isCustom)
                }
            )
        }
    }

    private fun parseExercises(arr: JSONArray): List<Exercise> = buildList(arr.length()) {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            add(
                Exercise(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    muscleGroup = o.getString("muscleGroup"),
                    equipment = o.getString("equipment"),
                    isCustom = o.optBoolean("isCustom", true)
                )
            )
        }
    }

    private fun serializeRoutines(list: List<Routine>): JSONArray = JSONArray().apply {
        for (r in list) {
            put(
                JSONObject().apply {
                    put("id", r.id)
                    put("name", r.name)
                    put("folder", r.folder)
                    put(
                        "exercises",
                        JSONArray().apply {
                            for (re in r.exercises) {
                                put(
                                    JSONObject().apply {
                                        put("exerciseId", re.exerciseId)
                                        put("exerciseName", re.exerciseName)
                                        put("muscleGroup", re.muscleGroup)
                                        put("equipment", re.equipment)
                                        put("defaultSets", re.defaultSets)
                                        put("defaultReps", re.defaultReps)
                                        put("defaultWeight", re.defaultWeight)
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }

    private fun parseRoutines(arr: JSONArray): List<Routine> = buildList(arr.length()) {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val exArr = o.optJSONArray("exercises") ?: JSONArray()
            val exList = buildList(exArr.length()) {
                for (j in 0 until exArr.length()) {
                    val eo = exArr.getJSONObject(j)
                    add(
                        RoutineExercise(
                            exerciseId = eo.getString("exerciseId"),
                            exerciseName = eo.getString("exerciseName"),
                            muscleGroup = eo.getString("muscleGroup"),
                            equipment = eo.getString("equipment"),
                            defaultSets = eo.optInt("defaultSets", 3),
                            defaultReps = eo.optInt("defaultReps", 10),
                            defaultWeight = eo.optString("defaultWeight", "")
                        )
                    )
                }
            }
            add(
                Routine(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    folder = o.optString("folder", "My Routines"),
                    exercises = exList
                )
            )
        }
    }

    private fun serializeWorkouts(list: List<WorkoutLog>): JSONArray = JSONArray().apply {
        for (w in list) {
            put(
                JSONObject().apply {
                    put("id", w.id)
                    put("name", w.name)
                    put("startTimeMillis", w.startTimeMillis)
                    put("durationSeconds", w.durationSeconds)
                    put("totalVolume", w.totalVolume)
                    put("completedSets", w.completedSets)
                    put("prCount", w.prCount)
                    put(
                        "exercises",
                        JSONArray().apply {
                            for (ex in w.exercises) {
                                put(
                                    JSONObject().apply {
                                        put("id", ex.id)
                                        put("exerciseId", ex.exerciseId)
                                        put("exerciseName", ex.exerciseName)
                                        put("muscleGroup", ex.muscleGroup)
                                        put("equipment", ex.equipment)
                                        put("notes", ex.notes)
                                        put(
                                            "sets",
                                            JSONArray().apply {
                                                for (s in ex.sets) {
                                                    put(
                                                        JSONObject().apply {
                                                            put("id", s.id)
                                                            put("weight", s.weight)
                                                            put("reps", s.reps)
                                                            put("type", s.type.name)
                                                            put("isCompleted", s.isCompleted)
                                                        }
                                                    )
                                                }
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }

    private fun parseWorkouts(arr: JSONArray): List<WorkoutLog> = buildList(arr.length()) {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val exArr = o.optJSONArray("exercises") ?: JSONArray()
            val exList = buildList(exArr.length()) {
                for (j in 0 until exArr.length()) {
                    val eo = exArr.getJSONObject(j)
                    val sArr = eo.optJSONArray("sets") ?: JSONArray()
                    val sList = buildList(sArr.length()) {
                        for (k in 0 until sArr.length()) {
                            val so = sArr.getJSONObject(k)
                            val type = try {
                                SetType.valueOf(so.optString("type", "NORMAL"))
                            } catch (_: Exception) {
                                SetType.NORMAL
                            }
                            add(
                                WorkoutSet(
                                    id = so.optString("id", "$j-$k"),
                                    weight = so.optString("weight", ""),
                                    reps = so.optString("reps", ""),
                                    type = type,
                                    isCompleted = so.optBoolean("isCompleted", false)
                                )
                            )
                        }
                    }
                    add(
                        LoggedExercise(
                            id = eo.optString("id", "$i-$j"),
                            exerciseId = eo.getString("exerciseId"),
                            exerciseName = eo.getString("exerciseName"),
                            muscleGroup = eo.getString("muscleGroup"),
                            equipment = eo.getString("equipment"),
                            notes = eo.optString("notes", ""),
                            sets = sList
                        )
                    )
                }
            }
            add(
                WorkoutLog(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    startTimeMillis = o.getLong("startTimeMillis"),
                    durationSeconds = o.getLong("durationSeconds"),
                    exercises = exList,
                    totalVolume = o.optDouble("totalVolume", 0.0),
                    completedSets = o.optInt("completedSets", 0),
                    prCount = o.optInt("prCount", 0)
                )
            )
        }
    }
}
