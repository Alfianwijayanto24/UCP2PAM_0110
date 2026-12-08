package com.example.tugasucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tugasucp2.data.TokenManager
import com.example.tugasucp2.ui.theme.TugasUcp2Theme   // sesuaikan dengan Theme.kt
import com.example.tugasucp2.view.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenManager.init(this)
        enableEdgeToEdge()
        setContent {
            TugasUcp2Theme { AppNavigation() }   // sesuaikan juga di sini
        }
    }
}