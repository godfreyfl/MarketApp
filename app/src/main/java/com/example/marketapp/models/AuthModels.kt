package com.example.marketapp.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String
)

@Serializable
data class ErrorResponse(
    val message: String
)