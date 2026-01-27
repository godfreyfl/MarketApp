package com.example.marketapp.ui.theme.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight

@Composable
fun ProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Розовая шапка с иконкой пользователя и именем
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Иконка пользователя - квадратная с закругленными углами
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_user),
                        contentDescription = "Пользователь",
                        tint = Pink80,
                        modifier = Modifier
                            .size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Имя пользователя
                Text(
                    text = "Имя пользователя",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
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
            // Категории
            CategoryButton(
                text = "Заказы",
                onClick = { navController.navigate("orders") }
            )
            CategoryButton(
                text = "Покупки",
                onClick = { /* navigate to purchases */ }
            )
            CategoryButton(
                text = "Настройки",
                onClick = { /* navigate to settings */ }
            )
            CategoryButton(
                text = "Информация",
                onClick = { /* navigate to info */ }
            )
        }
    }
}

@Composable
fun CategoryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Pink80,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold  // Жирное начертание

        )
    }
}