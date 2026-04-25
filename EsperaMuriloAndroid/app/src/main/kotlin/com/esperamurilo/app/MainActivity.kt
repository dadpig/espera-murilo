package com.esperamurilo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.esperamurilo.app.designsystem.EsperaTheme
import com.esperamurilo.app.ui.TimePickerScreen
import com.esperamurilo.app.ui.TimerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            EsperaTheme {
                EsperaApp()
            }
        }
    }
}

private object Routes {
    const val PICKER = "picker"
    const val TIMER = "timer/{seconds}"
    fun timer(seconds: Double) = "timer/$seconds"
}

@Composable
private fun EsperaApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.PICKER) {
        composable(Routes.PICKER) {
            TimePickerScreen(
                onStart = { seconds ->
                    navController.navigate(Routes.timer(seconds))
                }
            )
        }
        composable(Routes.TIMER) { entry ->
            val seconds = entry.arguments
                ?.getString("seconds")
                ?.toDoubleOrNull()
                ?: 30.0
            TimerScreen(
                totalSeconds = seconds,
                onClose = { navController.popBackStack() }
            )
        }
    }
}
