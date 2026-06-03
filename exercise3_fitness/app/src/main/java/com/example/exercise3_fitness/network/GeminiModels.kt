package com.example.exercise3_fitness.network

data class GeminiFitnessRequest(
    val contents: List<GeminiContent>
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList()
)

data class GeminiCandidate(
    val content: GeminiContentResponse? = null
)

data class GeminiContentResponse(
    val parts: List<GeminiPart> = emptyList()
)

data class GeminiInsight(
    val recommendation: String,
    val encouragement: String
)
