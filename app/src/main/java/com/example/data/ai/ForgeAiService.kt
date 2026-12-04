package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.CoachChatMessage
import com.example.data.model.ScannedMealEstimate
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ForgeAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ForgeAiService {

    private val coachSystemInstruction = content {
        text(
            "You are Forge Nutrition & Training Assistant, a clear, supportive, evidence-based fitness and nutrition coach inside the Forge Fitness app. " +
                "Ground answers in the member's real logged stats provided in context. Include practical South Indian and global whole-food options when asked about meals. " +
                "Keep replies concise, scannable with bullet points, and honest about estimates. Never give medical diagnoses; advise consulting a qualified professional for sharp or worsening pain."
        )
    }

    private fun createCoachModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryCoachModel by lazy {
        createCoachModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackCoachModel by lazy {
        createCoachModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val mealSchema = Schema.obj(
        properties = mapOf(
            "dishName" to Schema.string(description = "Recognized dish or packaged food name"),
            "servingDescription" to Schema.string(description = "Estimated portion size such as 1 bowl (320 g)"),
            "calories" to Schema.integer(description = "Estimated total kilocalories"),
            "proteinG" to Schema.double(description = "Estimated protein in grams"),
            "carbsG" to Schema.double(description = "Estimated carbohydrates in grams"),
            "fatG" to Schema.double(description = "Estimated fat in grams"),
            "fiberG" to Schema.double(description = "Estimated dietary fiber in grams"),
            "ingredients" to Schema.array(
                items = Schema.string(),
                description = "Detected visible ingredients or label items"
            ),
            "confidenceNote" to Schema.string(description = "Short honest note about estimation uncertainty or portion assumptions")
        )
    )

    private fun createMealModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mealSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryMealModel by lazy {
        createMealModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackMealModel by lazy {
        createMealModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamCoachReply(
        historyMessages: List<CoachChatMessage>,
        memberContextSummary: String,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): String {
        val sdkHistory = historyMessages.takeLast(10).map { msg ->
            content(if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        val contextualMessage = "Member live stats: $memberContextSummary\n\nQuestion: $userPrompt"

        return runWithFallback(primaryCoachModel, fallbackCoachModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeFoodImage(
        bitmap: Bitmap,
        scanMode: String
    ): ScannedMealEstimate {
        val instruction = when (scanMode) {
            "Food Label" -> "Read this nutrition facts label carefully and extract the product name, serving size, calories, protein, carbs, fat, fiber, and key ingredients. If a nutrient is unreadable, estimate conservatively and note it in confidenceNote."
            else -> "Analyze this meal photo and estimate the dish name, realistic portion size, calories, protein, carbs, fat, fiber, visible ingredients, and a concise confidenceNote explaining any portion assumptions."
        }
        val input = content {
            image(bitmap)
            text(instruction)
        }
        val rawJson = runWithFallback(primaryMealModel, fallbackMealModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(input).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("AI scanner returned an empty response.")
        }
        val json = JSONObject(rawJson)
        val ingredientsJson = json.optJSONArray("ingredients")
        val ingredients = buildList {
            if (ingredientsJson != null) {
                for (i in 0 until ingredientsJson.length()) {
                    val item = ingredientsJson.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }
        return ScannedMealEstimate(
            dishName = json.optString("dishName", "Scanned Meal").ifBlank { "Scanned Meal" },
            servingDescription = json.optString("servingDescription", "1 serving").ifBlank { "1 serving" },
            calories = json.optLong("calories", 0L).coerceIn(0L, 10000L),
            proteinG = json.optDouble("proteinG", 0.0).coerceIn(0.0, 500.0),
            carbsG = json.optDouble("carbsG", 0.0).coerceIn(0.0, 1000.0),
            fatG = json.optDouble("fatG", 0.0).coerceIn(0.0, 500.0),
            fiberG = json.optDouble("fiberG", 0.0).coerceIn(0.0, 200.0),
            ingredients = ingredients,
            confidenceNote = json.optString("confidenceNote", "Visual AI estimate — verify portion before logging.")
        )
    }
}
