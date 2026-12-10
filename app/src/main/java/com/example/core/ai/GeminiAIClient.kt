package com.example.core.ai

import com.example.BuildConfig
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import com.example.core.model.TermCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AIExplanationResult(
    val terms: List<DetectedTerm>,
    val plainEnglish: String?
)

object GeminiAIClient {

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

    /**
     * Calls Gemini to explain context-dependent or unknown slang terms and generate Plain English.
     */
    suspend fun decodeWithAI(
        text: String,
        candidateTerms: List<String> = emptyList()
    ): Result<AIExplanationResult> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (!isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Gemini API key is not configured"))
        }

        val prompt = """
            You are an expert Gen-Z internet language decoder.
            Analyze the following message for Gen-Z slang, abbreviations, idioms, and contextual meaning:
            "$text"

            ${if (candidateTerms.isNotEmpty()) "Pay special attention to these terms: ${candidateTerms.joinToString(", ")}" else ""}

            Return ONLY a valid JSON object strictly matching this schema:
            {
              "detectedTerms": [
                {
                  "term": "the exact slang or abbreviation",
                  "meaning": "clear and concise definition in context",
                  "category": "abbreviation | gen_z_expression | contextual_expression | emoji | phrase",
                  "confidence": 94,
                  "classification": "SLANG"
                }
              ],
              "plainEnglish": "A natural, standard English translation of the sentence that preserves the original tone without slang"
            }
        """.trimIndent()

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                return@withContext Result.failure(Exception("AI API error ${response.code}: $errorBody"))
            }

            val bodyString = response.body?.string() ?: return@withContext Result.failure(Exception("Empty AI response"))
            val parsedResult = parseAIResponse(bodyString)
            Result.success(parsedResult)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseAIResponse(jsonResponse: String): AIExplanationResult {
        val root = JSONObject(jsonResponse)
        val candidates = root.optJSONArray("candidates") ?: return AIExplanationResult(emptyList(), null)
        val firstCandidate = candidates.optJSONObject(0) ?: return AIExplanationResult(emptyList(), null)
        val content = firstCandidate.optJSONObject("content") ?: return AIExplanationResult(emptyList(), null)
        val parts = content.optJSONArray("parts") ?: return AIExplanationResult(emptyList(), null)
        val rawText = parts.optJSONObject(0)?.optString("text") ?: return AIExplanationResult(emptyList(), null)

        val cleanJson = rawText.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val dataObj = JSONObject(cleanJson)

        val termsList = mutableListOf<DetectedTerm>()
        val termsArray = dataObj.optJSONArray("detectedTerms")
        if (termsArray != null) {
            for (i in 0 until termsArray.length()) {
                val item = termsArray.optJSONObject(i) ?: continue
                val term = item.optString("term", "")
                val meaning = item.optString("meaning", "")
                val categoryStr = item.optString("category", "gen_z_expression")
                val confidence = item.optInt("confidence", 90).coerceIn(50, 100)
                val classificationStr = item.optString("classification", "SLANG")

                if (term.isNotBlank() && meaning.isNotBlank()) {
                    termsList.add(
                        DetectedTerm(
                            term = term,
                            originalMatchedText = term,
                            meaning = meaning,
                            fullForm = null,
                            category = TermCategory.fromString(categoryStr),
                            classification = if (classificationStr.equals("LITERAL", true)) ContextClassification.LITERAL else ContextClassification.SLANG,
                            confidence = confidence,
                            source = "gemini_ai"
                        )
                    )
                }
            }
        }

        val plainEnglish = if (dataObj.has("plainEnglish") && !dataObj.isNull("plainEnglish")) {
            dataObj.optString("plainEnglish").takeIf { it.isNotBlank() }
        } else {
            null
        }
        return AIExplanationResult(termsList, plainEnglish)
    }
}
