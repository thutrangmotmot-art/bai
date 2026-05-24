package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel
import com.example.flashcard9.viewmodel.HSKWord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HSKDetailScreen(
    level: Int,
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit
) {
    val allHskWords by viewModel.hskWords.collectAsState()
    val isLoading by viewModel.isHskLoading.collectAsState()
    val userCards by viewModel.homeUiState.collectAsState()
    
    var showConfirmDialog by remember { mutableStateOf(false) }
    
    // Lọc từ vựng theo cấp độ
    val levelWords = remember(allHskWords, level) {
        allHskWords.filter { it.level == level }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Thêm toàn bộ từ vựng") },
            text = { Text("Bạn có muốn thêm tất cả ${levelWords.size} từ vựng của HSK $level vào bộ sưu tập không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addAllHskWords(levelWords)
                        showConfirmDialog = false
                    }
                ) {
                    Text("Đồng ý")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Từ vựng HSK $level", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (levelWords.isNotEmpty()) {
                        IconButton(onClick = { showConfirmDialog = true }) {
                            Icon(
                                Icons.Default.Collections, 
                                contentDescription = "Thêm tất cả vào Flashcard",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                // Đang tải dữ liệu
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (levelWords.isEmpty()) {
                // Đã tải xong nhưng không có dữ liệu
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Không tìm thấy dữ liệu cho HSK $level", color = Color.Gray)
                    Text("Vui lòng kiểm tra lại file hsk_words.json", fontSize = 12.sp, color = Color.LightGray)
                }
            } else {
                // Có dữ liệu, hiển thị danh sách
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(levelWords) { hskWord ->
                        val isAdded = userCards.itemList.any { it.word == hskWord.word }
                        HSKWordItem(
                            word = hskWord,
                            isAdded = isAdded,
                            onAdd = {
                                viewModel.insert(
                                    Flashcard(
                                        word = hskWord.word,
                                        pinyin = hskWord.pinyin,
                                        meaning = hskWord.meaning
                                    )
                                )
                            },
                            onSpeak = { viewModel.speak(hskWord.word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HSKWordItem(
    word: HSKWord, 
    isAdded: Boolean,
    onAdd: () -> Unit,
    onSpeak: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (isAdded) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = word.word, 
                        fontSize = 22.sp, 
                        fontWeight = FontWeight.Bold,
                        color = if (isAdded) Color.Gray else Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onSpeak, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Phát âm",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(text = word.pinyin, fontSize = 14.sp, color = Color.Gray)
                Text(
                    text = word.meaning, 
                    fontSize = 16.sp, 
                    color = if (isAdded) Color.Gray else MaterialTheme.colorScheme.primary
                )
            }
            
            if (isAdded) {
                Icon(
                    Icons.Default.Check, 
                    contentDescription = "Đã thêm", 
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.padding(12.dp)
                )
            } else {
                IconButton(
                    onClick = onAdd,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Icon(
                        Icons.Default.Add, 
                        contentDescription = "Thêm vào bộ sưu tập", 
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
