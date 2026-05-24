package com.example.flashcard9.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import kotlinx.coroutines.delay
import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

@Composable
fun SearchScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var isVietToZh by remember { mutableStateOf(false) }
    val searchResult by viewModel.searchResult.collectAsState()
    val pinyinResult by viewModel.pinyinResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Tự động tra cứu sau khi ngừng nhập 800ms
    LaunchedEffect(query, isVietToZh) {
        if (query.isNotBlank()) {
            delay(800)
            viewModel.searchWord(query, isVietToZh)
        }
    }

    SearchScreenContent(
        searchResult = searchResult,
        pinyinResult = pinyinResult,
        isLoading = isLoading,
        query = query,
        isVietToZh = isVietToZh,
        onQueryChange = { query = it },
        onToggleLang = { 
            isVietToZh = !isVietToZh
        },
        onSpeak = { viewModel.speak(it) },
        onAddCard = { 
            viewModel.insert(it)
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    searchResult: String?,
    pinyinResult: String? = null,
    isLoading: Boolean = false,
    query: String = "",
    isVietToZh: Boolean = false,
    onQueryChange: (String) -> Unit = {},
    onToggleLang: () -> Unit = {},
    onSpeak: (String) -> Unit = {},
    onAddCard: (Flashcard) -> Unit,
    onNavigateBack: () -> Unit
) {
    var customWord by remember { mutableStateOf("") }
    var customPinyin by remember { mutableStateOf("") }
    var customMeaning by remember { mutableStateOf("") }

    // Đồng bộ hóa kết quả dịch vào Form
    LaunchedEffect(searchResult, query) {
        if (!searchResult.isNullOrBlank()) {
            if (isVietToZh) {
                customWord = searchResult
                customMeaning = query
            } else {
                customWord = query
                customMeaning = searchResult
            }
        }
    }

    // Đồng bộ hóa Pinyin vào Form
    LaunchedEffect(pinyinResult) {
        if (!pinyinResult.isNullOrBlank()) {
            customPinyin = pinyinResult
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (isVietToZh) "Việt - Trung" else "Trung - Việt", 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleLang) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Đổi hướng")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Ô tìm kiếm với nút xóa
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (isVietToZh) "Nhập tiếng Việt..." else "Nhập chữ Hán...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (query.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Nhập từ vựng để bắt đầu", color = Color.Gray)
                }
            } else if (searchResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Kết quả tự động (Có thể chỉnh sửa)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onSpeak(customWord) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Phát âm",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = customWord,
                            onValueChange = { customWord = it },
                            label = { Text("Chữ Hán") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customPinyin,
                            onValueChange = { customPinyin = it },
                            label = { Text("Pinyin") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            placeholder = { Text("Đang lấy phiên âm...") }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customMeaning,
                            onValueChange = { customMeaning = it },
                            label = { Text("Nghĩa Việt") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                onAddCard(
                                    Flashcard(
                                        word = customWord,
                                        pinyin = customPinyin,
                                        meaning = customMeaning
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = customWord.isNotBlank() && customMeaning.isNotBlank(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Thêm vào bộ thẻ")
                        }
                    }
                }
            }
        }
    }
}
