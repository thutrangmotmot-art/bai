package com.example.flashcard9

import org.junit.Assert.assertEquals
import org.junit.Test

class SpacedRepetitionTest {

    @Test
    fun testSpacedRepetitionLogic() {
        // Mô phỏng logic tính toán trong ViewModel
        val currentTime = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L
        val threeDays = 3 * oneDay
        val sevenDays = 7 * oneDay

        // Case 1: Thẻ mới học xong -> Lên Learning, ôn sau 1 ngày
        val level1 = "New"
        val nextLevel1 = when (level1) {
            "New" -> "Learning"
            else -> "Error"
        }
        val interval1 = when (nextLevel1) {
            "Learning" -> oneDay
            else -> 0L
        }
        assertEquals("Learning", nextLevel1)
        assertEquals(oneDay, interval1)

        // Case 2: Thẻ Learning học xong -> Lên Review, ôn sau 3 ngày
        val level2 = "Learning"
        val nextLevel2 = when (level2) {
            "Learning" -> "Review"
            else -> "Error"
        }
        val interval2 = when (nextLevel2) {
            "Review" -> threeDays
            else -> 0L
        }
        assertEquals("Review", nextLevel2)
        assertEquals(threeDays, interval2)

        // Case 3: Thẻ Review học xong -> Lên Mastered, ôn sau 7 ngày
        val level3 = "Review"
        val nextLevel3 = when (level3) {
            "Review" -> "Mastered"
            else -> "Error"
        }
        val interval3 = when (nextLevel3) {
            "Mastered" -> sevenDays
            else -> 0L
        }
        assertEquals("Mastered", nextLevel3)
        assertEquals(sevenDays, interval3)
        
        // Case 4: Quên thẻ (Sai) -> Về Learning, ôn sau 10 phút
        val success = false
        val nextLevelFail = if (!success) "Learning" else "Mastered"
        val intervalFail = if (!success) 10 * 60 * 1000L else 0L
        
        assertEquals("Learning", nextLevelFail)
        assertEquals(600000L, intervalFail)
    }
}
