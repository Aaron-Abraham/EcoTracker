package com.example.ecotrack.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// --- Retrofit Data Models ---

data class UserCreate(
    val name: String,
    val baseline_footprint: Double
)

data class UserResponse(
    val id: String,
    val name: String,
    val baseline_footprint: Double
)

data class ActivityCreate(
    val user_id: String,
    val activity_type: String,
    val value: Double
)

data class ActivityLog(
    val id: String,
    val user_id: String,
    val activity_type: String,
    val value: Double,
    val calculated_co2: Double,
    val timestamp: String
)

data class CarbonRecommendation(
    val activity_type: String,
    val recommendation_text: String,
    val potential_savings: Double
)

data class DashboardResponse(
    val user_id: String,
    val baseline_footprint: Double,
    val total_co2_this_month: Double,
    val remaining_budget: Double,
    val recent_activities: List<ActivityLog>,
    val recommendations: List<CarbonRecommendation>
)

// --- Retrofit Interface API ---

interface EcoTrackApi {

    @POST("users/")
    suspend fun createUser(
        @Body userCreate: UserCreate
    ): UserResponse

    @POST("activities/")
    suspend fun logActivity(
        @Body activityCreate: ActivityCreate
    ): ActivityLog

    @GET("dashboard/{user_id}")
    suspend fun getDashboard(
        @Path("user_id") userId: String
    ): DashboardResponse
}
