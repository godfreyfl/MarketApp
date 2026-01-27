package com.example.marketapp.ui.theme.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.ui.theme.Pink80

@Composable
fun OrdersScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // Розовая шапка (как на других экранах)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Pink80, shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 0.dp,
                    bottomStart = 12.dp,
                    bottomEnd = 12.dp
                ))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Мои заказы",
                color = White,
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Общее количество заказов
        Text(
            text = "Всего заказов: 4",
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.Start),
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )

        // Список заказов
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(3) { index ->
                when (index) {
                    0 -> OrderCard(
                        orderId = "#12345",
                        date = "25 января 2026",
                        status = "В пути",
                        statusColor = Pink80,
                        items = listOf(
                            OrderItem("Стильная куртка", "1", "1 100 ₽"),
                            OrderItem("Кроссовки Nike", "1", "1 100 ₽"),
                            OrderItem("Парфюм", "1", "1 100 ₽")
                        ),
                        totalPrice = "12 990 ₽",
                        showCancelButton = true
                    )
                    1 -> OrderCard(
                        orderId = "#12344",
                        date = "20 января 2026",
                        status = "Доставлен",
                        statusColor = Color(0xFF4CAF50),
                        items = listOf(
                            OrderItem("Кожаная сумка", "1", "5 990 ₽"),
                            OrderItem("Солнцезащитные очки", "1", "2 990 ₽")
                        ),
                        totalPrice = "8 980 ₽",
                        showCancelButton = false
                    )
                    2 -> OrderCard(
                        orderId = "#12343",
                        date = "15 января 2026",
                        status = "Доставлен",
                        statusColor = Color(0xFF4CAF50),
                        items = listOf(
                            OrderItem("Наручные часы", "1", "12 990 ₽")
                        ),
                        totalPrice = "12 990 ₽",
                        showCancelButton = false
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    orderId: String,
    date: String,
    status: String,
    statusColor: Color,
    items: List<OrderItem>,
    totalPrice: String,
    showCancelButton: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Заголовок заказа
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Заказ $orderId",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = date,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Button(
                    onClick = { /* обработка статуса */ },
                    modifier = Modifier
                        .padding(start = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = statusColor.copy(alpha = 0.1f),
                        contentColor = statusColor
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(text = status, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Список товаров
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items.forEach { item ->
                    OrderItemRow(item)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Итоговая сумма и кнопка
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${items.size} товар(ов)",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = totalPrice,
                    color = Pink80,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showCancelButton) {
                Button(
                    onClick = { /* отмена заказа */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray,
                        contentColor = Pink80
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Отменить")
                }
            }
        }
    }
}

@Composable
fun OrderItemRow(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Изображение товара
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(Color.LightGray.copy(alpha = 0.7f), shape = RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Информация о товаре
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Количество: ${item.quantity}",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Цена
        Text(
            text = item.price,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

data class OrderItem(
    val name: String,
    val quantity: String,
    val price: String
)