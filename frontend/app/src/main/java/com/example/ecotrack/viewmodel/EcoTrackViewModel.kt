package com.example.ecotrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecotrack.api.ActivityCreate
import com.example.ecotrack.api.DashboardResponse
import com.example.ecotrack.api.EcoTrackApi
import com.example.ecotrack.api.UserCreate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Sealed UI State for Dashboard Screen
sealed interface DashboardUiState {
    object Idle : DashboardUiState
    object Loading : DashboardUiState
    data class Success(val dashboardData: DashboardResponse) : DashboardUiState
    data class Error(val errorMessage: String) : DashboardUiState
}

// Sealed UI State for Log Activity Form
sealed interface LogActivityUiState {
    object Idle : LogActivityUiState
    object Loading : LogActivityUiState
    object Success : LogActivityUiState
    data class Error(val errorMessage: String) : LogActivityUiState
}

class EcoTrackViewModel(
    // Injectable Retrofit API for easier testing (with a default fallback)
    private val api: EcoTrackApi = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/") // Default Android Emulator host mapping to localhost
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(EcoTrackApi::class.java)
) : ViewModel() {

    // --- State flows to expose state to Compose ---
    private val _dashboardState = MutableStateFlow<DashboardUiState>(DashboardUiState.Idle)
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    private val _logActivityState = MutableStateFlow<LogActivityUiState>(LogActivityUiState.Idle)
    val logActivityState: StateFlow<LogActivityUiState> = _logActivityState.asStateFlow()

    // SharedFlow to trigger one-time UI events (like showing a Toast or snackbar on success)
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Keep track of the active user ID for the session
    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    init {
        // Automatically create a default user for prototype testing
        initializeDefaultUser()
    }

    private fun initializeDefaultUser() {
        viewModelScope.launch {
            _dashboardState.value = DashboardUiState.Loading
            try {
                // In a real application, we would retrieve a persisted ID from SharedPreferences/DataStore.
                // For this prototype, we'll create a default user profile to ensure endpoints are functional immediately.
                val defaultUser = api.createUser(
                    UserCreate(name = "Jane Doe", baseline_footprint = 450.0)
                )
                _currentUserId.value = defaultUser.id
                // Load the initial dashboard dashboard
                loadDashboard(defaultUser.id)
            } catch (e: Exception) {
                _dashboardState.value = DashboardUiState.Error(
                    "Failed to initialize user: ${e.localizedMessage ?: "Unknown error"}. Make sure backend is running!"
                )
            }
        }
    }

    /**
     * Refreshes the dashboard stats for the current user.
     */
    fun loadDashboard(userId: String) {
        viewModelScope.launch {
            _dashboardState.value = DashboardUiState.Loading
            try {
                val response = api.getDashboard(userId)
                _dashboardState.value = DashboardUiState.Success(response)
            } catch (e: Exception) {
                _dashboardState.value = DashboardUiState.Error(
                    e.localizedMessage ?: "Failed to retrieve dashboard metrics."
                )
            }
        }
    }

    /**
     * Logs a carbon footprint activity.
     */
    fun logActivity(activityType: String, value: Double) {
        val userId = _currentUserId.value
        if (userId == null) {
            viewModelScope.launch {
                _toastEvent.emit("Cannot log activity: User session is not initialized.")
            }
            return
        }

        viewModelScope.launch {
            _logActivityState.value = LogActivityUiState.Loading
            try {
                val requestPayload = ActivityCreate(
                    user_id = userId,
                    activity_type = activityType.lowercase(),
                    value = value
                )
                val loggedActivity = api.logActivity(requestPayload)
                
                _logActivityState.value = LogActivityUiState.Success
                _toastEvent.emit("Logged ${loggedActivity.calculated_co2} kg CO2 successfully!")
                
                // Refresh dashboard to show updated values immediately
                loadDashboard(userId)
            } catch (e: Exception) {
                _logActivityState.value = LogActivityUiState.Error(
                    e.localizedMessage ?: "Failed to save activity log."
                )
            }
        }
    }

    /**
     * Resets the logging UI state to idle (e.g., when navigation happens).
     */
    fun resetLoggingState() {
        _logActivityState.value = LogActivityUiState.Idle
    }
}
