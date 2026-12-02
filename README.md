# Mastery — Android Gym Workout Tracker

**Mastery** is an offline-first, open-source Android gym workout tracker built with **Kotlin** and **Jetpack Compose (Material 3)**.

## Features
- **Live Workout Logger**: Track sets, weight (`kg`/`lb`), reps, set types (`Normal`, `Warm-up`, `Drop`, `Failure`), previous-session hints, per-exercise notes, and live duration & volume counters.
- **Built-in Rest Timer**: Automatic countdown timer on set completion with `-15s`, `+15s`, `Skip`, custom presets (`60s`–`180s`), and haptic vibration alerts.
- **876-Exercise Library**: Searchable and filterable by muscle group and equipment, plus custom exercise creation, Personal Record (PR) tracking, and estimated 1RM stats.
- **Custom Routines & Folders**: Create, edit, and organize routines into folders (includes starter *Push / Pull / Legs* and *Full Body* templates).
- **Workout History & Repeat**: Full session log with PR badges, workout breakdown, and one-tap *Repeat Workout*.
- **Interactive Muscle Heatmap & Analytics**: Custom Jetpack Compose Canvas front/back muscle heatmap shaded by 7-day or 30-day set volume, weekly activity bar chart, streak counter, Dark/Light theme toggle, and **CSV Export**.

## Tech Stack
- **Language**: Kotlin 2.0
- **UI**: Jetpack Compose + Material 3 + Custom Canvas
- **Storage**: Local JSON persistence (100% offline, zero accounts or telemetry)
- **Min SDK**: 26 (Android 8.0+) · **Target SDK**: 34 (Android 14)

## Build from Source
1. Install JDK 17 and the Android SDK (Platform 34 & Build-Tools 34.0.0).
2. Set `ANDROID_HOME` or add `local.properties` with `sdk.dir=/path/to/Android/Sdk`.
3. Build the APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Or for a release APK:
   ```bash
   ./gradlew assembleRelease
   ```

## Data Attribution & License
- Application source code is licensed under the **[MIT License](LICENSE)**.
- Built-in exercise catalog (`app/src/main/assets/exercises.json`) is derived from the public-domain [free-exercise-db](https://github.com/yuhonas/free-exercise-db) dataset ([The Unlicense](https://unlicense.org/)).
