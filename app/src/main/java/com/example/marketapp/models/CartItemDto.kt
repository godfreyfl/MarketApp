package com.example.marketapp.models

import kotlinx.serialization.Serializable

@Serializable
data class CartItemDto(
    val id: Int,
    val productId: Int,
    val quantity: Int
)