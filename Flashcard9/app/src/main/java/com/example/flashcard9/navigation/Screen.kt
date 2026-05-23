package com.example.flashcard9.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Trang chủ", Icons.Default.Home)
    object Library : Screen("library", "Thư viện", Icons.Default.List)
    object Statistics : Screen("statistics", "Thống kê", Icons.Default.BarChart)
    object Settings : Screen("settings", "Cài đặt", Icons.Default.Settings)
    object Flashcard : Screen("flashcard", "Ôn tập", Icons.Default.PlayArrow)
    object Search : Screen("search", "Tra cứu", Icons.Default.Search)
    object AddCard : Screen("add_card", "Thêm từ", Icons.Default.Add)
}
