package com.example.beebeauty.data.models

import com.google.gson.annotations.SerializedName
data class Cliente(
    @SerializedName("id_cliente")
    val idCliente: Int,
    @SerializedName("id_usuario")
    val idUsuario: Int,
    val nombre: String,
    val correo: String,
    val telefono: String,
    @SerializedName("numero_reservaciones")
    val numeroReservaciones: Int,
    @SerializedName("ultima_visita")
    val ultimaVisita: String?,
    @SerializedName("fecha_creacion")
    val fechaCreacion: String,
    @SerializedName("contrasena_temporal")
    val contrasenaTemporal: String? = null
)
data class RespCliente(
    val success: Boolean,
    val data: List<Cliente>,
    val total: Int
)

data class RespClienteUnico(
    val success: Boolean,
    val data: Cliente
)
data class RespStoreCliente(
    val success: Boolean,
    val message: String,
    val data: Cliente
)
data class RespGenericCliente(
    val success: Boolean,
    val message: String,
    val data: Cliente?
)

data class ClientePayload(
    val nombre: String,
    val correo: String,
    val telefono: String
)