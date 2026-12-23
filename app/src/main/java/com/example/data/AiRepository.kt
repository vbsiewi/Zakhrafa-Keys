package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiRepository"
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

enum class RephraseTone(val labelAr: String, val labelEn: String, val instruction: String) {
    FORMAL("رسمي", "Formal", "formal, polished, respectful, and professional"),
    FRIENDLY("ودود", "Friendly", "warm, friendly, natural, and approachable"),
    HUMOROUS("فكاهي", "Humorous", "lighthearted, witty, and playful"),
    GAMER("جيمر", "Gamer", "cool gamer style with punchy hype energy (clean, respectful)"),
    POET("شاعري", "Poetic", "eloquent, expressive, poetic, and vivid")
}

enum class TargetLanguage(val labelAr: String, val labelEn: String, val code: String) {
    ENGLISH("إنجليزي", "English", "English"),
    ARABIC("عربي", "Arabic", "Arabic"),
    TURKISH("تركي", "Turkish", "Turkish"),
    FRENCH("فرنسي", "French", "French"),
    GERMAN("ألماني", "German", "German"),
    SPANISH("إسباني", "Spanish", "Spanish"),
    RUSSIAN("روسي", "Russian", "Russian"),
    URDU("أردو", "Urdu", "Urdu"),
    CHINESE("صيني", "Chinese", "Simplified Chinese")
}

enum class AiAction {
    REPHRASE,
    TRANSLATE,
    PROOFREAD,
    COMPLETE,
    REPLY
}

class AiRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Zakhrafa Keys AI, a fast and accurate multilingual writing assistant " +
                        "specializing in Arabic, English, and global languages. Return ONLY the requested " +
                        "output text directly without introductory commentary, quotes, or markdown code fences."
                )
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    fun streamAction(
        action: AiAction,
        inputText: String,
        tone: RephraseTone = RephraseTone.FORMAL,
        targetLanguage: TargetLanguage = TargetLanguage.ENGLISH
    ): Flow<String> = flow {
        val prompt = buildPrompt(action, inputText, tone, targetLanguage)
        val accumulated = StringBuilder()

        var usedFallback = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            usedFallback = true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            usedFallback = true
        }

        if (usedFallback) {
            accumulated.clear()
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
        }
    }

    private fun buildPrompt(
        action: AiAction,
        inputText: String,
        tone: RephraseTone,
        targetLanguage: TargetLanguage
    ): String = when (action) {
        AiAction.REPHRASE -> """
            Rewrite the following text in the SAME language as the original, using a ${tone.instruction} tone.
            Preserve the core meaning and return only the rewritten text.
            Text:
            $inputText
        """.trimIndent()

        AiAction.TRANSLATE -> """
            Translate the following text accurately and naturally into ${targetLanguage.code}.
            Return only the translated text.
            Text:
            $inputText
        """.trimIndent()

        AiAction.PROOFREAD -> """
            Fix all spelling, grammar, punctuation, and phrasing mistakes in the following text while keeping the same language and tone.
            Return only the corrected text.
            Text:
            $inputText
        """.trimIndent()

        AiAction.COMPLETE -> """
            Continue and naturally complete the following text in the SAME language (add 1 to 2 concise sentences).
            Return only the continuation text that can be appended directly.
            Text:
            $inputText
        """.trimIndent()

        AiAction.REPLY -> """
            Generate 3 short, natural quick-reply options in the SAME language as the message below.
            Format them as a simple numbered list (1., 2., 3.) with one reply per line.
            Message:
            $inputText
        """.trimIndent()
    }
}
