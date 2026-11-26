package com.fourbasis.eventto.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fourbasis.eventto.data.repositories.AuthRepository
import com.fourbasis.eventto.screens.CreateEventScreen
import com.fourbasis.eventto.screens.HomeScreen
import com.fourbasis.eventto.screens.LoginScreen
import com.fourbasis.eventto.screens.RegisterScreen

/** Rotas do aplicativo. */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object CreateEvent : Screen("create_event")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val start = if (AuthRepository.currentUser.value != null) Screen.Home.route else Screen.Login.route

    // Ao entrar ou sair, limpa a pilha para o botão Voltar não retornar à tela anterior
    fun goHome() = navController.navigate(Screen.Home.route) {
        popUpTo(0) { inclusive = true }
    }

    NavHost(navController = navController, startDestination = start) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { goHome() },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { goHome() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onCreateEvent = { navController.navigate(Screen.CreateEvent.route) },
                onLogout = {
                    AuthRepository.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreateEvent.route) {
            CreateEventScreen(
                onEventCreated = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
