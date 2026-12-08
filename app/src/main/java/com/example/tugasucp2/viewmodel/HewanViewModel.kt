package com.example.tugasucp2.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasucp2.data.ApiException
import com.example.tugasucp2.data.Hewan
import com.example.tugasucp2.data.HewanRepository
import com.example.tugasucp2.data.HewanRequest
import kotlinx.coroutines.launch

data class HewanUiState(
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val selected: Hewan? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false
) {
    val filteredItems: List<Hewan>
        get() = items.filter {
            it.nama.contains(query, ignoreCase = true) || it.jenis.contains(query, ignoreCase = true)
        }
}

class HewanViewModel(private val repo: HewanRepository = HewanRepository()) : ViewModel() {
    var uiState by mutableStateOf(HewanUiState())
        private set

    fun onQueryChange(value: String) { uiState = uiState.copy(query = value) }
    fun clearError() { uiState = uiState.copy(error = null) }
    fun reset() { uiState = HewanUiState() }

    fun load() = execute({ repo.getAll() }) { uiState = uiState.copy(items = it) }

    fun loadDetail(id: Int) = execute({ repo.getById(id) }) { uiState = uiState.copy(selected = it) }

    fun save(id: Int?, body: HewanRequest, onSuccess: () -> Unit) {
        if (uiState.isLoading) return
        execute({ if (id == null) repo.create(body) else repo.update(id, body) }) { onSuccess() }
    }

    fun delete(id: Int, onSuccess: () -> Unit) {
        if (uiState.isLoading) return
        execute({ repo.delete(id) }) { onSuccess() }
    }

    private fun <T> execute(call: suspend () -> Result<T>, onSuccess: (T) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)
            call()
                .onSuccess {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess(it)
                }
                .onFailure { e ->
                    val code = (e as? ApiException)?.code
                    uiState = uiState.copy(
                        isLoading = false,
                        error = e.message,
                        sessionExpired = code == 401 || code == 403
                    )
                }
        }
    }
}

