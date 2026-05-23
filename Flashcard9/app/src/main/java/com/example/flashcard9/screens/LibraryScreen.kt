package com.example.flashcard9.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcard9.viewmodel.FlashcardViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.flashcard9.ui.theme.Flashcard9Theme

import com.example.flashcard9.model.Flashcard

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    Flashcard9Theme {
        LibraryScreenContent(
            cards = listOf(
                Flashcard(id = 1, word = "Hello", pinyin = "/həˈləʊ/", meaning = "Xin chào"),
                Flashcard(id = 2, word = "Apple", pinyin = "/ˈæpl/", meaning = "Quả táo")
            ),
            onDeleteCard = {},
            onSellCard = {}
        )
    }
}

@Composable
fun LibraryScreen(viewModel: FlashcardViewModel) {
    val uiState by viewModel.homeUiState.collectAsState()
    
    LibraryScreenContent(
        cards = uiState.itemList,
        onDeleteCard = { viewModel.delete(it) },
        onSellCard = { viewModel.sellFlashcard(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreenContent(
    cards: List<Flashcard>,
    onDeleteCard: (Flashcard) -> Unit,
    onSellCard: (Flashcard) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredCards = cards.filter {
        it.word.contains(searchQuery, ignoreCase = true) ||
                it.meaning.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thư viện thẻ", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tìm kiếm trong thư viện...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredCards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Không tìm thấy thẻ nào")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCards) { card ->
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
}
