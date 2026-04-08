package com.example.marketapp.models

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteItemDto(
    val id: Int,
    val productId: Int
)