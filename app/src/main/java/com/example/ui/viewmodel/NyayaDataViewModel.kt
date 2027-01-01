package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.UiState
import com.example.data.ai.GeneratedFlashcard
import com.example.data.ai.GeneratedMockQuestion
import com.example.data.local.ActSectionEntity
import com.example.data.local.BareActEntity
import com.example.data.local.CurrentAffairEntity
import com.example.data.local.LectureEntity
import com.example.data.local.OfflineLibraryRepository
import com.example.data.local.PyqPaperEntity
import com.example.data.local.PyqQuestionEntity
import com.example.data.local.StudyBookEntity
import com.example.data.remote.BookmarkRecord
import com.example.data.remote.FlashcardRecord
import com.example.data.remote.NoteRecord
import com.example.data.remote.NyayaCloudRepository
import com.example.data.remote.PlannerTaskRecord
import com.example.data.remote.TestAttemptRecord
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "NyayaDataVM"
private const val STOP_TIMEOUT_MS = 5000L

data class QuizQuestionUi(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val citation: String,
    val subject: String
)

data class ActiveQuizSession(
    val title: String,
    val subject: String,
    val mode: String, // "pyq" | "ai_mock"
    val questions: List<QuizQuestionUi>,
    val durationMinutes: Int,
    val startedAtMillis: Long = System.currentTimeMillis()
)

class NyayaDataViewModel(
    private val offlineRepo: OfflineLibraryRepository,
    private val cloudRepo: NyayaCloudRepository,
    val currentUserId: String
) : ViewModel() {

    init {
        viewModelScope.launch {
            try {
                offlineRepo.ensureSeeded()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed seeding offline legal library", e)
            }
        }
    }

    // Offline Room streams
    val bareActs: StateFlow<List<BareActEntity>> = offlineRepo.bareActs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val allSections: StateFlow<List<ActSectionEntity>> = offlineRepo.allSections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val studyBooks: StateFlow<List<StudyBookEntity>> = offlineRepo.books
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val pyqPapers: StateFlow<List<PyqPaperEntity>> = offlineRepo.pyqPapers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val currentAffairs: StateFlow<List<CurrentAffairEntity>> = offlineRepo.currentAffairs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val lectures: StateFlow<List<LectureEntity>> = offlineRepo.lectures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private fun <T> Flow<List<T>>.toUiStateFlow(label: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Failed observing $label", root)
                emit(UiState.Error(root.message ?: "Unable to sync $label."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Firestore real-time user streams
    val notesState: StateFlow<UiState<List<NoteRecord>>> =
        cloudRepo.observeNotes(currentUserId)
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("notes")

    val flashcardsState: StateFlow<UiState<List<FlashcardRecord>>> =
        cloudRepo.observeFlashcards(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("flashcards")

    val tasksState: StateFlow<UiState<List<PlannerTaskRecord>>> =
        cloudRepo.observePlannerTasks(currentUserId)
            .map { list ->
                list.sortedWith(
                    compareBy<PlannerTaskRecord> { it.completed }
                        .thenBy {
                            when (it.priority) {
                                "High" -> 0
                                "Medium" -> 1
                                else -> 2
                            }
                        }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .toUiStateFlow("study planner")

    val testAttemptsState: StateFlow<UiState<List<TestAttemptRecord>>> =
        cloudRepo.observeTestAttempts(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("test attempts")

    val bookmarksState: StateFlow<UiState<List<BookmarkRecord>>> =
        cloudRepo.observeBookmarks(currentUserId)
            .toUiStateFlow("bookmarks")

    // Active quiz session
    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    // Pending toast / status message
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatus(msg: String) {
        _statusMessage.value = msg
    }

    suspend fun getQuestionsForPaper(paperId: String): List<PyqQuestionEntity> =
        offlineRepo.getQuestionsForPaper(paperId)

    fun startPyqPaper(paper: PyqPaperEntity) {
        viewModelScope.launch {
            val questions: List<PyqQuestionEntity> = offlineRepo.getQuestionsForPaper(paper.id)
            if (questions.isNotEmpty()) {
                _activeQuiz.value = ActiveQuizSession(
                    title = paper.title,
                    subject = paper.subject,
                    mode = "pyq",
                    questions = questions.map { q ->
                        QuizQuestionUi(
                            id = q.id,
                            prompt = q.prompt,
                            options = listOf(q.optionA, q.optionB, q.optionC, q.optionD),
                            correctIndex = q.correctIndex,
                            explanation = q.explanation,
                            citation = q.citation,
                            subject = q.subject
                        )
                    },
                    durationMinutes = paper.durationMinutes
                )
            } else {
                _statusMessage.value = "No questions found in this paper."
            }
        }
    }

    fun startGeneratedMockQuiz(
        subject: String,
        difficulty: String,
        questions: List<GeneratedMockQuestion>
    ) {
        if (questions.isEmpty()) return
        _activeQuiz.value = ActiveQuizSession(
            title = "AI Mock: $subject ($difficulty)",
            subject = subject,
            mode = "ai_mock",
            questions = questions.mapIndexed { idx, q ->
                QuizQuestionUi(
                    id = "ai_${System.currentTimeMillis()}_$idx",
                    prompt = q.prompt,
                    options = q.options,
                    correctIndex = q.correctIndex,
                    explanation = q.explanation,
                    citation = q.citation,
                    subject = subject
                )
            },
            durationMinutes = (questions.size * 2).coerceAtLeast(5)
        )
    }

    fun closeActiveQuiz() {
        _activeQuiz.value = null
    }

    fun recordQuizCompletion(
        session: ActiveQuizSession,
        correctCount: Int,
        elapsedSeconds: Long
    ) {
        viewModelScope.launch {
            val result = cloudRepo.recordTestAttempt(
                userId = currentUserId,
                paperTitle = session.title,
                subject = session.subject,
                mode = session.mode,
                totalQuestions = session.questions.size.toLong(),
                correctCount = correctCount.toLong(),
                timeSpentSeconds = elapsedSeconds
            )
            result.onSuccess {
                _statusMessage.value = "Attempt saved to your Analytics!"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not save attempt."
            }
        }
    }

    // Notes mutations
    fun saveNote(
        title: String,
        subject: String,
        content: String,
        citation: String = "",
        source: String = "manual"
    ) {
        viewModelScope.launch {
            cloudRepo.createNote(currentUserId, title, subject, content, citation, source)
                .onSuccess { _statusMessage.value = "Note saved to My Notes." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save note." }
        }
    }

    fun updateNote(
        noteId: String,
        title: String,
        subject: String,
        content: String,
        citation: String
    ) {
        viewModelScope.launch {
            cloudRepo.updateNote(currentUserId, noteId, title, subject, content, citation)
                .onSuccess { _statusMessage.value = "Note updated." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to update note." }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            cloudRepo.deleteNote(currentUserId, noteId)
                .onSuccess { _statusMessage.value = "Note deleted." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to delete note." }
        }
    }

    // Flashcards mutations
    fun addFlashcard(
        subject: String,
        front: String,
        back: String,
        citation: String = "",
        aiGenerated: Boolean = false
    ) {
        viewModelScope.launch {
            cloudRepo.createFlashcard(currentUserId, subject, front, back, citation, aiGenerated)
                .onSuccess { _statusMessage.value = "Flashcard added to deck." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save flashcard." }
        }
    }

    fun saveGeneratedFlashcards(subject: String, cards: List<GeneratedFlashcard>) {
        viewModelScope.launch {
            var saved = 0
            cards.forEach { card ->
                val res = cloudRepo.createFlashcard(
                    userId = currentUserId,
                    subject = subject,
                    front = card.front,
                    back = card.back,
                    citation = card.citation,
                    aiGenerated = true
                )
                if (res.isSuccess) saved++
            }
            _statusMessage.value = if (saved > 0) {
                "Added $saved AI flashcards to your deck."
            } else {
                "Could not save generated flashcards."
            }
        }
    }

    fun reviewFlashcard(cardId: String, masteryLevel: Long) {
        viewModelScope.launch {
            cloudRepo.reviewFlashcard(currentUserId, cardId, masteryLevel)
                .onFailure { _statusMessage.value = it.message ?: "Review sync failed." }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            cloudRepo.deleteFlashcard(currentUserId, cardId)
                .onSuccess { _statusMessage.value = "Flashcard removed." }
                .onFailure { _statusMessage.value = it.message ?: "Could not delete flashcard." }
        }
    }

    // Planner mutations
    fun addPlannerTask(
        title: String,
        subject: String,
        dueDateLabel: String,
        priority: String,
        targetMinutes: Long
    ) {
        viewModelScope.launch {
            cloudRepo.createPlannerTask(
                userId = currentUserId,
                title = title,
                subject = subject,
                dueDateLabel = dueDateLabel,
                priority = priority,
                targetMinutes = targetMinutes
            )
                .onSuccess { _statusMessage.value = "Task added to Study Planner." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to add task." }
        }
    }

    fun togglePlannerTask(task: PlannerTaskRecord) {
        viewModelScope.launch {
            cloudRepo.togglePlannerTask(currentUserId, task.id, !task.completed)
                .onFailure { _statusMessage.value = it.message ?: "Failed to update task." }
        }
    }

    fun deletePlannerTask(taskId: String) {
        viewModelScope.launch {
            cloudRepo.deletePlannerTask(currentUserId, taskId)
                .onSuccess { _statusMessage.value = "Task removed." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to delete task." }
        }
    }

    // Bookmarks
    fun toggleBookmark(
        targetId: String,
        targetType: String,
        title: String,
        subtitle: String,
        currentlyBookmarked: Boolean
    ) {
        viewModelScope.launch {
            cloudRepo.toggleBookmark(
                userId = currentUserId,
                targetId = targetId,
                targetType = targetType,
                title = title,
                subtitle = subtitle,
                currentlyBookmarked = currentlyBookmarked
            )
                .onSuccess {
                    _statusMessage.value = if (currentlyBookmarked) "Removed bookmark." else "Saved to bookmarks."
                }
                .onFailure { _statusMessage.value = it.message ?: "Bookmark update failed." }
        }
    }
}
