package com.example.tugasucp2.view


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tugasucp2.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(vm: HewanViewModel, id: Int, onEdit: () -> Unit, onBack: () -> Unit) {
    val state = vm.uiState
    val hewan = state.selected?.takeIf { it.id == id }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(id) { vm.loadDetail(id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Ternak") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (hewan != null) {
                Text(hewan.nama, style = MaterialTheme.typography.headlineMedium)
                Text("Jenis: ${hewan.jenis}")
                Text("Tanggal lahir: ${hewan.tanggalLahir ?: "-"}")
                Text("Harga: Rp ${hewan.harga}")
                Text("Status: ${hewan.status}")
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onEdit, enabled = !state.isLoading) { Text("Ubah") }
                    OutlinedButton(onClick = { confirmDelete = true },
                        enabled = !state.isLoading) { Text("Hapus") }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus data?") },
            text = { Text("Data yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete(id, onBack)
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
            }
        )
    }
}