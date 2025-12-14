package com.example.marketapp.ui.theme.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun ProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Имя пользователя
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(modifier = Modifier.size(48.dp)) { /* Иконка профиля */ }
            Text("Имя пользователя", modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопки-меню
        Button(
            onClick = { /* navigate to deliveries */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Доставки")
        }
        Button(
            onClick = { /* navigate to favorites */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Избранное")
        }
        Button(
            onClick = { /* navigate to purchases */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Купленные товары")
        }
        Button(
            onClick = { /* navigate to questions */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Вопросы")
        }
        Button(
            onClick = { /* navigate to info */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Информация")
        }
    }
}