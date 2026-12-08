package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    data object AddHewan : Screen("form_hewan")
    data object EditHewan : Screen("form_hewan/{hewanId}") {
        fun createRoute(hewanId: Int) = "form_hewan/$hewanId"
    }
}
