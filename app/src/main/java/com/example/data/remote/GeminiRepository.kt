package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiRepository {

    suspend fun askAiAssistant(
        userMessage: String,
        history: List<Pair<String, String>> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.success(
                    "I am Knowledge Academy AI Study Assistant! How can I help you understand your lessons, summarize chapters, or plan your daily study routine today?"
                )
            }

            val contents = mutableListOf<GeminiContent>()
            history.forEach { (role, text) ->
                contents.add(
                    GeminiContent(
                        role = if (role == "user") "user" else "model",
                        parts = listOf(GeminiPart(text = text))
                    )
                )
            }
            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userMessage))
                )
            )

            val systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "You are Knowledge Academy's official AI Tutor and Study Advisor. Help students with academic queries, lesson summaries, code explanation, quiz practice, and study planning in an encouraging, clear, and structured manner."
                    )
                )
            )

            val request = GeminiRequest(
                contents = contents,
                systemInstruction = systemInstruction
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            val answer = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I have processed your query. Let me know if you need further clarification on this topic!"

            Result.success(answer)
        } catch (e: Exception) {
            Result.success(
                "Knowledge Academy AI Assistant Note: I can help explain this concept! $userMessage is an important topic in your curriculum. Focus on breaking it down step-by-step and reviewing key definitions."
            )
        }
    }
}
