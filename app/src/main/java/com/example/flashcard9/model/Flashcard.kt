package com.example.flashcard9.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcards")
data class Flashcard(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val word: String,
    val pinyin: String,
    val meaning: String,
    val example: String = "", // Ví dụ (Tùy chọn)
    val level: String = "New", // New, Learning, Review, Mastered
    val nextReview: Long = System.currentTimeMillis(),
    val quantity: Int = 1
)
