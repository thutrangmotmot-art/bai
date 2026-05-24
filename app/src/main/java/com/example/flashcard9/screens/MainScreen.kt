package com.example.flashcard9.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.flashcard9.navigation.Screen
import com.example.flashcard9.screens.*
import com.example.flashcard9.viewmodel.FlashcardViewModel

@Composable
fun MainScreen(viewModel: FlashcardViewModel = viewModel()) {
    val navController = rememberNavController()
    val screens = listOf(
        Screen.Home,
        Screen.ReviewMenu,
        Screen.Library,
        Screen.Statistics,
        Screen.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    
    // Ẩn BottomBar khi đang trong màn hình học (Flashcard, Game) để tập trung cao độ
    val showBottomBar = currentRoute != Screen.Flashcard.route && currentRoute != Screen.Game.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    screens.forEach { screen ->
                        // Logic xác định Tab nào đang hoạt động, bao gồm cả các màn hình con
                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true ||
                                (screen == Screen.ReviewMenu && (currentRoute == Screen.Flashcard.route || currentRoute == Screen.Game.route)) ||
                                (screen == Screen.Home && currentRoute == Screen.Search.route) ||
                                (screen == Screen.Library && (currentRoute?.startsWith("hsk") == true || currentRoute == Screen.AddCard.route))

                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { 
                HomeScreen(
                    viewModel = viewModel,
                    onStartReview = { navController.navigate(Screen.ReviewMenu.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToAddCard = { navController.navigate(Screen.AddCard.route) },
                    onNavigateToHSK = { navController.navigate(Screen.HSK.route) }
                )
            }
            composable(Screen.Library.route) { LibraryScreen(viewModel = viewModel) }
            composable(Screen.Statistics.route) { StatisticsScreen(viewModel = viewModel) }
            composable(Screen.Settings.route) { SettingsScreen(viewModel = viewModel) }
            composable(Screen.ReviewMenu.route) {
                ReviewMenuScreen(
                    onNavigateToFlashcard = { navController.navigate(Screen.Flashcard.route) },
                    onNavigateToGame = { navController.navigate(Screen.Game.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Flashcard.route) { 
                FlashcardScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() }) 
            }
            composable(Screen.Game.route) {
                GameScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Search.route) {
                SearchScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.AddCard.route) {
                AddCardScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.HSK.route) {
                HSKScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLevelClick = { level ->
                        navController.navigate("hsk_detail/$level")
                    }
                )
            }
            composable(Screen.HSKDetail.route) { backStackEntry ->
                val level = backStackEntry.arguments?.getString("level")?.toIntOrNull() ?: 1
                HSKDetailScreen(
                    level = level,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
