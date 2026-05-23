package com.example.flashcard9.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.ui.theme.Flashcard9Theme
import com.example.flashcard9.viewmodel.FlashcardViewModel

@Preview(showBackground = true)
@Composable
fun AddCardScreenPreview() {
    Flashcard9Theme {
        AddCardScreenContent(
            onSave = { _, _, _ -> },
            onNavigateBack = {},
            onAutoFill = {},
            onImportFile = {}
        )
    }
}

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
            onNavigateBack() // Quay lại sau khi import xong
        }
    }

    AddCardScreenContent(
        onSave = { word, pinyin, meaning ->
            viewModel.insert(
                Flashcard(
                    word = word,
                    pinyin = pinyin,
                    meaning = meaning
                )
            )
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack,
        onAutoFill = { word ->
            viewModel.searchWord(word)
        },
        onImportFile = { filePickerLauncher.launch("text/*") },
        searchResult = searchResult
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreenContent(
    onSave: (String, String, String) -> Unit,
    onNavigateBack: () -> Unit,
    onAutoFill: (String) -> Unit,
    onImportFile: () -> Unit,
    searchResult: List<com.example.flashcard9.model.DictionaryResponse>? = null
) {
    var word by remember { mutableStateOf("") }
    var pinyin by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }

    // Cập nhật pinyin và meaning khi có kết quả tìm kiếm mới
    LaunchedEffect(searchResult) {
        searchResult?.firstOrNull()?.let { result ->
            if (pinyin.isBlank()) {
                pinyin = result.phonetic ?: ""
            }
            if (meaning.isBlank()) {
                meaning = result.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition ?: ""
            }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    label = { Text("Từ vựng") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = { if (word.isNotBlank()) onAutoFill(word) },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Auto-fill")
                }
            }

            OutlinedTextField(
                value = pinyin,
                onValueChange = { pinyin = it },
                label = { Text("Phiên âm / Pinyin") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text("Nghĩa của từ") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (word.isNotBlank() && meaning.isNotBlank()) {
                        onSave(word, pinyin, meaning)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                enabled = word.isNotBlank() && meaning.isNotBlank()
            ) {
                Text("Lưu từ vựng")
            }
        }
    }
}
