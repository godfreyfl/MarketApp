package com.example.marketapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.marketapp.ui.theme.cart.CartScreen
import com.example.marketapp.ui.theme.categories.CategoriesScreen
import com.example.marketapp.ui.theme.home.HomeScreen
import com.example.marketapp.ui.theme.orders.OrdersScreen
import com.example.marketapp.ui.theme.profile.ProfileScreen
import com.example.marketapp.ui.theme.wishlist.WishlistScreen
import com.example.marketapp.R
import com.example.marketapp.ui.theme.auth.LoginScreen
import com.example.marketapp.ui.theme.auth.RegisterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MarketplaceApp()
        }
    }
}

@Composable
fun MarketplaceApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Список маршрутов с нижней панелью
    val routesWithBottomBar = listOf("home", "cart", "profile", "favourites", "categories", "orders")

    Scaffold(
        bottomBar = {
            if (currentRoute in routesWithBottomBar) {
                AppBottomBar(navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { HomeScreen(navController) }
            composable("cart") { CartScreen(navController) }
            composable("profile") { ProfileScreen(navController) }
            composable("favourites") { WishlistScreen(navController) }
            composable("categories") { CategoriesScreen(navController) }
            composable("orders") { OrdersScreen(navController) }
            composable("login") { LoginScreen(navController) }
            composable("register") { RegisterScreen(navController) }
        }
    }
}

@Composable
fun AppBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        // Используем список Triple вместо тройного деструктурирования
        listOf(
            Triple("home", R.drawable.ic_home, R.string.home),
            Triple("cart", R.drawable.ic_cart, R.string.cart),
            Triple("profile", R.drawable.ic_user, R.string.profile),
            Triple("favourites", R.drawable.ic_heart, R.string.favorites)
        ).forEach { (route, iconRes, labelRes) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    // Используем корректный синтаксис навигации
                    navController.navigate(route) {
                        // Удаляем все предыдущие экраны из стека
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = false
                        }
                        // Гарантируем один экземпляр экрана
                        launchSingleTop = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null
                    )
                },
                label = { Text(stringResource(labelRes)) }
            )
        }
    }
}