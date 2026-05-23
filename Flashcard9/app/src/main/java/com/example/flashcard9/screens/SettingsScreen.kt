package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcard9.viewmodel.FlashcardViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    Flashcard9Theme {
        SettingsScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FlashcardViewModel = viewModel()) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Cài đặt", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SettingsItem(
                icon = Icons.Default.Palette,
                title = "Giao diện",
                subtitle = if (isDarkMode) "Chế độ tối" else "Chế độ sáng",
                onClick = { viewModel.toggleDarkMode() }
            )
            SettingsItem(
                icon = Icons.Default.Notifications,
                title = "Thông báo",
                subtitle = "Nhắc nhở ôn tập hàng ngày",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Default.Info,
                title = "Về ứng dụng",
                subtitle = "Phiên bản 1.0.0",
                onClick = {}
            )
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
