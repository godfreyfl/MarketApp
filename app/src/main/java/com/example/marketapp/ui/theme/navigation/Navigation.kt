package com.example.marketapp.ui.theme.navigation

import com.example.marketapp.R

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

sealed class Screen(
    val route: String,
    @DrawableRes val icon: Int,
    @StringRes val label: Int
) {
    object Home : Screen("home", R.drawable.ic_home, R.string.home)
    object Cart : Screen("cart", R.drawable.ic_cart, R.string.cart)
    object Profile : Screen("profile", R.drawable.ic_user, R.string.profile)
    object Favourites : Screen("favourites", R.drawable.ic_heart, R.string.favorites)

    companion object {
        val entries = listOf(Home, Cart, Profile, Favourites)
    }
}