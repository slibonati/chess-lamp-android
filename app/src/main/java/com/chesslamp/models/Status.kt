package com.chesslamp.models

import com.google.gson.annotations.SerializedName

data class Status(
    val theme: String?,
    val enabled: Boolean,
    // Try both camelCase and snake_case
    @SerializedName(value = "my_turn_color", alternate = ["myTurnColor"])
    val myTurnColor: String,
    @SerializedName(value = "opponent_turn_color", alternate = ["opponentTurnColor"])
    val opponentTurnColor: String,
    @SerializedName(value = "my_turn_brightness", alternate = ["myTurnBrightness"])
    val myTurnBrightness: Int,
    @SerializedName(value = "opponent_turn_brightness", alternate = ["opponentTurnBrightness"])
    val opponentTurnBrightness: Int,
    @SerializedName(value = "gradual_dim_enabled", alternate = ["gradualDimEnabled"])
    val gradualDimEnabled: Boolean,
    @SerializedName(value = "gradual_dim_duration", alternate = ["gradualDimDuration"])
    val gradualDimDuration: Double,
    @SerializedName(value = "current_game_id", alternate = ["currentGameId"])
    val currentGameId: String?,
    @SerializedName(value = "is_my_turn", alternate = ["isMyTurn"])
    val isMyTurn: Boolean?,
    @SerializedName(value = "my_color", alternate = ["myColor"])
    val myColor: String?
)

