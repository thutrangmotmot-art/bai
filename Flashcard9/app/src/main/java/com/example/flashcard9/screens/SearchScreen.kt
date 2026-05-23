package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.viewmodel.FlashcardViewModel

import kotlinx.coroutines.delay

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

import com.example.flashcard9.model.DictionaryResponse
import com.example.flashcard9.model.Meaning
import com.example.flashcard9.model.Definition

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    Flashcard9Theme {
        SearchScreenContent(
            searchResult = listOf(
                DictionaryResponse(
                    word = "Example",
                    phonetic = "/ɪɡˈzɑːmpl/",
                    meanings = listOf(
                        Meaning(
                            partOfSpeech = "noun",
                            definitions = listOf(
                                Definition(definition = "A representative form or pattern.")
                            )
                        )
                    )
                )
            ),
            onSearch = {},
            onAddCard = {},
            onNavigateBack = {}
        )
    }
}

@Composable
fun SearchScreen(
    viewModel: FlashcardViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val searchResult by viewModel.searchResult.collectAsState()

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(500)
            viewModel.searchWord(query)
        }
    }

    SearchScreenContent(
        searchResult = searchResult,
        query = query,
        onQueryChange = { query = it },
        onSearch = { viewModel.searchWord(it) },
        onAddCard = { viewModel.insert(it) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    searchResult: List<DictionaryResponse>?,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    onSearch: (String) -> Unit,
    onAddCard: (Flashcard) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tra cứu từ vựng", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Nhập từ cần tra...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (query.isEmpty() && searchResult == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Bắt đầu nhập để tìm kiếm", color = Color.Gray)
                }
            } else {
                searchResult?.let { results ->
                    if (results.isEmpty()) {
                        Text("Không tìm thấy kết quả cho \"$query\"")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(results.size) { index ->
                                val result = results[index]
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = result.word,
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = result.phonetic ?: "",
                                                    fontSize = 16.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                            
                                            val definition = result.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition
                                            if (definition != null) {
                                                IconButton(
                                                    onClick = {
                                                        onAddCard(
                                                            Flashcard(
                                                                word = result.word,
                                                                pinyin = result.phonetic ?: "",
                                                                meaning = definition
                                                            )
                                                        )
                                                    },
                                                    colors = IconButtonDefaults.iconButtonColors(
                                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                                    )
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Add")
                                                }
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        result.meanings.forEach { meaning ->
                                            Text(
                                                text = meaning.partOfSpeech,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            meaning.definitions.take(2).forEach { def ->
                                                Text(text = "• ${def.definition}", fontSize = 14.sp)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
