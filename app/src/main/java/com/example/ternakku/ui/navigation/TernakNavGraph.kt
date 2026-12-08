package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.auth.LoginScreen
import com.example.ternakku.ui.screen.auth.RegisterScreen
import com.example.ternakku.ui.screen.hewan.DetailHewanScreen
import com.example.ternakku.ui.screen.hewan.FormHewanScreen
import com.example.ternakku.ui.screen.hewan.HomeScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val hewanState by hewanViewModel.uiState.collectAsStateWithLifecycle()

    // Tampilkan loading singkat saat DataStore memeriksa token JWT tersimpan
    if (authState.isCheckingSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // Jika token ditolak backend (401/403), akhiri sesi secara otomatis
    LaunchedEffect(hewanState.sessionExpired) {
        if (hewanState.sessionExpired) {
            hewanViewModel.consumeSessionExpired()
            authViewModel.logout()
        }
    }

    // Proteksi rute berdasarkan status autentikasi JWT
    LaunchedEffect(authState.isLoggedIn) {
        val currentRoute = navController.currentDestination?.route
        if (authState.isLoggedIn) {
            if (currentRoute == Screen.Login.route || currentRoute == Screen.Register.route) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            hewanViewModel.resetState()
            if (currentRoute != null &&
                currentRoute != Screen.Login.route &&
                currentRoute != Screen.Register.route
            ) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authState,
                onLoginClick = authViewModel::login,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authState,
                onRegisterClick = authViewModel::register,
                onRegisterSuccess = {
                    authViewModel.consumeRegisterSuccess()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                username = authState.username,
                uiState = hewanState,
                onRefresh = hewanViewModel::loadAllHewan,
                onSearchQueryChange = hewanViewModel::onSearchQueryChange,
                onStatusFilterChange = hewanViewModel::onStatusFilterChange,
                onHewanClick = { id ->
                    navController.navigate(Screen.Detail.createRoute(id))
                },
                onAddClick = {
                    hewanViewModel.clearSelectedHewan()
                    hewanViewModel.clearMessages()
                    navController.navigate(Screen.AddHewan.route)
                },
                onLogoutClick = {
                    hewanViewModel.resetState()
                    authViewModel.logout()
                },
                onClearMessages = hewanViewModel::clearMessages
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                uiState = hewanState,
                onLoadDetail = hewanViewModel::loadHewanById,
                onEditClick = { id ->
                    hewanViewModel.clearMessages()
                    navController.navigate(Screen.EditHewan.createRoute(id))
                },
                onDeleteConfirm = hewanViewModel::deleteHewan,
                onActionCompleted = {
                    hewanViewModel.consumeActionCompleted()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClearMessages = hewanViewModel::clearMessages
            )
        }

        composable(Screen.AddHewan.route) {
            FormHewanScreen(
                hewanId = null,
                uiState = hewanState,
                onLoadDetail = hewanViewModel::loadHewanById,
                onSubmitCreate = hewanViewModel::createHewan,
                onSubmitUpdate = hewanViewModel::updateHewan,
                onActionCompleted = {
                    hewanViewModel.consumeActionCompleted()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClearMessages = hewanViewModel::clearMessages
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormHewanScreen(
                hewanId = hewanId,
                uiState = hewanState,
                onLoadDetail = hewanViewModel::loadHewanById,
                onSubmitCreate = hewanViewModel::createHewan,
                onSubmitUpdate = hewanViewModel::updateHewan,
                onActionCompleted = {
                    hewanViewModel.consumeActionCompleted()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClearMessages = hewanViewModel::clearMessages
            )
        }
    }
}
