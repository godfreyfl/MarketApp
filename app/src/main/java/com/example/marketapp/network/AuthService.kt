package com.example.marketapp.network

import com.example.marketapp.models.*
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.*

interface AuthService {
    @POST("login")
    fun login(@Body request: LoginRequest): retrofit2.Call<AuthResponse>

    @POST("register")
    fun register(@Body request: RegisterRequest): retrofit2.Call<AuthResponse>
}

interface CartService {
    @POST("cart/add")
    fun addToCart(@Body request: CartAddRequest): retrofit2.Call<Void>

    @GET("cart/{email}")
    fun getCart(@Path("email") email: String): retrofit2.Call<List<CartItemDto>>

    @DELETE("cart/{id}")
    fun removeFromCart(@Path("id") id: Int): retrofit2.Call<Void>
}

interface FavoriteService {
    @POST("favorites/add")
    fun addToFavorites(@Body request: FavoriteAddRequest): retrofit2.Call<Void>

    @GET("favorites/{email}")
    fun getFavorites(@Path("email") email: String): retrofit2.Call<List<FavoriteItemDto>>

    @DELETE("favorites/{id}")
    fun removeFromFavorites(@Path("id") id: Int): retrofit2.Call<Void>
}

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/" // для эмулятора

    // Настройка Kotlin Serialization
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val authService by lazy { retrofit.create(AuthService::class.java) }
    val cartService by lazy { retrofit.create(CartService::class.java) }
    val favoriteService by lazy { retrofit.create(FavoriteService::class.java) }
}