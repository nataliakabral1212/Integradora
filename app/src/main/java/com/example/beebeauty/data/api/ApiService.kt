package com.example.beebeauty.data.api

import com.example.beebeauty.data.models.LoginRequest
import com.example.beebeauty.data.models.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>
}