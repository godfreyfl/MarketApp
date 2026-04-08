package com.example.marketapp.ui.theme.cart

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.R
import com.example.marketapp.UserSession
import com.example.marketapp.models.CartItemDto
import com.example.marketapp.network.RetrofitClient
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.ui.theme.home.Product
import com.example.marketapp.ui.theme.home.productService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun CartScreen(navController: NavController) {
    val context = LocalContext.current
    val userEmail = UserSession.getCurrentEmail(context)
    var cartItems by remember { mutableStateOf<List<CartItemDto>?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val allProducts = remember { mutableStateOf<List<Product>?>(null) }

    // Загрузка корзины при открытии экрана
    LaunchedEffect(userEmail) {
        if (userEmail == null) return@LaunchedEffect

        isLoading = true

        if (allProducts.value == null) {
            productService.getAllProducts().enqueue(object : Callback<List<Product>> {
                override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                    if (response.isSuccessful) {
                        allProducts.value = response.body()
                    }
                }
                override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                    // Игнорируем ошибку загрузки товаров — корзина всё равно отобразится
                }
            })
        }

        // Загружаем товары из корзины
        RetrofitClient.cartService.getCart(userEmail).enqueue(object : Callback<List<CartItemDto>> {
            override fun onResponse(call: Call<List<CartItemDto>>, response: Response<List<CartItemDto>>) {
                isLoading = false
                if (response.isSuccessful) {
                    cartItems = response.body()
                }
            }
            override fun onFailure(call: Call<List<CartItemDto>>, t: Throwable) {
                isLoading = false
                Toast.makeText(context, "Ошибка загрузки корзины: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // Шапка (розовая)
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
            Column (
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cart),
                        contentDescription = "Корзина",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Корзина", color = White, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.weight(1f))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(White, shape = RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = "Локация",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Адрес пункта выдачи", color = Color.Gray)
                }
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

                cartItems.isNullOrEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cart),
                                contentDescription = "Пустая корзина",
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Корзина пуста", color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Добавьте товары с главной страницы", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "${cartItems?.size ?: 0} товар${when (cartItems?.size ?: 0) {
                                1 -> ""
                                in 2..4 -> "а"
                                else -> "ов"
                            }}",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = Color.Gray
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(cartItems ?: emptyList()) { item ->
                                // === НОВОЕ: Находим реальный товар по productId ===
                                val product = allProducts.value?.find { it.id == item.productId }

                                // Отображаем реальные данные или заглушку
                                CartItem(
                                    title = product?.title ?: "Товар #${item.productId}",
                                    price = product?.let { "${it.price} ₽" } ?: "Цена неизвестна",
                                    quantity = item.quantity,
                                    onRemove = {
                                        RetrofitClient.cartService.removeFromCart(item.id).enqueue(object : Callback<Void> {
                                            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                                                if (response.isSuccessful) {
                                                    cartItems = cartItems?.filter { it.id != item.id }
                                                } else {
                                                    Toast.makeText(context, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            override fun onFailure(call: Call<Void>, t: Throwable) {
                                                Toast.makeText(context, "Ошибка сети", Toast.LENGTH_SHORT).show()
                                            }
                                        })
                                    }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (cartItems.isNullOrEmpty()) {
                                    Toast.makeText(context, "Корзина пуста", Toast.LENGTH_SHORT).show()
                                } else if (allProducts.value == null) {
                                    Toast.makeText(context, "Не удалось загрузить данные товаров", Toast.LENGTH_SHORT).show()
                                } else {
                                    // Сохраняем данные корзины и товаров в state
                                    navController.currentBackStackEntry?.savedStateHandle?.set("cart_items", cartItems)
                                    navController.currentBackStackEntry?.savedStateHandle?.set("all_products", allProducts.value)

                                    // Переходим на экран подтверждения заказа
                                    navController.navigate("order_confirmation")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink80, contentColor = White),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("Оформить (${cartItems?.size ?: 0} товар${when (cartItems?.size ?: 0) {
                                1 -> ""
                                in 2..4 -> "а"
                                else -> "ов"
                            }})")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItem(
    title: String,
    price: String,
    quantity: Int = 1,
    onRemove: () -> Unit = {}
) {
    var isChecked by remember { mutableStateOf(true) }
    var currentQuantity by remember { mutableStateOf(quantity) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Чекбокс для выбора товара (слева)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(
                        width = 1.5.dp,
                        color = if (isChecked) Pink80 else Color.Gray,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { isChecked = !isChecked },
                contentAlignment = Alignment.Center
            ) {
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Выбрано",
                        tint = Pink80,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Изображение товара
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color.LightGray.copy(alpha = 0.7f))
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Информация о товаре
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = price,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Pink80,
                    fontWeight = FontWeight.Bold
                )
            }

            // Управление количеством
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Кнопка "-"
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .clickable {
                            if (currentQuantity > 1) currentQuantity -= 1
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("-", color = Color.Gray)
                }

                // Количество
                Text(currentQuantity.toString(), fontWeight = FontWeight.Bold)

                // Кнопка "+"
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Pink80, RoundedCornerShape(8.dp))
                        .clickable { currentQuantity += 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Pink80, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Иконка для удаления
            Icon(
                painter = painterResource(R.drawable.ic_trash),
                contentDescription = "Удалить",
                tint = Color.Gray,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onRemove() }
            )
        }
    }
}