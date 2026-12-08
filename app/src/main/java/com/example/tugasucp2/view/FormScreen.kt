package com.example.tugasucp2.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tugasucp2.data.HewanRequest
import com.example.tugasucp2.viewmodel.HewanViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(vm: HewanViewModel, id: Int?, onBack: () -> Unit) {
    val state = vm.uiState
    val existing = state.selected?.takeIf { it.id == id }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var nama by remember(existing) { mutableStateOf(existing?.nama ?: "") }
    var jenis by remember(existing) { mutableStateOf(existing?.jenis ?: "") }
    var tanggal by remember(existing) { mutableStateOf(existing?.tanggalLahir ?: "") }
    var harga by remember(existing) { mutableStateOf(existing?.harga?.toString() ?: "") }
    var status by remember(existing) { mutableStateOf(existing?.status ?: "tersedia") }
    var inputError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.clearError() }

    fun submit() {
        focusManager.clearFocus()
        keyboardController?.hide()

        val price = harga.toIntOrNull()
        inputError = when {
            nama.isBlank() || jenis.isBlank() -> "Nama dan jenis wajib diisi"
            runCatching { LocalDate.parse(tanggal.trim()) }.isFailure -> "Tanggal harus YYYY-MM-DD"
            price == null || price <= 0 -> "Harga harus angka lebih dari 0"
            else -> null
        }
        if (inputError == null && price != null) {
            vm.save(id, HewanRequest(nama.trim(), jenis.trim(), tanggal.trim(), price, status), onBack)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Ternak" else "Ubah Ternak") },
                navigationIcon = {
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onBack()
                        }
                    ) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = it },
                label = { Text("Tanggal lahir (YYYY-MM-DD)") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga") },
                singleLine = true,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        enabled = !state.isLoading,
                        label = { Text(option) }
                    )
                }
            }
            (inputError ?: state.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { submit() },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan")
            }
        }
    }
}