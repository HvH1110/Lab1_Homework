package com.example.lab1_homework

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    // IMPORTANT: Replace this token!
    private val apiToken = "Bearer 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"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etInput = findViewById<TextInputEditText>(R.id.etInput)
        val btnAnalyze = findViewById<Button>(R.id.btnAnalyze)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnAnalyze.setOnClickListener {
            val text = etInput.text?.toString() ?: ""

            if (text.isNotBlank()) {
                performSentimentAnalysis(text, btnAnalyze, tvResult)
            } else {
                tvResult.text = "Please enter a sentence."
            }
        }
    }

    private fun performSentimentAnalysis(text: String, submitBtn: Button, resultView: TextView) {
        lifecycleScope.launch {
            submitBtn.isEnabled = false
            resultView.text = "Analyzing..."

            try {
                val result = analyzeText(text)

                if (result != null) {
                    resultView.text = result
                    Log.d("SentimentAnalysis", "Model response: $result")
                } else {
                    resultView.text = "No sentiment detected."
                }
            } catch (e: Exception) {
                resultView.text = "Error: Please check your connection."
                Log.e("SentimentAnalysis", "Network Error: ${e.message}")
            } finally {
                submitBtn.isEnabled = true
            }
        }
    }

    private suspend fun analyzeText(text: String): String? {
        return withContext(Dispatchers.IO) {
            // We tell the model to act as a strict sentiment analyzer
            val promptMessage = ChatMessage(
                role = "user",
                content = "Analyze the sentiment of the following text. Respond with ONLY the word 'Positive', 'Negative', or 'Neutral'. Text: \"$text\""
            )

            val request = ChatRequest(messages = listOf(promptMessage))

            // Notice this is now ApiClient.instance instead of RetrofitClient.instance
            val response = ApiClient.instance.analyzeSentiment(
                token = apiToken,
                request = request
            )

            // Extract the text content from the first choice in the response array
            response.choices.firstOrNull()?.message?.content?.trim()
        }
    }
}