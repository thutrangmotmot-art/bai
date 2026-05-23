package com.example.flashcard9.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcard9.ui.theme.Flashcard9Theme
import com.example.flashcard9.viewmodel.FlashcardViewModel
import com.example.flashcard9.viewmodel.HomeUiState
import java.util.Locale

@Composable
fun StatisticsScreen(viewModel: FlashcardViewModel) {
    val uiState by viewModel.homeUiState.collectAsState()
    StatisticsContent(uiState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsContent(uiState: HomeUiState) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Thống kê học tập", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val total = uiState.countNew + uiState.countLearning + uiState.countMastered
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tổng số từ vựng",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            StatCard(
                label = "Từ mới (Chưa thuộc)",
                count = uiState.countNew,
                color = Color(0xFF42A5F5),
                percentage = if (total > 0) uiState.countNew.toFloat() / total else 0f
            )
            
            StatCard(
                label = "Đang học",
                count = uiState.countLearning,
                color = Color(0xFFFFA726),
                percentage = if (total > 0) uiState.countLearning.toFloat() / total else 0f
            )
            
            StatCard(
                label = "Đã thuộc (Mastered)",
                count = uiState.countMastered,
                color = Color(0xFF66BB6A),
                percentage = if (total > 0) uiState.countMastered.toFloat() / total else 0f
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (total > 0) {
                val masteredPercent = (uiState.countMastered.toFloat() / total) * 100
                Text(
                    text = "Tiến độ hoàn thành: ${String.format(Locale.getDefault(), "%.1f", masteredPercent)}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { masteredPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .padding(top = 8.dp),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun StatCard(label: String, count: Int, color: Color, percentage: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, shape = MaterialTheme.shapes.small)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(
                    progress = { percentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(vertical = 4.dp),
                    color = color,
                    trackColor = color.copy(alpha = 0.2f),
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsPreview() {
    Flashcard9Theme {
        StatisticsContent(
            uiState = HomeUiState(
                countNew = 10,
                countLearning = 5,
                countMastered = 15
            )
        )
    }
}
