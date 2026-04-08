package com.example.marketapp.models

import kotlinx.serialization.Serializable

@Serializable
data class CartAddRequest(
    val userEmail: String,
    val productId: Int,
    val quantity: Int = 1
)