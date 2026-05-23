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

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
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
                    onNavigateToAddCard = { navController.navigate(Screen.AddCard.route) }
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
        }
    }
}
