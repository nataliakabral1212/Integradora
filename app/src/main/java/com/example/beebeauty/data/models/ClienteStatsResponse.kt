package com.example.beebeauty.data.models

import com.google.gson.annotations.SerializedName

data class ClienteStatsResponse(
    @SerializedName("total_clientes")
    val totalClientes: Int,
    @SerializedName("clientes_con_citas")
    val clientesConCitas: Int,
    @SerializedName("citas_totales")
    val citasTotales: Int
)