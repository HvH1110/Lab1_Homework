package com.example.lab1_homework

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// 1. The interface you named (from your screenshot)
interface RetrofitClient {
    @POST("v1/chat/completions")
    suspend fun analyzeSentiment(
        @Header("Authorization") token: String,
        @Body request: ChatRequest
    ): ChatResponse
}

// 2. The object that actually builds the connection
object ApiClient {
    private const val BASE_URL = "https://router.huggingface.co/"

    val instance: RetrofitClient by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(RetrofitClient::class.java)
    }
}