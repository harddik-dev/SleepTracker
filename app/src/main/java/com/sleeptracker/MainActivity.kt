// =============================================================================
// MainActivity.kt
// Entry point: sets up Compose + theme + edge-to-edge + nav
// =============================================================================
package com.sleeptracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sleeptracker.ui.screens.DashboardScreen
import com.sleeptracker.ui.theme.SleepTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SleepTrackerTheme {
                val navController = rememberNavController()
                NavHost(
                    navController  = navController,
                    startDestination = "dashboard",
                    modifier       = Modifier.fillMaxSize(),
                ) {
                    composable("dashboard") { DashboardScreen() }
                }
            }
        }
    }
}