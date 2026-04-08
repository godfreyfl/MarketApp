package com.example.marketapp

import android.content.Context

object UserSession {
    fun getCurrentEmail(context: Context): String? {
        val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        return prefs.getString("email", null)
    }
}