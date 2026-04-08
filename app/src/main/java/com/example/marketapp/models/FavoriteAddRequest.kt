package com.example.marketapp.models

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteAddRequest(
    val userEmail: String,
    val productId: Int
)