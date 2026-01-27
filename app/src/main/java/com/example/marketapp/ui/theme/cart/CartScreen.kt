package com.example.marketapp.ui.theme.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.R

@Composable
fun CartScreen(navController: NavController) {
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
                    // Иконка тележки (слева)
                    Icon(
                        painter = painterResource(R.drawable.ic_cart),
                        contentDescription = "Корзина",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Корзина",
                        color = White,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }

                // Адрес пункта выдачи (в белом поле)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "3 товара",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            // Список товаров
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(3) { index ->
                    CartItem(
                        title = "Название товара",
                        price = "1 100 ₽"
                    )
                }
            }

            // Кнопка оформления (розовая)
            Button(
                onClick = { /* оформить заказ */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink80,
                    contentColor = White
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Оформить")
            }
        }
    }
}

@Composable
fun CartItem(title: String, price: String) {
    var isChecked by remember { mutableStateOf(false) }
    var quantity by remember { mutableStateOf(1) }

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
                    fontWeight = FontWeight.Medium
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
                            if (quantity > 1) quantity -= 1
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Количество
                Text(
                    text = quantity.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                // Кнопка "+"
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Pink80, RoundedCornerShape(8.dp))
                        .clickable { quantity += 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        color = Pink80,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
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
                    .clickable { /* удалить товар */ }
            )
        }
    }
}