package com.example.marketapp.ui.theme.orders


import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.R
import com.example.marketapp.models.CartItemDto
import com.example.marketapp.network.RetrofitClient
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.ui.theme.home.Product
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.material3.ExperimentalMaterial3Api // Добавлен импорт

@OptIn(ExperimentalMaterial3Api::class) // Добавлена аннотация
@Composable
fun OrderConfirmationScreen(
    navController: NavController,
    cartItems: List<CartItemDto>,
    allProducts: List<Product>?
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var selectedDeliveryPoint by remember { mutableStateOf("") }

    // Список доступных пунктов выдачи
    val deliveryPoints = remember {
        listOf(
            "Пункт выдачи №1 - ул. Ленина, 10",
            "Пункт выдачи №2 - ул. Пушкина, 5",
            "Пункт выдачи №3 - ул. Свободы, 15"
        )
    }

    // Рассчитываем итоговую сумму
    val totalAmount = remember(cartItems, allProducts) {
        cartItems.sumOf { item ->
            allProducts?.find { it.id == item.productId }?.price?.times(item.quantity) ?: 0.0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Заголовок
        Text(
            text = "Подтверждение заказа",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Pink80,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Список товаров
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 4.dp
        ) {
            LazyColumn(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(cartItems) { item ->
                    val product = allProducts?.find { it.id == item.productId }

                    if (product != null) {
                        OrderItem(
                            title = product.title,
                            price = "${product.price} ₽",
                            quantity = item.quantity
                        )
                    }
                }
            }
        }

        // Выбор пункта выдачи
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = "Пункт выдачи",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Кнопка-поле выбора
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color.LightGray),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (selectedDeliveryPoint.isEmpty()) "Выберите пункт выдачи" else selectedDeliveryPoint,
                        color = if (selectedDeliveryPoint.isEmpty()) Color.Gray else Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Открыть список",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Выпадающее меню
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                deliveryPoints.forEach { point ->
                    DropdownMenuItem(
                        text = { Text(point) },
                        onClick = {
                            selectedDeliveryPoint = point
                            expanded = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Итоговая сумма
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Итого:",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Text(
                    text = String.format("%.2f ₽", totalAmount),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Pink80
                )
            }
        }

        // Кнопки действий
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Кнопка "Отмена"
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Pink80, Pink80)
                    )
                )
            ) {
                Text("Отмена", color = Pink80)
            }

            // Кнопка "Подтвердить"
            Button(
                onClick = {
                    if (selectedDeliveryPoint.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Выберите пункт выдачи",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    isLoading = true
                    // Очищаем корзину на сервере
                    clearCart(cartItems) { success ->
                        isLoading = false
                        if (success) {
                            Toast.makeText(
                                context,
                                "Заказ оформлен! Спасибо за покупку 🎉",
                                Toast.LENGTH_LONG
                            ).show()
                            // Возвращаемся на главный экран
                            navController.popBackStack("home", inclusive = false)
                        } else {
                            Toast.makeText(
                                context,
                                "Ошибка оформления заказа",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Pink80),
                shape = RoundedCornerShape(24.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Оформить заказ")
                }
            }
        }
    }
}

@Composable
private fun OrderItem(
    title: String,
    price: String,
    quantity: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Количество
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Pink80.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Pink80
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Название и цена
        Column(
            modifier = Modifier.weight(1f)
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
                style = MaterialTheme.typography.bodySmall,
                color = Pink80,
                fontWeight = FontWeight.Bold
            )
        }

        // Иконка галочки (визуальное подтверждение)
        Icon(
            painter = painterResource(R.drawable.ic_cart),
            contentDescription = "Товар в заказе",
            tint = Pink80,
            modifier = Modifier.size(24.dp)
        )
    }
}

// Функция очистки корзины
private fun clearCart(
    cartItems: List<CartItemDto>,
    onComplete: (Boolean) -> Unit
) {
    if (cartItems.isEmpty()) {
        onComplete(true)
        return
    }

    var remaining = cartItems.size
    var successCount = 0

    cartItems.forEach { item ->
        RetrofitClient.cartService.removeFromCart(item.id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    successCount++
                }
                checkCompletion()
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                checkCompletion()
            }

            private fun checkCompletion() {
                remaining--
                if (remaining == 0) {
                    onComplete(successCount == cartItems.size)
                }
            }
        })
    }
}