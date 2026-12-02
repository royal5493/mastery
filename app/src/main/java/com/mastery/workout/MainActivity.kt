package com.mastery.workout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.mastery.workout.state.MasteryStore
import com.mastery.workout.ui.screens.*
import com.mastery.workout.ui.theme.MasteryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = MasteryStore(applicationContext)
        setContent {
            MasteryTheme(darkTheme = store.settings.darkTheme) {
                MasteryApp(store)
            }
        }
    }
}

private enum class MainTab(val label: String, val icon: ImageVector) {
    WORKOUT("Workout", Icons.Rounded.FitnessCenter),
    EXERCISES("Exercises", Icons.AutoMirrored.Rounded.ListAlt),
    HISTORY("History", Icons.Rounded.History),
    PROFILE("Profile", Icons.Rounded.Person)
}

@Composable
fun MasteryApp(store: MasteryStore) {
    var currentTab by remember { mutableStateOf(MainTab.WORKOUT) }

    if (store.isLiveWorkoutOpen && store.activeWorkout != null) {
        LiveWorkoutScreen(store = store)
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.WORKOUT -> WorkoutScreen(store)
                    MainTab.EXERCISES -> ExercisesScreen(store)
                    MainTab.HISTORY -> HistoryScreen(store)
                    MainTab.PROFILE -> ProfileScreen(store)
                }
            }
        }
    }

    store.lastFinishedSummary?.let { summary ->
        WorkoutSummaryDialog(
            summary = summary,
            store = store,
            onDismiss = { store.dismissSummary() }
        )
    }
}
