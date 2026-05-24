package com.example.flashcard9.model

import retrofit2.http.GET
import retrofit2.http.Query

interface DictionaryApi {
    @GET("get")
    suspend fun getTranslation(
        @Query("q") word: String,
        @Query("langpair") langPair: String
    ): TranslationResponse

    // API lấy Pinyin (Sử dụng một dịch vụ public hoặc endpoint khác)
    @GET("https://pinyin-rest.vercel.app/api/pinyin")
    suspend fun getPinyin(
        @Query("text") text: String
    ): PinyinResponse
}

data class PinyinResponse(
    val pinyin: List<String>
)

data class TranslationResponse(
    val responseData: ResponseData
)

data class ResponseData(
    val translatedText: String
)
