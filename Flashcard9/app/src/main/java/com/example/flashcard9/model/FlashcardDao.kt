package com.example.flashcard9.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards ORDER BY nextReview ASC")
    fun getAllFlashcards(): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getFlashcardById(id: Int): Flashcard?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: Flashcard)

    @Update
    suspend fun updateFlashcard(flashcard: Flashcard)

    @Delete
    suspend fun deleteFlashcard(flashcard: Flashcard)

    @Query("SELECT * FROM flashcards WHERE nextReview <= :currentTime ORDER BY nextReview ASC")
    fun getCardsToReview(currentTime: Long): Flow<List<Flashcard>>

    @Query("SELECT COUNT(*) FROM flashcards WHERE level = :level")
    fun getCountByLevel(level: String): Flow<Int>
}
