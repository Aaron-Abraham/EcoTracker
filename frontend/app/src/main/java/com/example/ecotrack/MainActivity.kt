package com.example.ecotrack

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecotrack.ui.screens.DashboardScreen
import com.example.ecotrack.ui.screens.LogActivityScreen
import com.example.ecotrack.ui.theme.EcoTrackTheme
import com.example.ecotrack.viewmodel.EcoTrackViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            EcoTrackTheme {
                val navController = rememberNavController()
                val viewModel: EcoTrackViewModel = viewModel()
                val context = this

                // Collect shared flow toast events
                androidx.compose.runtime.LaunchedEffect(key1 = true) {
                    viewModel.toastEvent.collectLatest { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "dashboard"
                ) {
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToLogActivity = {
                                viewModel.resetLoggingState()
                                navController.navigate("log_activity")
                            }
                        )
                    }
                    composable("log_activity") {
                        LogActivityScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
