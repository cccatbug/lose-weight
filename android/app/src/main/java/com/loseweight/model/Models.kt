package com.loseweight.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)

data class User(
    val id: String,
    val username: String,
    val height: Double?,
    @SerializedName("created_at")
    val createdAt: String
)

data class WeightRecord(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    val weight: Double,
    @SerializedName("recorded_at")
    val recordedAt: String
)

data class Couple(
    val id: String,
    @SerializedName("user1_id")
    val user1Id: String,
    @SerializedName("user2_id")
    val user2Id: String,
    val code: String,
    @SerializedName("created_at")
    val createdAt: String
)

data class CreateUserRequest(
    val username: String,
    val height: Double?
)

data class CreateCoupleRequest(
    val code: String,
    @SerializedName("user_id")
    val userId: String
)

data class AddWeightRequest(
    @SerializedName("user_id")
    val userId: String,
    val weight: Double
)

