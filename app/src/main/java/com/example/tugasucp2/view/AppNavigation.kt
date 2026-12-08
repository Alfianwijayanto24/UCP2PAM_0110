package com.example.tugasucp2.view


import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tugasucp2.data.TokenManager
import com.example.tugasucp2.viewmodel.HewanViewModel

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val hewanVm: HewanViewModel = viewModel()
    val start = remember { if (TokenManager.getToken() == null) "login" else "list" }

    fun logout() {
        TokenManager.clear()
        hewanVm.reset()
        nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } }
    }

    NavHost(navController = nav, startDestination = start) {
        composable("login") {
            LoginScreen(
                onLoggedIn = { nav.navigate("list") { popUpTo("login") { inclusive = true } } },
                onRegister = { nav.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(onDone = { nav.popBackStack("login", inclusive = false) })
        }
        composable("list") {
            ListScreen(
                vm = hewanVm,
                username = TokenManager.getUsername(),
                onAdd = { nav.navigate("form") },
                onOpen = { nav.navigate("detail/$it") },
                onLogout = { logout() }
            )
        }
        composable(
            "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            DetailScreen(hewanVm, id,
                onEdit = { nav.navigate("form?id=$id") },
                onBack = { nav.popBackStack() })
        }
        composable(
            "form?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val id = entry.arguments?.getInt("id")?.takeIf { it != -1 }
            FormScreen(hewanVm, id, onBack = { nav.popBackStack() })
        }
    }

    // Diletakkan setelah NavHost agar graph sudah terpasang
    LaunchedEffect(hewanVm.uiState.sessionExpired) {
        if (hewanVm.uiState.sessionExpired) logout()
    }
}