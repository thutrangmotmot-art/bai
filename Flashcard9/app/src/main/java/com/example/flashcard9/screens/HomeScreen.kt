package com.example.flashcard9.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcard9.model.DictionaryResponse
import com.example.flashcard9.model.Flashcard

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcard9.viewmodel.FlashcardViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

import com.example.flashcard9.viewmodel.HomeUiState

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Flashcard9Theme {
        HomeScreenContent(
            uiState = HomeUiState(
                itemList = listOf(
                    Flashcard(id = 1, word = "Hello", pinyin = "/həˈləʊ/", meaning = "Xin chào"),
                    Flashcard(id = 2, word = "Apple", pinyin = "/ˈæpl/", meaning = "Quả táo")
                ),
                countNew = 5,
                countLearning = 10,
                countMastered = 20
            ),
            onStartReview = {},
            onNavigateToSearch = {},
            onNavigateToAddCard = {},
            onDeleteCard = {},
            onSellCard = {}
        )
    }
}

@Composable
fun HomeScreen(
    viewModel: FlashcardViewModel,
    onStartReview: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateToAddCard: () -> Unit = {}
) {
    val uiState by viewModel.homeUiState.collectAsState()

    HomeScreenContent(
        uiState = uiState,
        onStartReview = onStartReview,
        onNavigateToSearch = onNavigateToSearch,
        onNavigateToAddCard = onNavigateToAddCard,
        onDeleteCard = { viewModel.delete(it) },
        onSellCard = { viewModel.sellFlashcard(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onStartReview: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToAddCard: () -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onSellCard: (Flashcard) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LearnFlash", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddCard,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add New Word", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Search Bar Placeholder
            OutlinedCard(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Tra cứu từ vựng mới...", color = Color.Gray)
                }
            }

            // Statistics Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Mới", uiState.countNew.toString(), Color(0xFF42A5F5), Modifier.weight(1f))
                StatCard("Đang học", uiState.countLearning.toString(), Color(0xFFFFA726), Modifier.weight(1f))
                StatCard("Đã thuộc", uiState.countMastered.toString(), Color(0xFF66BB6A), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Start Review Button
            Button(
                onClick = onStartReview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bắt đầu ôn tập hôm nay", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Từ vựng gần đây",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Recent Vocabulary List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.itemList) { card ->
                    FlashcardItem(
                        card = card,
                        onDelete = { onDeleteCard(card) },
                        onSell = { onSellCard(card) }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchDialog(
    viewModel: FlashcardViewModel,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val searchResult by viewModel.searchResult.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tìm kiếm từ điển") },
        text = {
            Column {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Nhập từ tiếng Anh") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { viewModel.searchWord(query) }) {
                            Icon(Icons.Default.Search, contentDescription = null)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                searchResult?.firstOrNull()?.let { result ->
                    Text("Từ: ${result.word}", fontWeight = FontWeight.Bold)
                    Text("Phiên âm: ${result.phonetic ?: "N/A"}")
                    result.meanings.firstOrNull()?.definitions?.firstOrNull()?.let { def ->
                        Text("Nghĩa: ${def.definition}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            viewModel.insert(Flashcard(
                                word = result.word,
                                pinyin = result.phonetic ?: "",
                                meaning = def.definition
                            ))
                            onDismiss()
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text("Thêm vào bộ thẻ")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

@Composable
fun StatCard(label: String, count: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, fontSize = 14.sp, color = Color.Gray)
        }
    }
}

@Composable
fun FlashcardItem(
    card: Flashcard,
    onDelete: () -> Unit,
    onSell: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = card.word, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(text = "SL: ${card.quantity} - ${card.pinyin}", fontSize = 14.sp, color = Color.Gray)
                Text(text = card.meaning, fontSize = 16.sp)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Sell (Decrement Quantity)
                IconButton(onClick = onSell) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Sell",
                        tint = Color(0xFFFFA726)
                    )
                }

                // Delete
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Level Badge
                Surface(
                    color = when (card.level) {
                        "Mastered" -> Color(0xFF66BB6A)
                        "Review" -> Color(0xFFFFA726)
                        "Learning" -> Color(0xFF42A5F5)
                        else -> Color.LightGray
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = card.level,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
