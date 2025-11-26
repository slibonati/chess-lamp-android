package com.chesslamp.api

import com.chesslamp.models.Status
import com.chesslamp.models.Theme
import retrofit2.Response
import retrofit2.http.*

interface ChessLampApi {
    @GET("api/status")
    suspend fun getStatus(): Response<Status>
    
    @GET("api/themes")
    suspend fun getThemes(): Response<ThemesResponse>
    
    @POST("api/theme")
    suspend fun setTheme(@Body request: ThemeRequest): Response<ThemeResponse>
    
    @POST("api/brightness")
    suspend fun setBrightness(@Body request: BrightnessRequest): Response<ApiResponse>
    
    @POST("api/dimming")
    suspend fun setDimming(@Body request: DimmingRequest): Response<ApiResponse>
    
    @POST("api/enable")
    suspend fun setEnabled(@Body request: EnableRequest): Response<EnableResponse>
}

data class ThemesResponse(val themes: List<Theme>)
data class ThemeRequest(val theme: String)
data class ThemeResponse(val success: Boolean, val theme: String, val name: String)
data class BrightnessRequest(
    val my_turn_brightness: Int? = null,
    val opponent_turn_brightness: Int? = null
)
data class DimmingRequest(
    val enabled: Boolean? = null,
    val duration: Double? = null
)
data class ApiResponse(val success: Boolean)
data class EnableRequest(val enabled: Boolean)
data class EnableResponse(val success: Boolean, val enabled: Boolean)

