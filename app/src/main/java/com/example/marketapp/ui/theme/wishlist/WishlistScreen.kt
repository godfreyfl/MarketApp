package com.example.marketapp.ui.theme.wishlist

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.R
import com.example.marketapp.UserSession
import com.example.marketapp.models.CartAddRequest
import com.example.marketapp.models.FavoriteItemDto
import com.example.marketapp.network.RetrofitClient
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.ui.theme.home.Product
import com.example.marketapp.ui.theme.home.productService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun WishlistScreen(navController: NavController) {
    val context = LocalContext.current
    val userEmail = UserSession.getCurrentEmail(context)
    var wishlistItems by remember { mutableStateOf<List<FavoriteItemDto>?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // === ИСПРАВЛЕНО: ГЛОБАЛЬНЫЙ КЭШ ТОВАРОВ (общий для всего приложения) ===
    val allProducts = remember { mutableStateOf<List<Product>?>(null) }

    // Загрузка товаров из каталога (делаем это НЕЗАВИСИМО от загрузки избранного)
    LaunchedEffect(Unit) {
        if (allProducts.value == null) {
            productService.getAllProducts().enqueue(object : Callback<List<Product>> {
                override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                    if (response.isSuccessful) {
                        allProducts.value = response.body()
                        Log.d("WishlistScreen", "Загружено ${response.body()?.size} товаров из каталога")
                    } else {
                        Log.e("WishlistScreen", "Ошибка загрузки каталога: ${response.code()}")
                    }
                }
                override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                    Log.e("WishlistScreen", "Ошибка сети при загрузке каталога: ${t.message}")
                }
            })
        }
    }

    // Загрузка избранного при открытии экрана
    LaunchedEffect(userEmail) {
        if (userEmail == null) {
            error = "Пользователь не авторизован"
            return@LaunchedEffect
        }

        isLoading = true
        RetrofitClient.favoriteService.getFavorites(userEmail).enqueue(object : Callback<List<FavoriteItemDto>> {
            override fun onResponse(call: Call<List<FavoriteItemDto>>, response: Response<List<FavoriteItemDto>>) {
                isLoading = false
                if (response.isSuccessful) {
                    wishlistItems = response.body()
                    Log.d("WishlistScreen", "Загружено ${response.body()?.size} товаров в избранном")
                } else {
                    error = "Ошибка загрузки избранного: ${response.code()}"
                    Log.e("WishlistScreen", "Ошибка сервера: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<FavoriteItemDto>>, t: Throwable) {
                isLoading = false
                error = "Нет подключения к серверу"
                Log.e("WishlistScreen", "Ошибка сети избранного: ${t.message}")
                Toast.makeText(context, "Ошибка загрузки избранного: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Розовая шапка
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Pink80, shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 0.dp,
                    bottomStart = 12.dp,
                    bottomEnd = 12.dp
                ))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_heart),
                        contentDescription = "Избранное",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Избранные товары",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "Товаров: ${wishlistItems?.size ?: 0}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Основной контент
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Pink80)
                    }
                }

                error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ошибка: $error", color = Color.Red)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { /* повторить загрузку */ },
                                colors = ButtonDefaults.buttonColors(containerColor = Pink80)
                            ) {
                                Text("Повторить")
                            }
                        }
                    }
                }

                wishlistItems.isNullOrEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(R.drawable.ic_heart),
                                contentDescription = "Пустое избранное",
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Избранное пусто", color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Добавляйте товары с главной страницы", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(wishlistItems!!) { item ->
                            // === ИСПРАВЛЕНО: Ищем товар в кэше с отладочным логом ===
                            val product = allProducts.value?.find { it.id == item.productId }
                            Log.d("WishlistScreen", "Поиск товара: id=${item.productId}, найден=${product != null}, название=${product?.title}")

                            WishlistItem(
                                title = product?.title ?: "Товар #${item.productId}",
                                price = product?.let { "${it.price} ₽" } ?: "Цена неизвестна",
                                onAddToCart = {
                                    val request = CartAddRequest(
                                        userEmail = userEmail!!,
                                        productId = item.productId,
                                        quantity = 1
                                    )

                                    RetrofitClient.cartService.addToCart(request).enqueue(object : Callback<Void> {
                                        override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                            if (response.isSuccessful) {
                                                Toast.makeText(context, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Ошибка добавления в корзину", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        override fun onFailure(call: Call<Void>, t: Throwable) {
                                            Toast.makeText(context, "Нет подключения к серверу", Toast.LENGTH_SHORT).show()
                                        }
                                    })
                                },
                                onRemove = {
                                    RetrofitClient.favoriteService.removeFromFavorites(item.id).enqueue(object : Callback<Void> {
                                        override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                            if (response.isSuccessful) {
                                                wishlistItems = wishlistItems?.filter { it.id != item.id }
                                                Toast.makeText(context, "Товар удалён из избранного", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Ошибка удаления из избранного", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        override fun onFailure(call: Call<Void>, t: Throwable) {
                                            Toast.makeText(context, "Нет подключения к серверу", Toast.LENGTH_SHORT).show()
                                        }
                                    })
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistItem(
    title: String,
    price: String,
    onAddToCart: () -> Unit = {},
    onRemove: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Изображение товара
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color.LightGray.copy(alpha = 0.7f))
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Информация о товаре (ИСПРАВЛЕНО: сначала цена, потом название — как в вашем дизайне)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = price,
                style = MaterialTheme.typography.bodyMedium,
                color = Pink80,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Иконка корзины (добавить в корзину)
        Icon(
            painter = painterResource(R.drawable.ic_cart),
            contentDescription = "Добавить в корзину",
            tint = Color.Gray,
            modifier = Modifier
                .size(24.dp)
                .clickable { onAddToCart() }
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Иконка корзины (удалить из избранного)
        Icon(
            painter = painterResource(R.drawable.ic_trash),
            contentDescription = "Удалить из избранного",
            tint = Color.Gray,
            modifier = Modifier
                .size(24.dp)
                .clickable { onRemove() }
        )
    }
}