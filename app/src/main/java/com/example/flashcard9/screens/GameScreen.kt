package com.example.flashcard9.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class GameCard(
    val id: Int,
    val content: String,
    val pairId: Int, // Cùng pairId là một cặp (Từ Hán - Nghĩa Việt)
    var isFlipped: Boolean = false,
    var isMatched: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(onNavigateBack: () -> Unit) {
    // Dữ liệu mẫu HSK1 (Hán tự - Nghĩa)
    val hsk1Words = listOf(
        Pair("我", "Tôi"), Pair("你", "Bạn"), Pair("他", "Anh ấy"),
        Pair("她", "Cô ấy"), Pair("们", "Các (số nhiều)"), Pair("这", "Đây"),
        Pair("那", "Kia"), Pair("哪", "Nào"), Pair("谁", "Ai"),
        Pair("什么", "Cái gì"), Pair("多少", "Bao nhiêu"), Pair("几", "Mấy"),
        Pair("点", "Giờ"), Pair("分", "Phút"), Pair("年", "Năm"),
        Pair("月", "Tháng"), Pair("日", "Ngày"), Pair("星期", "Thứ/Tuần"),
        Pair("北京", "Bắc Kinh"), Pair("中国", "Trung Quốc"), Pair("名字", "Tên"),
        Pair("老师", "Giáo viên"), Pair("学生", "Học sinh"), Pair("朋友", "Bạn bè"),
        Pair("医生", "Bác sĩ"), Pair("医院", "Bệnh viện"), Pair("学校", "Trường học")
    )

    var cards by remember { mutableStateOf(generateGameCards(hsk1Words)) }
    var flippedCards by remember { mutableStateOf(listOf<Int>()) }
    val scope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trò chơi lật thẻ HSK1", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tìm các cặp thẻ tương ứng!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            if (cards.all { it.isMatched }) {
                // Màn hình thắng cuộc
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(text = "🎉 CHÚC MỪNG!", fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Bạn đã hoàn thành lượt chơi.", fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { cards = generateGameCards(hsk1Words) }) {
                        Text("Chơi lại")
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(cards, key = { it.id }) { card ->
                        GameCardItem(
                            card = card,
                            onClick = {
                                if (!isChecking && !card.isFlipped && !card.isMatched && flippedCards.size < 2) {
                                    // Cập nhật state bằng cách tạo List mới để UI recompose
                                    cards = cards.map { 
                                        if (it.id == card.id) it.copy(isFlipped = true) else it 
                                    }
                                    flippedCards = flippedCards + card.id
                                    
                                    if (flippedCards.size == 2) {
                                        isChecking = true
                                        scope.launch {
                                            delay(1000)
                                            val firstId = flippedCards[0]
                                            val secondId = flippedCards[1]
                                            val first = cards.find { it.id == firstId }
                                            val second = cards.find { it.id == secondId }
                                            
                                            if (first?.pairId == second?.pairId) {
                                                cards = cards.map {
                                                    if (it.id == firstId || it.id == secondId) 
                                                        it.copy(isMatched = true) 
                                                    else it
                                                }
                                            } else {
                                                cards = cards.map {
                                                    if (it.id == firstId || it.id == secondId) 
                                                        it.copy(isFlipped = false) 
                                                    else it
                                                }
                                            }
                                            flippedCards = emptyList()
                                            isChecking = false
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
                
                Button(
                    onClick = { cards = generateGameCards(hsk1Words) },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Làm mới trò chơi")
                }
            }
        }
    }
}

fun generateGameCards(source: List<Pair<String, String>>): List<GameCard> {
    // Lấy 3 cặp ngẫu nhiên
    val randomPairs = source.shuffled().take(3)
    val gameCards = mutableListOf<GameCard>()
    
    randomPairs.forEachIndexed { index, pair ->
        gameCards.add(GameCard(id = index * 2, content = pair.first, pairId = index))
        gameCards.add(GameCard(id = index * 2 + 1, content = pair.second, pairId = index))
    }
    
    return gameCards.shuffled()
}

@Composable
fun GameCardItem(card: GameCard, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "Flip"
    )

    // Nếu đã match thì ẩn thẻ dần
    if (card.isMatched) {
        Box(modifier = Modifier.height(140.dp).fillMaxWidth())
    } else {
        Card(
            modifier = Modifier
                .height(140.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (rotation <= 90f) MaterialTheme.colorScheme.surfaceVariant 
                                 else MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (rotation <= 90f) {
                    // Mặt sau thẻ (ẩn thông tin)
                    Text("?", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                } else {
                    // Mặt trước thẻ (hiện chữ)
                    Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                        Text(
                            text = card.content,
                            fontSize = if (card.content.length > 4) 18.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
