package com.example.beebeauty.network

import com.example.beebeauty.data.api.ClienteApiService
import com.example.beebeauty.data.repository.ClienteRepository
import com.example.beebeauty.data.api.ApiClient

object ApiServiceModule {
    val clienteApiService: ClienteApiService by lazy {
        ApiClient.retrofit.create(ClienteApiService::class.java)
    }
    val clienteRepository: ClienteRepository by lazy {
        ClienteRepository(clienteApiService)
    }
}