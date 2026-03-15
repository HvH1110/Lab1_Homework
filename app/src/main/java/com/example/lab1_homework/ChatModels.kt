// ChatModels.kt
package com.example.lab1_homework

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String = "allenai/Olmo-3-7B-Instruct:publicai",
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ChatMessage
)