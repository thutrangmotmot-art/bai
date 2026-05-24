package com.example.flashcard9.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcard9.ui.theme.Flashcard9Theme
import com.example.flashcard9.viewmodel.FlashcardViewModel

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

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.importFromUri(it) }
        }
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
        onResult = { uri ->
            uri?.let { viewModel.exportToUri(it) }
        }
    )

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
                icon = Icons.Default.FileUpload,
                title = "Nhập dữ liệu",
                subtitle = "Nhập bộ thẻ từ file CSV",
                onClick = { importLauncher.launch(arrayOf("text/*")) }
            )
            SettingsItem(
                icon = Icons.Default.FileDownload,
                title = "Xuất dữ liệu",
                subtitle = "Sao lưu bộ thẻ ra file CSV",
                onClick = { exportLauncher.launch("learnflash_backup.csv") }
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
