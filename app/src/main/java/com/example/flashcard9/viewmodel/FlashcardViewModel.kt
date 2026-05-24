package com.example.flashcard9.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcard9.data.ThemePreferences
import com.example.flashcard9.model.AppDatabase
import com.example.flashcard9.model.Flashcard
import com.example.flashcard9.model.FlashcardRepository
import com.example.flashcard9.receiver.ReminderReceiver
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.Calendar

data class HomeUiState(
    val itemList: List<Flashcard> = listOf(),
    val countNew: Int = 0,
    val countLearning: Int = 0,
    val countMastered: Int = 0
)

data class HSKWord(
    val level: Int,
    val word: String,
    val pinyin: String,
    val meaning: String
)

class FlashcardViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val themePreferences = ThemePreferences(application)
    private var tts: TextToSpeech? = null

    private val repository: FlashcardRepository = FlashcardRepository(
        AppDatabase.getDatabase(application).flashcardDao()
    )

    // Luồng dữ liệu cho kết quả tìm kiếm (Dịch nghĩa tiếng Việt)
    private val _searchResult = MutableStateFlow<String?>(null)
    val searchResult: StateFlow<String?> = _searchResult.asStateFlow()

    private val _pinyinResult = MutableStateFlow<String?>(null)
    val pinyinResult: StateFlow<String?> = _pinyinResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hskWords = MutableStateFlow<List<HSKWord>>(emptyList())
    val hskWords: StateFlow<List<HSKWord>> = _hskWords.asStateFlow()

    private val _isHskLoading = MutableStateFlow(true)
    val isHskLoading: StateFlow<Boolean> = _isHskLoading.asStateFlow()

    // Quản lý trạng thái giao diện (Dark Mode)
    val isDarkMode: StateFlow<Boolean> = themePreferences.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = false
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    init {
        scheduleDailyReminder()
        loadHSKWords()
        tts = TextToSpeech(application, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = java.util.Locale.CHINESE
        }
    }

    fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    private fun loadHSKWords() = viewModelScope.launch(Dispatchers.IO) {
        _isHskLoading.value = true
        try {
            val context = getApplication<Application>().applicationContext
            val jsonString = context.assets.open("hsk_words.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<HSKWord>>() {}.type
            val words: List<HSKWord> = Gson().fromJson(jsonString, listType)
            _hskWords.value = words
        } catch (e: Exception) {
            // Dữ liệu dự phòng nếu file JSON lỗi hoặc không tìm thấy
            _hskWords.value = listOf(
                HSKWord(1, "你好", "nǐ hǎo", "Xin chào"),
                HSKWord(1, "谢谢", "xiè xie", "Cảm ơn"),
                HSKWord(1, "老师", "lǎoshī", "Giáo viên"),
                HSKWord(2, "咖啡", "kāfēi", "Cà phê"),
                HSKWord(3, "虽然", "suīrán", "Mặc dù")
            )
            e.printStackTrace()
        } finally {
            _isHskLoading.value = false
        }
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
                        // Trường hợp 2: Chỉ có từ vựng -> Tự động tra API dịch Trung-Việt
                        val word = parts[0].trim()
                        val translation = repository.fetchDefinition(word)
                        if (translation != null) {
                            repository.insert(Flashcard(
                                word = word,
                                pinyin = "", // Tạm thời để trống pinyin khi import tự động
                                meaning = translation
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

    fun exportToUri(uri: Uri) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            try {
                val outputStream = getApplication<Application>().contentResolver.openOutputStream(uri)
                val writer = BufferedWriter(OutputStreamWriter(outputStream))
                
                // Tiêu đề CSV
                writer.write("word,pinyin,meaning,level,quantity")
                writer.newLine()
                
                val cards = repository.allFlashcards.first()
                cards.forEach { card ->
                    writer.write("${card.word},${card.pinyin},${card.meaning},${card.level},${card.quantity}")
                    writer.newLine()
                }
                writer.close()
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

    fun addAllHskWords(words: List<HSKWord>) = viewModelScope.launch {
        words.forEach { hskWord ->
            repository.insert(
                Flashcard(
                    word = hskWord.word,
                    pinyin = hskWord.pinyin,
                    meaning = hskWord.meaning
                )
            )
        }
    }

    fun delete(flashcard: Flashcard) = viewModelScope.launch {
        repository.delete(flashcard)
    }

    fun searchWord(word: String, isVietnamese: Boolean = false) = viewModelScope.launch {
        if (word.isBlank()) {
            _searchResult.value = null
            _pinyinResult.value = null
            return@launch
        }
        
        _isLoading.value = true
        try {
            val langPair = if (isVietnamese) "vi|zh" else "zh|vi"
            val translation = repository.fetchDefinition(word, langPair)
            _searchResult.value = translation

            // Nếu có kết quả tiếng Trung, tự động lấy Pinyin
            val chineseWord = if (isVietnamese) translation else word
            if (!chineseWord.isNullOrBlank()) {
                _pinyinResult.value = repository.fetchPinyin(chineseWord)
            } else {
                _pinyinResult.value = ""
            }
        } catch (e: Exception) {
            _searchResult.value = "Lỗi kết nối"
        } finally {
            _isLoading.value = false
        }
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
