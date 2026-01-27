package com.example.marketapp.ui.theme.home


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.ui.theme.Pink80
import com.example.marketapp.R

@Composable
fun ProductCard(
    price: String,
    title: String,
    height: Dp
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(8.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color.LightGray)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = price,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // Шапка с поиском и меню
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Pink80,
                    shape = RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 0.dp,
                        bottomStart = 12.dp,
                        bottomEnd = 12.dp
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Поле поиска (с иконкой внутри)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(White,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Внутри поля — Row для текста и иконки
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically

                    ) {
                        Text(
                            text = "Поиск...",
                            color = Color.Gray,
                            modifier = Modifier.weight(1f) // Занимает всё доступное пространство слева
                        )

                        // Иконка поиска — справа
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = "Поиск",
                            tint = Pink80,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Кнопка меню (три линии)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(White,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(8.dp)
                        .clickable {
                            // Переход на экран категорий
                            navController.navigate("categories")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu),
                        contentDescription = "Меню",
                        tint = Pink80,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Список товаров в сетке
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Рекламный баннер (занимает всю ширину)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(Color.LightGray,
                            shape = RoundedCornerShape(12.dp)
                            )
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    // Здесь нужно добавить Image:
                    // Image(
                    //     painter = painterResource(R.drawable.banner_ad),
                    //     contentDescription = "Рекламный баннер",
                    //     contentScale = ContentScale.Crop,
                    //     modifier = Modifier.fillMaxSize()
                    // )
                }
            }

            // Товары — по 2 в ряд
            items(12) { index ->
                ProductCard(
                    price = "1 100 ₽",
                    title = "Название товара",
                    height = 180.dp
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    price: String,
    title: String,
    height: androidx.compose.ui.unit.Dp,
    isBig: Boolean
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isBig) 100.dp else 80.dp)
                    .background(Color.LightGray)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = price,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
            )
        }
    }
}