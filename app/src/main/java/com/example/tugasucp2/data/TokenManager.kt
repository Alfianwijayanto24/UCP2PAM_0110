package com.example.tugasucp2.data

import android.content.Context
import android.content.SharedPreferences

object TokenManager {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences("ternakku", Context.MODE_PRIVATE)
    }

    fun save(token: String, username: String) {
        prefs.edit().putString("token", token).putString("username", username).apply()
    }

    fun getToken(): String? = prefs.getString("token", null)
    fun getUsername(): String = prefs.getString("username", "") ?: ""
    fun clear() = prefs.edit().clear().apply()
}