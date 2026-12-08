package com.example.tugasucp2.view


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tugasucp2.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    vm: HewanViewModel,
    username: String,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val state = vm.uiState
    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Halo, $username") },
                actions = { TextButton(onClick = onLogout) { Text("Logout") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd) { Text("+ Tambah") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(state.query, vm::onQueryChange,
                label = { Text("Cari nama atau jenis") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { vm.load() }) { Text("Coba lagi") }
            }
            if (!state.isLoading && state.error == null && state.filteredItems.isEmpty()) {
                Text("Belum ada data", Modifier.padding(top = 16.dp))
            }
            LazyColumn {
                items(state.filteredItems, key = { it.id }) { hewan ->
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            .clickable { onOpen(hewan.id) }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                            Text("${hewan.jenis} | Rp ${hewan.harga} | ${hewan.status}")
                        }
                    }
                }
            }
        }
    }
}