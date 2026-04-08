package com.example.marketapp.ui.theme.home

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.marketapp.R
import com.example.marketapp.UserSession
import com.example.marketapp.models.CartAddRequest
import com.example.marketapp.models.FavoriteAddRequest
import com.example.marketapp.network.RetrofitClient
import com.example.marketapp.ui.theme.Pink80
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Модель данных для товара
data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String
)

// Интерфейс API сервиса
interface ProductService {
    @GET("products")
    fun getAllProducts(): Call<List<Product>>
}

// Создание экземпляра Retrofit (исправлен базовый URL)
val retrofit = Retrofit.Builder()
    .baseUrl("https://fakestoreapi.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val productService = retrofit.create(ProductService::class.java)

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // В начале HomeScreen
    var favorites by remember { mutableStateOf(setOf<Int>()) }
    var cartItems by remember { mutableStateOf(setOf<Int>()) }

    // Задание 2: Сохранение текста при повороте экрана
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    var products by remember { mutableStateOf<List<Product>?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Exception?>(null) }

    // Получаем историю поиска из SharedPreferences
    val searchHistory = remember(context) {
        getSearchHistory(context)
    }

    // Handler для debounce (Задание 3)
    val handler = remember { Handler(Looper.getMainLooper()) }
    val searchRunnable = remember {
        Runnable {
            if (searchQuery.isNotEmpty()) {
                performSearch(searchQuery, onLoading = { isLoading = it }, onSuccess = { products = it }, onError = { error = it })
                // Добавляем в историю после успешного поиска
                addToSearchHistory(context, searchQuery)
            } else {
                // При пустом запросе показываем все товары
                loadAllProducts(onLoading = { isLoading = it }, onSuccess = { products = it }, onError = { error = it })
            }
        }
    }

    // Загрузка товаров при старте
    LaunchedEffect(Unit) {
        loadAllProducts(onLoading = { isLoading = it }, onSuccess = { products = it }, onError = { error = it })
    }

    // Debounce: при изменении текста сбрасываем таймер и запускаем новый (Задание 3)
    LaunchedEffect(searchQuery) {
        handler.removeCallbacks(searchRunnable)
        if (searchQuery.isEmpty()) {
            // При очистке сразу показываем все товары
            handler.post(searchRunnable)
        } else {
            // При вводе ждём 2 секунды
            handler.postDelayed(searchRunnable, 2000)
        }
    }

    // Фильтрация товаров (локальная, для демонстрации)
    val filteredProducts = remember(products, searchQuery) {
        if (searchQuery.isEmpty()) {
            products
        } else {
            products?.filter { product ->
                product.title.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
        // ИСПРАВЛЕНО: Убрано автоматическое скрытие истории при клике на фон
        // .clickable {
        //     focusManager.clearFocus()
        //     showHistory = false
        // }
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
                // Поле поиска с историей (Задание 2)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(White, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp)
                        // ИСПРАВЛЕНО: Клик по полю показывает/скрывает историю
                        .clickable {
                            // Показываем историю только если она не пустая
                            if (searchHistory.isNotEmpty()) {
                                showHistory = !showHistory
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        // Иконка поиска
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = "Поиск",
                            tint = Pink80,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Поле ввода
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { newText ->
                                searchQuery = newText
                                // ИСПРАВЛЕНО: Скрываем историю ТОЛЬКО при вводе нового текста
                                if (newText.isNotEmpty()) {
                                    showHistory = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = if (showHistory) "Выберите из истории..." else "Поиск...",
                                            color = Color.Gray,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        innerTextField()
                                    }
                                }
                            }
                        )

                        // Кнопка очистки (Задание 1)
                        if (searchQuery.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    focusManager.clearFocus()
                                    handler.removeCallbacks(searchRunnable)
                                    handler.post(searchRunnable) // Загружаем все товары
                                    // ИСПРАВЛЕНО: Показываем историю после очистки
                                    if (searchHistory.isNotEmpty()) {
                                        showHistory = true
                                    }
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Очистить",
                                    tint = Pink80
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Кнопка меню (три линии)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(White, shape = RoundedCornerShape(12.dp))
                        .padding(8.dp)
                        .clickable {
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

        // История поиска (Задание 2)
        // ИСПРАВЛЕНО: Показываем историю ТОЛЬКО когда поле поиска активно и не пустое ИЛИ когда пользователь явно открыл историю
        if (showHistory && searchHistory.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        // Заголовок истории
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "История поиска",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = {
                                    clearSearchHistory(context)
                                    searchHistory.clear()
                                    showHistory = false // Скрываем историю после очистки
                                }
                            ) {
                                Text(
                                    text = "Очистить",
                                    color = Pink80,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        // Список истории
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                        ) {
                            items(searchHistory) { query ->
                                ListItem(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            searchQuery = query
                                            showHistory = false // Скрываем историю после выбора
                                            // Выполняем поиск сразу БЕЗ задержки
                                            handler.removeCallbacks(searchRunnable)
                                            handler.post(searchRunnable) // ← БЕЗ задержки!
                                        },
                                    headlineContent = {
                                        Text(
                                            text = query,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    leadingContent = {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_search),
                                            contentDescription = null,
                                            tint = Pink80
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Основной контент: товары или плейсхолдеры
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                // ИСПРАВЛЕНО: Добавлен клик по фону для скрытия истории и снятия фокуса
                .clickable {
                    focusManager.clearFocus()
                    showHistory = false
                }
        ) {
            when {
                isLoading -> {
                    // Задание 4: ProgressBar при загрузке
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Pink80,
                            strokeWidth = 4.dp
                        )
                    }
                }

                error != null -> {
                    // Плейсхолдер ошибки (Задание 5.2)
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color.LightGray.copy(alpha = 0.5f), shape = RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = "Не удалось загрузить товары",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    error = null
                                    handler.removeCallbacks(searchRunnable)
                                    handler.post(searchRunnable)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Pink80,
                                    contentColor = White
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("Обновить") // Задание 6
                            }
                        }
                    }
                }

                filteredProducts.isNullOrEmpty() -> {
                    // Плейсхолдер "Нет результатов" (Задание 5.1)
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(Color.LightGray.copy(alpha = 0.5f), shape = RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = if (searchQuery.isEmpty()) "Товары не найдены" else "Ничего не найдено по запросу \"$searchQuery\"",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(filteredProducts!!) { product ->
                            ProductCard(
                                price = "${product.price} ₽",
                                title = product.title,
                                height = 240.dp, // Увеличена высота карточки
                                onAddToCart = {
                                    val userEmail = UserSession.getCurrentEmail(context)
                                    if (userEmail == null) {
                                        Toast.makeText(context, "Email не сохранён! Войдите заново", Toast.LENGTH_SHORT).show()
                                        return@ProductCard
                                    }

                                    Log.d("HomeScreen", "Добавляем в корзину: товар=${product.id}, email=$userEmail")

                                    cartItems = if (cartItems.contains(product.id)) {
                                        cartItems - product.id
                                    } else {
                                        cartItems + product.id
                                    }

                                    val request = CartAddRequest(
                                        userEmail = userEmail,
                                        productId = product.id,
                                        quantity = 1
                                    )

                                    RetrofitClient.cartService.addToCart(request).enqueue(object : retrofit2.Callback<Void> {
                                        override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
                                            Log.d("HomeScreen", "Ответ сервера корзины: ${response.code()}")
                                            if (!response.isSuccessful) {
                                                cartItems = if (cartItems.contains(product.id)) {
                                                    cartItems - product.id
                                                } else {
                                                    cartItems + product.id
                                                }
                                                Toast.makeText(context, "Ошибка ${response.code()}", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Добавлено в корзину", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                                            Log.e("HomeScreen", "Ошибка сети корзины: ${t.message}")
                                            cartItems = if (cartItems.contains(product.id)) {
                                                cartItems - product.id
                                            } else {
                                                cartItems + product.id
                                            }
                                            Toast.makeText(context, "Нет подключения: ${t.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    })
                                },
                                onAddToFavorites = {
                                    val userEmail = UserSession.getCurrentEmail(context)
                                    if (userEmail == null) {
                                        Toast.makeText(context, "Сначала войдите в аккаунт", Toast.LENGTH_SHORT).show()
                                        return@ProductCard
                                    }

                                    favorites = if (favorites.contains(product.id)) {
                                        favorites - product.id
                                    } else {
                                        favorites + product.id
                                    }

                                    val request = FavoriteAddRequest(
                                        userEmail = userEmail,
                                        productId = product.id
                                    )

                                    RetrofitClient.favoriteService.addToFavorites(request).enqueue(object : retrofit2.Callback<Void> {
                                        override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
                                            if (!response.isSuccessful) {
                                                favorites = if (favorites.contains(product.id)) {
                                                    favorites - product.id
                                                } else {
                                                    favorites + product.id
                                                }
                                                Toast.makeText(context, "Ошибка добавления в избранное", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                                            favorites = if (favorites.contains(product.id)) {
                                                favorites - product.id
                                            } else {
                                                favorites + product.id
                                            }
                                            Toast.makeText(context, "Нет подключения к серверу", Toast.LENGTH_SHORT).show()
                                        }
                                    })
                                },
                                isFavorite = favorites.contains(product.id),
                                isInCart = cartItems.contains(product.id)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    price: String,
    title: String,
    height: Dp,
    onAddToCart: () -> Unit = {},
    onAddToFavorites: () -> Unit = {},
    isFavorite: Boolean = false,
    isInCart: Boolean = false
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(10.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Кнопки в правом верхнем углу
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Кнопка "Избранное"
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isFavorite) Color.Red.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { onAddToFavorites() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isFavorite) R.drawable.ic_heart else R.drawable.ic_heart
                            ),
                            contentDescription = if (isFavorite) "В избранном" else "В избранное",
                            tint = if (isFavorite) Color.Red else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Кнопка "Корзина"
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isInCart) Pink80.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { onAddToCart() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isInCart) R.drawable.ic_cart else R.drawable.ic_cart
                            ),
                            contentDescription = if (isInCart) "В корзине" else "В корзину",
                            tint = if (isInCart) Pink80 else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // ИСПРАВЛЕНО: Увеличена высота изображения и добавлено отступ
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp) // Увеличено с 80.dp до 120.dp
                        .background(Color.LightGray.copy(alpha = 0.7f))
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.height(12.dp)) // Увеличено с 8.dp до 12.dp

                // ИСПРАВЛЕНО: Использован более компактный стиль для цены
                Text(
                    text = if (price.isEmpty()) "0.00 ₽" else price,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Pink80
                )

                // ИСПРАВЛЕНО: Увеличена высота текста и добавлена обрезка
                Text(
                    text = if (title.isEmpty()) "Название товара" else title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Функции для работы с историей поиска (Задание 2)
fun getSearchHistory(context: Context): MutableList<String> {
    val prefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)
    return prefs.getStringSet("history", emptySet())?.toMutableList() ?: mutableListOf()
}

fun addToSearchHistory(context: Context, query: String) {
    if (query.trim().isEmpty()) return

    val prefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)
    val history = prefs.getStringSet("history", emptySet())?.toMutableList() ?: mutableListOf()

    // Удаляем дубликаты
    history.remove(query)
    // Добавляем в начало
    history.add(0, query)
    // Ограничиваем 10 элементами
    if (history.size > 10) {
        history.subList(10, history.size).clear()
    }

    prefs.edit().putStringSet("history", history.toSet()).apply()
}

fun clearSearchHistory(context: Context) {
    val prefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)
    prefs.edit().remove("history").apply()
}

// Функция загрузки всех товаров — БЕЗ ЗАДЕРЖКИ!
private fun loadAllProducts(
    onLoading: (Boolean) -> Unit,
    onSuccess: (List<Product>) -> Unit,
    onError: (Exception) -> Unit
) {
    onLoading(true)

    val call = productService.getAllProducts()

    call.enqueue(object : Callback<List<Product>> {
        override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
            onLoading(false)
            if (response.isSuccessful) {
                val products = response.body() ?: emptyList()

                if (products.isEmpty()) {
                    Log.e("HomeScreen", "Получен пустой список товаров")
                } else {
                    Log.d("HomeScreen", "Получено ${products.size} товаров")
                    Log.d("HomeScreen", "Первый товар: ${products[0].title}")
                }

                onSuccess(products)
            } else {
                Log.e("HomeScreen", "Ошибка сервера: ${response.code()}")
                onError(Exception("Ошибка сервера: ${response.code()}"))
            }
        }

        override fun onFailure(call: Call<List<Product>>, t: Throwable) {
            onLoading(false)
            Log.e("HomeScreen", "Ошибка сети: ${t.message}")
            onError(Exception("Нет подключения к интернету: ${t.message}"))
        }
    })
}

// Функция поиска (для демонстрации — локальная фильтрация)
private fun performSearch(
    query: String,
    onLoading: (Boolean) -> Unit,
    onSuccess: (List<Product>) -> Unit,
    onError: (Exception) -> Unit
) {
    // Для демонстрации используем локальную фильтрацию
    // В реальном приложении здесь был бы запрос к API с параметром поиска
    loadAllProducts(onLoading, onSuccess, onError)
}