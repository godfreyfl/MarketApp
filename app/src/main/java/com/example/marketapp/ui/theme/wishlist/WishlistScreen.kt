package com.example.marketapp.ui.theme.wishlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.R

@Composable
fun WishlistScreen(navController: NavController) {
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
                    text = "Товаров: 114",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Основной контент
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Список избранных товаров
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(3) { index ->
                    WishlistItem(
                        title = "Название товара",
                        price = "1 100 ₽"
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistItem(title: String, price: String) {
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

        // Информация о товаре
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = price,
                style = MaterialTheme.typography.bodyMedium,
                color = Pink80,
                fontWeight = MaterialTheme.typography.bodyMedium.fontWeight
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = MaterialTheme.typography.bodyMedium.fontWeight
            )
        }

        // Иконка корзины (добавить в корзину)
        Icon(
            painter = painterResource(R.drawable.ic_cart),
            contentDescription = "Добавить в корзину",
            tint = Color.Gray,
            modifier = Modifier
                .size(24.dp)
                .clickable { /* добавить в корзину */ }
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Иконка корзины (удалить из избранного)
        Icon(
            painter = painterResource(R.drawable.ic_trash),
            contentDescription = "Удалить из избранного",
            tint = Color.Gray,
            modifier = Modifier
                .size(24.dp)
                .clickable { /* удалить из избранного */ }
        )
    }
}