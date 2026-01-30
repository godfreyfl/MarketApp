package com.example.marketapp.ui.theme.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.marketapp.R

object ScreenResources {
    @DrawableRes
    fun getIcon(route: String): Int = when (route) {
        "home" -> R.drawable.ic_home
        "cart" -> R.drawable.ic_cart
        "profile" -> R.drawable.ic_user
        "favourites" -> R.drawable.ic_heart
        else -> R.drawable.ic_home
    }

    @StringRes
    fun getLabel(route: String): Int = when (route) {
        "home" -> R.string.home
        "cart" -> R.string.cart
        "profile" -> R.string.profile
        "favourites" -> R.string.favorites
        else -> R.string.home
    }
}