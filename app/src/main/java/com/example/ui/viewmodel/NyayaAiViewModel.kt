package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeneratedFlashcard
import com.example.data.ai.GeneratedMockQuestion
import com.example.data.ai.NyayaAiRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "NyayaAiVM"

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class TeacherMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String
)

sealed interface MockGenState {
    data object Idle : MockGenState
    data object Loading : MockGenState
    data class Success(
        val subject: String,
        val difficulty: String,
        val questions: List<GeneratedMockQuestion>
    ) : MockGenState
    data class Error(val message: String) : MockGenState
}

sealed interface FlashcardGenState {
    data object Idle : FlashcardGenState
    data object Loading : FlashcardGenState
    data class Success(val subject: String, val cards: List<GeneratedFlashcard>) : FlashcardGenState
    data class Error(val message: String) : FlashcardGenState
}

class NyayaAiViewModel(
    private val aiRepo: NyayaAiRepository = NyayaAiRepository()
) : ViewModel() {

    // AI Teacher state
    private val teacherHistory = mutableListOf<Content>()
    private val _teacherMessages = MutableStateFlow<List<TeacherMessage>>(emptyList())
    val teacherMessages: StateFlow<List<TeacherMessage>> = _teacherMessages.asStateFlow()

    private val _teacherState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val teacherState: StateFlow<AiStreamState> = _teacherState.asStateFlow()

    private val _selectedTeacherContext = MutableStateFlow("Constitution • Article 21")
    val selectedTeacherContext: StateFlow<String> = _selectedTeacherContext.asStateFlow()

    // Notes Bot state
    private val _notesBotState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val notesBotState: StateFlow<AiStreamState> = _notesBotState.asStateFlow()

    // Problem Solver Bot state
    private val _solverState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val solverState: StateFlow<AiStreamState> = _solverState.asStateFlow()

    // Mock Test Generator state
    private val _mockGenState = MutableStateFlow<MockGenState>(MockGenState.Idle)
    val mockGenState: StateFlow<MockGenState> = _mockGenState.asStateFlow()

    // Flashcard Generator state
    private val _flashcardGenState = MutableStateFlow<FlashcardGenState>(FlashcardGenState.Idle)
    val flashcardGenState: StateFlow<FlashcardGenState> = _flashcardGenState.asStateFlow()

    fun setTeacherContext(label: String) {
        _selectedTeacherContext.value = label
    }

    fun clearTeacherChat() {
        teacherHistory.clear()
        _teacherMessages.value = emptyList()
        _teacherState.value = AiStreamState.Idle
    }

    fun askTeacher(prompt: String, sectionLabel: String? = null) {
        val clean = prompt.trim()
        if (clean.isBlank()) return
        if (!sectionLabel.isNullOrBlank()) {
            _selectedTeacherContext.value = sectionLabel
        }
        val contextualPrompt = if (!sectionLabel.isNullOrBlank()) {
            "[Context: $sectionLabel]\n$clean"
        } else {
            clean
        }
        val userMsgId = "u_${System.currentTimeMillis()}"
        val botMsgId = "b_${System.currentTimeMillis() + 1}"
        _teacherMessages.value = _teacherMessages.value + TeacherMessage(userMsgId, true, clean)
        _teacherState.value = AiStreamState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepo.streamTeacherLesson(
                    history = teacherHistory.toList(),
                    prompt = contextualPrompt,
                    onChunk = { accumulated ->
                        _teacherState.value = AiStreamState.Streaming(accumulated)
                        val existing = _teacherMessages.value
                        if (existing.lastOrNull()?.id == botMsgId) {
                            _teacherMessages.value = existing.dropLast(1) + TeacherMessage(botMsgId, false, accumulated)
                        } else {
                            _teacherMessages.value = existing + TeacherMessage(botMsgId, false, accumulated)
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    teacherHistory.add(content("user") { text(contextualPrompt) })
                    teacherHistory.add(content("model") { text(reply) })
                    _teacherState.value = AiStreamState.Success(reply)
                } else {
                    _teacherState.value = AiStreamState.Error("AI Teacher returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teacher stream timed out", e)
                _teacherState.value = AiStreamState.Error("AI Teacher timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teacher stream failed", e)
                _teacherState.value = AiStreamState.Error(e.localizedMessage ?: "AI Teacher failed to respond.")
            }
        }
    }

    fun generateNotes(topic: String, subject: String, style: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isBlank()) {
            _notesBotState.value = AiStreamState.Error("Please enter a section or legal topic.")
            return
        }
        _notesBotState.value = AiStreamState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepo.streamNotes(cleanTopic, subject, style) { accumulated ->
                    _notesBotState.value = AiStreamState.Streaming(accumulated)
                }
                if (result.isNotBlank()) {
                    _notesBotState.value = AiStreamState.Success(result)
                } else {
                    _notesBotState.value = AiStreamState.Error("No notes were generated. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Notes generation timed out", e)
                _notesBotState.value = AiStreamState.Error("Notes generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Notes generation failed", e)
                _notesBotState.value = AiStreamState.Error(e.localizedMessage ?: "Notes generation failed.")
            }
        }
    }

    fun solveProblem(question: String, image: Bitmap?) {
        if (question.isBlank() && image == null) {
            _solverState.value = AiStreamState.Error("Type/speak a legal question or attach a photo first.")
            return
        }
        _solverState.value = AiStreamState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepo.streamProblemSolution(question.trim(), image) { accumulated ->
                    _solverState.value = AiStreamState.Streaming(accumulated)
                }
                if (result.isNotBlank()) {
                    _solverState.value = AiStreamState.Success(result)
                } else {
                    _solverState.value = AiStreamState.Error("Problem solver returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Solver timed out", e)
                _solverState.value = AiStreamState.Error("Analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Solver failed", e)
                _solverState.value = AiStreamState.Error(e.localizedMessage ?: "Could not solve this problem.")
            }
        }
    }

    fun generateMockTest(subject: String, difficulty: String, count: Int) {
        _mockGenState.value = MockGenState.Loading
        viewModelScope.launch {
            try {
                val questions = aiRepo.generateMockTest(subject, difficulty, count)
                if (questions.isNotEmpty()) {
                    _mockGenState.value = MockGenState.Success(subject, difficulty, questions)
                } else {
                    _mockGenState.value = MockGenState.Error("No valid questions were returned.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mock test generation timed out", e)
                _mockGenState.value = MockGenState.Error("Mock test generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mock test generation failed", e)
                _mockGenState.value = MockGenState.Error(e.localizedMessage ?: "Failed to generate mock test.")
            }
        }
    }

    fun resetMockGenState() {
        _mockGenState.value = MockGenState.Idle
    }

    fun generateFlashcards(subject: String, topic: String, count: Int) {
        if (topic.isBlank()) {
            _flashcardGenState.value = FlashcardGenState.Error("Enter a topic or bare act section.")
            return
        }
        _flashcardGenState.value = FlashcardGenState.Loading
        viewModelScope.launch {
            try {
                val cards = aiRepo.generateFlashcards(subject, topic.trim(), count)
                if (cards.isNotEmpty()) {
                    _flashcardGenState.value = FlashcardGenState.Success(subject, cards)
                } else {
                    _flashcardGenState.value = FlashcardGenState.Error("Could not generate flashcards.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Flashcard generation timed out", e)
                _flashcardGenState.value = FlashcardGenState.Error("Generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Flashcard generation failed", e)
                _flashcardGenState.value = FlashcardGenState.Error(e.localizedMessage ?: "Failed to generate flashcards.")
            }
        }
    }

    fun resetFlashcardGenState() {
        _flashcardGenState.value = FlashcardGenState.Idle
    }
}
