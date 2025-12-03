package com.example.beebeauty.data.api

import com.example.beebeauty.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ClienteApiService {
    @GET("clientes/stats")
    suspend fun getClientesStats(): Response<ClienteStatsResponse>

    @GET("clientes")
    suspend fun getClientes(
        @Query("search") searchKeyword: String? = null
    ): Response<RespCliente>

    @GET("clientes/{id}")
    suspend fun getClienteById(
        @Path("id") idCliente: Int
    ): Response<RespClienteUnico>

    @POST("clientes")
    suspend fun createCliente(
        @Body clientePayload: ClientePayload
    ): Response<RespStoreCliente>

    @PUT("clientes/{id}")
    suspend fun updateCliente(
        @Path("id") idCliente: Int,
        @Body clientePayload: ClientePayload
    ): Response<RespGenericCliente>

    @DELETE("clientes/{id}")
    suspend fun deleteCliente(
        @Path("id") idCliente: Int
    ): Response<RespGenericCliente>
}