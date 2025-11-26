package com.chesslamp.models

import com.google.gson.annotations.SerializedName

data class Theme(
    val id: String,
    val name: String,
    // Try both camelCase and snake_case
    @SerializedName(value = "my_turn_color", alternate = ["myTurnColor"])
    val myTurnColor: String,
    @SerializedName(value = "opponent_turn_color", alternate = ["opponentTurnColor"])
    val opponentTurnColor: String,
    @SerializedName(value = "my_turn_brightness", alternate = ["myTurnBrightness"])
    val myTurnBrightness: Int,
    @SerializedName(value = "opponent_turn_brightness", alternate = ["opponentTurnBrightness"])
    val opponentTurnBrightness: Int
)

