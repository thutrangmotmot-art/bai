package com.example.flashcard9.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcard9.data.ThemePreferences
import com.example.flashcard9.model.AppDatabase
import com.example.flashcard9.model.DictionaryResponse
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.model.FlashcardRepository
import com.example.flashcard9.receiver.ReminderReceiver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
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
        val nextLevel = if (success) {
            when (flashcard.level) {
                "New" -> "Learning"
                "Learning" -> "Review"
                "Review" -> "Mastered"
                else -> "Mastered"
            }
        } else "Learning"

        val interval = when (nextLevel) {
            "Learning" -> 10 * 60 * 1000L
            "Review" -> 24 * 60 * 60 * 1000L
            "Mastered" -> 7 * 24 * 60 * 60 * 1000L
            else -> 0L
        }

        repository.update(flashcard.copy(
            level = nextLevel,
            nextReview = System.currentTimeMillis() + interval
        ))
    }
}
