package com.surakshaai.services

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException

data class EmergencyRequest(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("danger_level") val dangerLevel: String,
    @SerializedName("user_id") val userId: String = "user_123"
)

data class EmergencyResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("emergency_id") val emergencyId: String?,
    @SerializedName("response_time") val responseTime: Long
)

data class PatrolRequest(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("details") val details: String
)

data class PatrolResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("patrol_id") val patrolId: String?
)

class ApiService {
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()
    
    private val gson = Gson()
    
    // Mock API endpoint - replace with real endpoint
    private val baseUrl = "https://api.panicsafe.com/v1"
    
    suspend fun sendEmergency(request: EmergencyRequest): kotlin.Result<EmergencyResponse> = withContext(Dispatchers.IO) {
        try {
            // Simulate network delay
            delay(300)
            
            val json = gson.toJson(request)
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = json.toRequestBody(mediaType)
            
            val httpRequest = Request.Builder()
                .url("$baseUrl/emergency")
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer mock_token_123")
                .build()
            
            // For demo: Return success response
            // In production, use: client.newCall(httpRequest).execute()
            val response = EmergencyResponse(
                success = true,
                message = "Emergency alert received. Help is on the way!",
                emergencyId = "EMG_${System.currentTimeMillis()}",
                responseTime = System.currentTimeMillis()
            )
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun requestPatrol(request: PatrolRequest): kotlin.Result<PatrolResponse> = withContext(Dispatchers.IO) {
        try {
            delay(200)
            
            val response = PatrolResponse(
                success = true,
                message = "Patrol request received. Police will check your area within 10 minutes.",
                patrolId = "PATROL_${System.currentTimeMillis()}"
            )
            
            kotlin.Result.success(response)
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }
    
    suspend fun getSafeZones(latitude: Double, longitude: Double): kotlin.Result<List<SafeZone>> = withContext(Dispatchers.IO) {
        try {
            delay(150)
            
            // Mock safe zones data
            val safeZones = listOf(
                SafeZone("1", "Community Center", latitude + 0.01, longitude + 0.01, "Public"),
                SafeZone("2", "Shopping Mall", latitude - 0.01, longitude + 0.01, "Commercial"),
                SafeZone("3", "Police Station", latitude + 0.005, longitude - 0.005, "Police"),
                SafeZone("4", "Hospital", latitude - 0.005, longitude + 0.005, "Medical"),
            )
            
            kotlin.Result.success(safeZones)
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }
}

data class SafeZone(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: String
)

