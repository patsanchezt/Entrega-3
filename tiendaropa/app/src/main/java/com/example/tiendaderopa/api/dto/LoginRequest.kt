package com.example.tiendaderopa.api.dto

/**
 * DTO para la solicitud de login
 */
data class LoginRequest(
    val rut: String,
    val password: String
)
