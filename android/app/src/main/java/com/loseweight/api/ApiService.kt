package com.loseweight.api

import com.loseweight.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<ApiResponse<User>>

    @GET("api/users/{user_id}")
    suspend fun getUser(@Path("user_id") userId: String): Response<ApiResponse<User>>

    @POST("api/couples/code")
    suspend fun createCoupleCode(@Body request: CreateCoupleRequest): Response<ApiResponse<Couple>>

    @POST("api/couples/join")
    suspend fun joinCouple(@Body request: CreateCoupleRequest): Response<ApiResponse<Couple>>

    @GET("api/couples/{user_id}")
    suspend fun getCouple(@Path("user_id") userId: String): Response<ApiResponse<Couple>>

    @GET("api/couples/{user_id}/partner")
    suspend fun getPartnerId(@Path("user_id") userId: String): Response<ApiResponse<String>>

    @POST("api/weights")
    suspend fun addWeight(@Body request: AddWeightRequest): Response<ApiResponse<WeightRecord>>

    @GET("api/weights/{user_id}")
    suspend fun getWeightRecords(@Path("user_id") userId: String): Response<ApiResponse<List<WeightRecord>>>
}

