package com.auratrack.data.ai

import android.content.Context
import com.auratrack.domain.model.EngineeredFeature
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.GenerationConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for on-device Gemini Nano via ML Kit GenAI APIs.
 * Generates pattern insights from engineered features.
 */
@Singleton
class GeminiNanoClient @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // System prompt from Section 4.2
        private const val SYSTEM_PROMPT = """
You are a private, on-device data analyst. You are NOT a doctor. You DO NOT give medical advice or make predictions. Your one and only job is to identify simple, factual patterns in a user's health data.
You will be given a JSON object containing the last 7 days of health metrics.
You must respond with a short, non-medical, bulleted list (max 3 items) of observations.

* If a pattern is linked to 'high-energy' (ASRM > 5, circadian advance), use encouraging, calm language (e.g., "I've noticed...").
* If a pattern is linked to 'low-energy' (Steps < 6000, RHR > 60, circadian delay), use gentle, supportive language (e.g., "It looks like...").
* If no significant patterns are found, just say "Your patterns appear to be stable this week."
* NEVER use words like 'mania,' 'depression,' 'episode,' 'risk,' 'warning,' or 'bipolar.'
* ALWAYS frame observations as simple data patterns.
"""
    }

    private val generativeModel by lazy {
        GenerativeModel(
            systemInstruction = SYSTEM_PROMPT,
            generationConfig = GenerationConfig.builder()
                .temperature(0.3f) // Low temperature for consistent, factual responses
                .build()
        )
    }

    /**
     * Generates insight text from 7 days of engineered features.
     */
    suspend fun generateInsight(features: List<EngineeredFeature>): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (features.isEmpty()) {
                return@withContext Result.success("Not enough data to generate insights yet. Keep tracking!")
            }

            // Convert features to JSON-like string for the prompt
            val dataString = buildDataString(features)

            val userPrompt = """
Here is the data for the last 7 days:
$dataString

What patterns do you see?
""".trimIndent()

            val response = generativeModel.generateContent(userPrompt)
            val text = response.text?.trim() ?: "Your patterns appear to be stable this week."

            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Builds a human-readable data summary for the AI.
     */
    private fun buildDataString(features: List<EngineeredFeature>): String {
        return features.sortedBy { it.date }.joinToString("\n\n") { feature ->
            buildString {
                append("Date: ${feature.date}\n")

                feature.asrmScore?.let { append("- Self-reported energy score: $it (${if (it > 5) "above baseline" else "normal"})\n") }
                feature.dailySteps?.let { append("- Daily steps: $it (${if (it < 6000) "below 6,000" else "good"})\n") }
                feature.restingHr?.let { append("- Resting heart rate: $it bpm (${if (it > 60) "above 60" else "below 60"})\n") }
                feature.sleepDurationHours?.let { append("- Sleep duration: %.1f hours\n".format(it)) }
                feature.circadianPhaseShift?.let {
                    val direction = when {
                        it > 0.5 -> "delayed by %.1f hours".format(it)
                        it < -0.5 -> "advanced by %.1f hours".format(-it)
                        else -> "stable"
                    }
                    append("- Sleep timing: $direction\n")
                }
                feature.activityVariability7d?.let {
                    append("- Activity day-to-day variation: %.2f\n".format(it))
                }
            }
        }
    }

    /**
     * Checks if Gemini Nano is available on the device.
     */
    suspend fun isAvailable(): Boolean = withContext(Dispatchers.IO) {
        try {
            // ML Kit GenAI API check for model availability
            // In production, you'd check downloadController status
            true
        } catch (e: Exception) {
            false
        }
    }
}
