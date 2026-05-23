package com.example.flashcard9.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcard9.data.ThemePreferences
import com.example.flashcard9.model.AppDatabase
import com.example.flashcard9.model.DictionaryResponse
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.model.FlashcardRepository
import com.example.flashcard9.receiver.ReminderReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Calendar

data class HomeUiState(
    val itemList: List<Flashcard> = listOf(),
    val countNew: Int = 0,
    val countLearning: Int = 0,
    val countMastered: Int = 0
)

class FlashcardViewModel(application: Application) : AndroidViewModel(application) {

    private val themePreferences = ThemePreferences(application)

    private val repository: FlashcardRepository = FlashcardRepository(
        AppDatabase.getDatabase(application).flashcardDao()
    )
    
    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    init {
        scheduleDailyReminder()
    }

    fun importFromUri(uri: Uri) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            try {
                val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                var line: String? = reader.readLine()
                
                // Bỏ qua dòng tiêu đề nếu có
                if (line?.contains("word", ignoreCase = true) == true || 
                    line?.contains("từ", ignoreCase = true) == true) {
                    line = reader.readLine()
                }

                while (line != null) {
                    if (line.isBlank()) {
                        line = reader.readLine()
                        continue
                    }
                    
                    val parts = line.split(",")
                    if (parts.size >= 3) {
                        // Trường hợp 1: Đã có đủ thông tin
                        repository.insert(Flashcard(
                            word = parts[0].trim(),
                            pinyin = parts[1].trim(),
                            meaning = parts[2].trim()
                        ))
                    } else if (parts.isNotEmpty()) {
                        // Trường hợp 2: Chỉ có từ vựng -> Tự động tra API
                        val word = parts[0].trim()
                        val apiResults = repository.fetchDefinition(word)
                        apiResults?.firstOrNull()?.let { res ->
                            repository.insert(Flashcard(
                                word = res.word,
                                pinyin = res.phonetic ?: "",
                                meaning = res.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition ?: "No definition found"
                            ))
                        }
                    }
                    line = reader.readLine()
                }
                reader.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun scheduleDailyReminder() {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    // Luồng dữ liệu cho kết quả tìm kiếm
    private val _searchResult = MutableStateFlow<List<DictionaryResponse>?>(null)
    val searchResult: StateFlow<List<DictionaryResponse>?> = _searchResult.asStateFlow()

    // Quản lý trạng thái giao diện (Dark Mode)
    val isDarkMode: StateFlow<Boolean> = themePreferences.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = false
        )

    fun toggleDarkMode() {
        viewModelScope.launch {
            themePreferences.saveDarkMode(!isDarkMode.value)
        }
    }

    // Kết hợp các luồng dữ liệu thành một StateFlow duy nhất cho UI
    val homeUiState: StateFlow<HomeUiState> = combine(
        repository.allFlashcards,
        repository.getCountByLevel("New"),
        repository.getCountByLevel("Learning"),
        repository.getCountByLevel("Mastered")
    ) { allCards, cNew, cLearning, cMastered ->
        HomeUiState(allCards, cNew, cLearning, cMastered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = HomeUiState()
    )

    val cardsToReview: StateFlow<List<Flashcard>> = repository.getCardsToReview(System.currentTimeMillis())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun insert(flashcard: Flashcard) = viewModelScope.launch {
        repository.insert(flashcard)
    }

    fun delete(flashcard: Flashcard) = viewModelScope.launch {
        repository.delete(flashcard)
    }

    fun searchWord(word: String) = viewModelScope.launch {
        _searchResult.value = repository.fetchDefinition(word)
    }

    fun sellFlashcard(flashcard: Flashcard) = viewModelScope.launch {
        if (flashcard.quantity > 0) {
            repository.update(flashcard.copy(quantity = flashcard.quantity - 1))
        }
    }

    fun updateProgress(flashcard: Flashcard, success: Boolean) = viewModelScope.launch {
        // Thuật toán Spaced Repetition (Lặp lại ngắt quãng)
        val nextLevel: String
        val interval: Long

        if (success) {
            nextLevel = when (flashcard.level) {
                "New" -> "Learning"
                "Learning" -> "Review"
                "Review" -> "Mastered"
                else -> "Mastered"
            }
            interval = when (nextLevel) {
                "Learning" -> 1 * 24 * 60 * 60 * 1000L // 1 ngày
                "Review" -> 3 * 24 * 60 * 60 * 1000L    // 3 ngày
                "Mastered" -> 7 * 24 * 60 * 60 * 1000L  // 7 ngày
                else -> 14 * 24 * 60 * 60 * 1000L       // 14 ngày nếu đã Mastered lâu
            }
        } else {
            // Nếu quên, quay lại mức Learning để ôn tập sớm (sau 10 phút)
            nextLevel = "Learning"
            interval = 10 * 60 * 1000L
        }

        repository.update(flashcard.copy(
            level = nextLevel,
            nextReview = System.currentTimeMillis() + interval
        ))
    }
}
