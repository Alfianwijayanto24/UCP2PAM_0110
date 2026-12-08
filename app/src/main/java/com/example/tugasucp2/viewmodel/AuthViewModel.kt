package com.example.tugasucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasucp2.data.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(val isLoading: Boolean = false, val error: String? = null)

class AuthViewModel(private val repo: AuthRepository = AuthRepository()) : ViewModel() {
    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            uiState = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        submit(onSuccess) { repo.login(email, password) }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        val name = username.trim()
        val error = when {
            name.length < 3 || name.any { it.isWhitespace() } -> "Username minimal 3 karakter tanpa spasi"
            "@" !in email -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            uiState = AuthUiState(error = error)
            return
        }
        submit(onSuccess) { repo.register(name, email, password) }
    }

    private fun <T> submit(onSuccess: () -> Unit, call: suspend () -> Result<T>) {
        if (uiState.isLoading) return
        uiState = AuthUiState(isLoading = true)
        viewModelScope.launch {
            call()
                .onSuccess { uiState = AuthUiState(); onSuccess() }
                .onFailure { uiState = AuthUiState(error = it.message) }
        }
    }
}