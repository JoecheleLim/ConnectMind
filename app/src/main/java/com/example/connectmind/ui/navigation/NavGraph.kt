package com.example.connectmind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.connectmind.data.models.GameMode
import com.example.connectmind.ui.screens.DifficultySelectScreen
import com.example.connectmind.ui.screens.GameScreen
import com.example.connectmind.ui.screens.GameResultScreen
import com.example.connectmind.ui.screens.MainMenuScreen
import com.example.connectmind.ui.screens.SettingsScreen
import com.example.connectmind.ui.screens.SplashScreen
import com.example.connectmind.ui.screens.CalendarScreen
import com.example.connectmind.ui.screens.StatisticsScreen
import com.example.connectmind.ui.screens.TutorialScreen
import com.example.connectmind.viewmodel.AppViewModel
import com.example.connectmind.viewmodel.GameViewModel

@Composable
fun NavGraph(appViewModel: AppViewModel) {
    val navController = rememberNavController()
    val gameViewModel: GameViewModel = viewModel()
    val isFirstLaunch by appViewModel.isFirstLaunch.collectAsState()
    val startDest = Screen.Splash.route

    NavHost(navController = navController, startDestination = startDest) {
        composable(Screen.Splash.route) {
            SplashScreen(
                appViewModel = appViewModel,
                onFinished = {
                    val dest = if (isFirstLaunch) Screen.Tutorial.route else Screen.Menu.route
                    navController.navigate(dest) { popUpTo(Screen.Splash.route) { inclusive = true } }
                }
            )
        }

        composable(Screen.Tutorial.route) {
            androidx.compose.material3.MaterialTheme(typography = com.example.connectmind.ui.theme.TutorialTypography) {
                TutorialScreen(
                    onFinish = {
                        appViewModel.markTutorialSeen()
                        navController.navigate(Screen.Menu.route) { popUpTo(Screen.Tutorial.route) { inclusive = true } }
                    }
                )
            }
        }

        composable(Screen.Menu.route) {
            MainMenuScreen(
                appViewModel = appViewModel,
                onPlayVsAi = { navController.navigate(Screen.DifficultySelect.createRoute("VS_AI")) },
                onPlayVsPlayer = { navController.navigate(Screen.DifficultySelect.createRoute("VS_PLAYER")) },
                onResume = {
                    gameViewModel.resumeSavedGame()
                    navController.navigate(Screen.Game.route)
                },
                onStatistics = { navController.navigate(Screen.Statistics.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onTutorial = { navController.navigate(Screen.Tutorial.route) },
                onCalendar = { navController.navigate(Screen.Calendar.route) }
            )
        }

        composable(
            route = Screen.DifficultySelect.route,
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "VS_AI"
            DifficultySelectScreen(
                appViewModel = appViewModel,
                gameMode = GameMode.valueOf(mode),
                onStartGame = { difficulty, gameMode, aiGoesFirst ->
                    gameViewModel.startNewGame(difficulty, gameMode, aiGoesFirst = aiGoesFirst)
                    navController.navigate(Screen.Game.route)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Game.route) {
            GameScreen(
                gameViewModel = gameViewModel,
                appViewModel = appViewModel,
                onGameEnd = { navController.navigate(Screen.Result.route) { popUpTo(Screen.Menu.route) } },
                onNavigateHome = { navController.navigate(Screen.Menu.route) { popUpTo(Screen.Menu.route) { inclusive = false } } }
            )
        }

        composable(Screen.Result.route) {
            GameResultScreen(
                gameViewModel = gameViewModel,
                appViewModel = appViewModel,
                onPlayAgain = {
                    val s = gameViewModel.gameState.value
                    gameViewModel.startNewGame(s.difficulty, s.gameMode, aiGoesFirst = s.aiGoesFirst)
                    navController.navigate(Screen.Game.route) { popUpTo(Screen.Result.route) { inclusive = true } }
                },
                onHome = { navController.navigate(Screen.Menu.route) { popUpTo(Screen.Menu.route) { inclusive = false } } }
            )
        }

        composable(Screen.Statistics.route) {
            StatisticsScreen(appViewModel = appViewModel, onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(appViewModel = appViewModel, onBack = { navController.popBackStack() })
        }

        composable(Screen.Calendar.route) {
            CalendarScreen(appViewModel = appViewModel, onBack = { navController.popBackStack() })
        }
    }
}
