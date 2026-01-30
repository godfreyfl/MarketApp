package com.example.marketapp.ui.theme.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Cart : Screen("cart")
    object Profile : Screen("profile")
    object Favourites : Screen("favourites")

    companion object {
        val entries = listOf(Home, Cart, Profile, Favourites)
    }
}