package com.example.beebeauty.data.repository

import com.example.beebeauty.data.api.ApiClient
import com.example.beebeauty.data.models.LoginRequest
import com.example.beebeauty.data.models.LoginResponse
import retrofit2.Response

class AuthRepository {
    private val apiService = ApiClient.apiService

    suspend fun login(username: String, password: String): Response<LoginResponse> {
        return apiService.login(LoginRequest(username, password))
    }
}