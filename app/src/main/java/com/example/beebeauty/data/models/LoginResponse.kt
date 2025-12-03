package com.example.beebeauty.data.models

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: User?
) {
    data class User(
        val id: Int,
        val nombre: String,
        val correo: String,
        val rol: String
    )
}