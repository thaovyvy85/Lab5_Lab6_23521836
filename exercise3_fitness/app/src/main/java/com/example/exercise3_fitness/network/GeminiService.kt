package com.example.exercise3_fitness.network

import com.example.exercise3_fitness.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GeminiService {

    private val api = Retrofit.Builder()
        .baseUrl(BuildConfig.GEMINI_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GeminiApi::class.java)

    suspend fun fetchInsight(apiKey: String, steps: Int, calories: Double, points: Int): GeminiInsight {
        if (apiKey.isBlank()) {
            return GeminiInsight(
                recommendation = "Set a Gemini API key to receive AI workout suggestions.",
                encouragement = "Quest mode is active. Start walking to unlock smarter coaching."
            )
        }
        val prompt = """
            Return JSON with keys recommendation and encouragement.
            User metrics:
            steps=$steps
            calories=$calories
            points=$points
        """.trimIndent()

        val response = api.generateContent(
            apiKey = apiKey,
            request = GeminiFitnessRequest(listOf(GeminiContent(listOf(GeminiPart(prompt)))))
        )
        val text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text.orEmpty()
        val recommendation = Regex("\"recommendation\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1)
        val encouragement = Regex("\"encouragement\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1)
        return GeminiInsight(
            recommendation = recommendation ?: "Try a 20-min jog to boost your stamina.",
            encouragement = encouragement ?: "You're building momentum. Keep the streak alive."
        )
    }
}
