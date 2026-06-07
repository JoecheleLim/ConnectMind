package com.example.connectmind.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Menu : Screen("menu")
    object Tutorial : Screen("tutorial")
    object DifficultySelect : Screen("difficulty_select/{mode}") {
        fun createRoute(mode: String) = "difficulty_select/$mode"
    }
    object Game : Screen("game")
    object Result : Screen("result")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
    object Calendar : Screen("calendar")
}
