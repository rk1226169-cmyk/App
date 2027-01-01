package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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

private const val TAG = "NyayaAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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

data class GeneratedMockQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val citation: String
)

data class GeneratedFlashcard(
    val front: String,
    val back: String,
    val citation: String
)

class NyayaAiRepository {
    private val mockTestSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Judiciary exam multiple-choice question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly four distinct answer options"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "explanation" to Schema.string(description = "Concise legal explanation with reasoning"),
                        "citation" to Schema.string(description = "Relevant Article, Section, or landmark case")
                    )
                ),
                description = "List of generated judiciary MCQs"
            )
        )
    )

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Concise question, maxim, or section prompt"),
                        "back" to Schema.string(description = "Direct exam-ready answer with key ingredients"),
                        "citation" to Schema.string(description = "Section/Article or landmark case citation")
                    )
                ),
                description = "List of revision flashcards"
            )
        )
    )

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
            maxOutputTokens = 4096
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 8192
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private val teacherSystem =
        "You are Justice Nyaya, an authoritative and warm senior law professor preparing aspirants for Indian Judicial Services (PCS-J, DJS, HJS). Teach section-by-section clearly with: 1) Core Rule in plain English, 2) Essential Ingredients, 3) Landmark Cases, 4) Practical Illustration, and 5) Prelims/Mains Exam Traps. Format cleanly with short headings and bullet points."

    private val notesSystem =
        "You are an expert Judiciary Notes-Making Bot. Produce crisp, high-yield, exam-ready revision notes containing: Overview, Key Statutory Provision & Ingredients, Landmark Case Laws (with 1-line ratio), Latin Maxims (if applicable), Prelims One-Liners, and a 3-point Mains Answer Structure."

    private val solverSystem =
        "You are a Judicial Services Problem-Solving Mentor. Analyze hypothetical legal problems, MCQs, or uploaded images of question papers using the IRAC method (Issue, Rule with exact BNS/IPC/BNSS/CrPC/BSA/CPC/Constitution provisions, Application, Conclusion). State the exact answer clearly first when solving an MCQ."

    private val primaryTeacher by lazy { createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW, teacherSystem) }
    private val fallbackTeacher by lazy { createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, teacherSystem) }

    private val primaryNotes by lazy { createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW, notesSystem) }
    private val fallbackNotes by lazy { createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, notesSystem) }

    private val primarySolver by lazy { createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW, solverSystem) }
    private val fallbackSolver by lazy { createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, solverSystem) }

    private val primaryMock by lazy {
        createJsonModel(
            PRIMARY_MODEL,
            ThinkingLevel.LOW,
            mockTestSchema,
            "Generate accurate, exam-standard Indian Judiciary Prelims multiple-choice questions. Every question must have exactly 4 plausible options and a single unambiguously correct index (0-3)."
        )
    }
    private val fallbackMock by lazy {
        createJsonModel(
            FALLBACK_MODEL,
            ThinkingLevel.MINIMAL,
            mockTestSchema,
            "Generate accurate, exam-standard Indian Judiciary Prelims multiple-choice questions. Every question must have exactly 4 plausible options and a single unambiguously correct index (0-3)."
        )
    }

    private val primaryFlashcards by lazy {
        createJsonModel(
            PRIMARY_MODEL,
            ThinkingLevel.LOW,
            flashcardSchema,
            "Create sharp, memorable active-recall flashcards for Indian Judiciary exam revision. Keep fronts focused on one concept and backs concise yet legally precise."
        )
    }
    private val fallbackFlashcards by lazy {
        createJsonModel(
            FALLBACK_MODEL,
            ThinkingLevel.MINIMAL,
            flashcardSchema,
            "Create sharp, memorable active-recall flashcards for Indian Judiciary exam revision. Keep fronts focused on one concept and backs concise yet legally precise."
        )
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

    suspend fun streamTeacherLesson(
        history: List<Content>,
        prompt: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primaryTeacher, fallbackTeacher) { model ->
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun streamNotes(
        topic: String,
        subject: String,
        style: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primaryNotes, fallbackNotes) { model ->
        val prompt = """
            Create $style judiciary exam revision notes on:
            Subject: $subject
            Topic / Section: $topic
        """.trimIndent()
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun streamProblemSolution(
        question: String,
        image: Bitmap?,
        onChunk: (String) -> Unit
    ): String = runWithFallback(primarySolver, fallbackSolver) { model ->
        val multimodalContent = content {
            if (image != null) {
                image(image)
            }
            text(
                question.ifBlank {
                    "Analyze the legal problem or question shown in this image step-by-step using IRAC format and cite exact Indian statutes and landmark cases."
                }
            )
        }
        val buffer = StringBuilder()
        model.generateContentStream(multimodalContent).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun generateMockTest(
        subject: String,
        difficulty: String,
        count: Int
    ): List<GeneratedMockQuestion> {
        val boundedCount = count.coerceIn(3, 10)
        val jsonString = runWithFallback(primaryMock, fallbackMock) { model ->
            val buffer = StringBuilder()
            val prompt = "Generate $boundedCount $difficulty-level Indian Judiciary Prelims MCQs on '$subject'. Include BNS/BNSS/BSA references where relevant."
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Model returned empty test JSON.")
        val root = JSONObject(jsonString)
        val array = root.getJSONArray("questions")
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val opts = (0 until optsJson.length()).map { optsJson.getString(it) }
                if (opts.size >= 4) {
                    add(
                        GeneratedMockQuestion(
                            prompt = obj.getString("prompt"),
                            options = opts.take(4),
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanation = obj.optString("explanation", ""),
                            citation = obj.optString("citation", subject)
                        )
                    )
                }
            }
        }
    }

    suspend fun generateFlashcards(
        subject: String,
        topic: String,
        count: Int
    ): List<GeneratedFlashcard> {
        val boundedCount = count.coerceIn(2, 8)
        val jsonString = runWithFallback(primaryFlashcards, fallbackFlashcards) { model ->
            val buffer = StringBuilder()
            val prompt = "Create $boundedCount high-yield judiciary revision flashcards for Subject: '$subject', Topic: '$topic'."
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("Model returned empty flashcards JSON.")
        val root = JSONObject(jsonString)
        val array = root.getJSONArray("cards")
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    GeneratedFlashcard(
                        front = obj.getString("front"),
                        back = obj.getString("back"),
                        citation = obj.optString("citation", subject)
                    )
                )
            }
        }
    }
}
