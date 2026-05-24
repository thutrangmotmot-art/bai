package com.example.flashcard9.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel

@Composable
fun AddCardScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { 
            viewModel.importFromUri(it)
            onNavigateBack()
        }
    }

    AddCardScreenContent(
        onSave = { word, pinyin, meaning, example ->
            viewModel.insert(
                Flashcard(
                    word = word,
                    pinyin = pinyin,
                    meaning = meaning,
                    example = example
                )
            )
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack,
        onSearch = { word ->
            viewModel.searchWord(word)
        },
        onImportFile = { filePickerLauncher.launch("text/*") },
        searchResult = searchResult
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreenContent(
    onSave: (String, String, String, String) -> Unit,
    onNavigateBack: () -> Unit,
    onSearch: (String) -> Unit,
    onImportFile: () -> Unit,
    searchResult: String? = null
) {
    var word by remember { mutableStateOf("") }
    var pinyin by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }

    // Tự động điền khi có kết quả search (Nghĩa tiếng Việt)
    LaunchedEffect(searchResult) {
        searchResult?.let { result ->
            meaning = result
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm từ vựng mới", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onImportFile) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Nhập từ file")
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thanh tra cứu trên cùng
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = word,
                        onValueChange = { word = it },
                        label = { Text("Tra cứu & Từ vựng (Tiếng Trung)") },
                        modifier = Modifier.weight(1f),
                        singleLine = false // Cho phép dấu câu và nhiều dòng
                    )
                    IconButton(
                        onClick = { if (word.isNotBlank()) onSearch(word) },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            }

            OutlinedTextField(
                value = pinyin,
                onValueChange = { pinyin = it },
                label = { Text("Phiên âm (Pinyin)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false
            )

            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text("Nghĩa (Tiếng Việt)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = example,
                onValueChange = { example = it },
                label = { Text("Ví dụ (Tùy chọn)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (word.isNotBlank() && meaning.isNotBlank()) {
                        onSave(word, pinyin, meaning, example)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                enabled = word.isNotBlank() && meaning.isNotBlank()
            ) {
                Text("Lưu vào bộ nhớ", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
