package com.example.marketapp.ui.theme.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun CartScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Адрес пункта выдачи
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(modifier = Modifier.size(24.dp)) { /* Иконка локации */ }
            Text("Адрес пункта выдачи", modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("3 товара", modifier = Modifier.align(Alignment.CenterHorizontally))

        // Список товаров
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(3) { index ->
                CartItem(
                    title = "Название товара",
                    price = "1 100 ₽"
                )
            }
        }

        // Кнопка оформления
        Button(
            onClick = { /* оформить заказ */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text("Оформить")
        }
    }
}

@Composable
fun CartItem(title: String, price: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) { /* Изображение */ }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = price)
            Text(text = title)
        }
        Spacer(modifier = Modifier.weight(1f))
        Row {
            Button(onClick = { /* уменьшить */ }) { Text("-") }
            Text("1", modifier = Modifier.padding(horizontal = 8.dp))
            Button(onClick = { /* увеличить */ }) { Text("+") }
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(24.dp)) { /* Иконка корзины */ }
        }
    }
}